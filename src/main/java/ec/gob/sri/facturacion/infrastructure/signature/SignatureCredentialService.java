package ec.gob.sri.facturacion.infrastructure.signature;

import java.io.ByteArrayInputStream;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.time.Instant;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.infrastructure.config.SignatureProperties;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialSecretEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.signature.SignatureCredentialRepository;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.signature.SignatureCredentialSecretRepository;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.signature.SignatureProviderCatalogRepository;
import ec.gob.sri.facturacion.infrastructure.signature.crypto.CredentialCryptoService;
import ec.gob.sri.facturacion.infrastructure.signature.provider.SigningCredentialMaterial;
import ec.gob.sri.facturacion.infrastructure.signature.storage.CertificateStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SignatureCredentialService {
    private final SignatureCredentialRepository credentialRepository;
    private final SignatureCredentialSecretRepository secretRepository;
    private final SignatureProviderCatalogRepository providerCatalogRepository;
    private final CredentialCryptoService cryptoService;
    private final CertificateStorageService storageService;
    private final SignatureProperties signatureProperties;

    public SignatureCredentialService(SignatureCredentialRepository credentialRepository,
                                      SignatureCredentialSecretRepository secretRepository,
                                      SignatureProviderCatalogRepository providerCatalogRepository,
                                      CredentialCryptoService cryptoService,
                                      CertificateStorageService storageService,
                                      SignatureProperties signatureProperties) {
        this.credentialRepository = credentialRepository;
        this.secretRepository = secretRepository;
        this.providerCatalogRepository = providerCatalogRepository;
        this.cryptoService = cryptoService;
        this.storageService = storageService;
        this.signatureProperties = signatureProperties;
    }

    @Transactional(readOnly = true)
    public SigningCredentialMaterial resolveActiveCredentialByRuc(String ruc) {
        SignatureCredentialEntity credential = credentialRepository.findFirstByRucAndActiveTrueOrderByIdDesc(ruc)
                .orElseThrow(() -> new BusinessException("No existe credencial de firma activa para el RUC " + ruc));
        providerCatalogRepository.findByProviderCodeAndEnabledTrue(credential.getProviderCode())
                .orElseThrow(() -> new BusinessException("El proveedor de firma " + credential.getProviderCode() + " no esta habilitado."));
        SignatureCredentialSecretEntity secret = secretRepository.findByCredential(credential)
                .orElseThrow(() -> new BusinessException("No existe secreto de credencial para el RUC " + ruc));
        byte[] keystoreBytes = storageService.get(credential.getObjectKey(), credential.getObjectVersion());
        String password = cryptoService.decrypt(new CredentialCryptoService.EncryptedSecret(
                secret.getEncryptedPassword(),
                secret.getIv(),
                secret.getSalt(),
                secret.getAlgorithm(),
                secret.getKeyRef()
        ));
        return new SigningCredentialMaterial(credential, password.toCharArray(), keystoreBytes);
    }

    @Transactional
    public SignatureCredentialEntity registerP12Credential(RegisterCredentialCommand command) {
        providerCatalogRepository.findByProviderCodeAndEnabledTrue(command.providerCode())
                .orElseThrow(() -> new BusinessException("providerCode no habilitado: " + command.providerCode()));

        String objectKey = "ruc/" + command.ruc() + "/credentials/" + Instant.now().toEpochMilli() + ".p12";
        CertificateStorageService.StorageObjectRef ref = storageService.put(objectKey, command.keystoreBytes());

        CertificateMetadata metadata = readMetadata(command.keystoreBytes(), command.password().toCharArray(), command.certificateAlias());
        deactivateActiveCredentials(command.ruc());

        SignatureCredentialEntity entity = new SignatureCredentialEntity();
        entity.setRuc(command.ruc());
        entity.setRazonSocial(command.razonSocial());
        entity.setProviderCode(command.providerCode());
        entity.setCertificateAlias(metadata.alias());
        entity.setObjectKey(ref.objectKey());
        entity.setObjectVersion(ref.objectVersion());
        entity.setCertSerialNumber(metadata.serialNumber());
        entity.setCertIssuer(metadata.issuer());
        entity.setCertSubject(metadata.subject());
        entity.setCertNotBefore(metadata.notBefore());
        entity.setCertNotAfter(metadata.notAfter());
        entity.setCertFingerprintSha256(metadata.fingerprintSha256());
        entity.setSignatureProfile(command.signatureProfile().name());
        entity.setActive(true);
        SignatureCredentialEntity saved = credentialRepository.save(entity);

        CredentialCryptoService.EncryptedSecret encrypted = cryptoService.encrypt(command.password());
        SignatureCredentialSecretEntity secret = new SignatureCredentialSecretEntity();
        secret.setCredential(saved);
        secret.setEncryptedPassword(encrypted.encryptedValue());
        secret.setIv(encrypted.iv());
        secret.setSalt(encrypted.salt());
        secret.setAlgorithm(encrypted.algorithm());
        secret.setKeyRef(encrypted.keyRef() != null && !encrypted.keyRef().isBlank() ? encrypted.keyRef() : signatureProperties.keyRef());
        secretRepository.save(secret);
        return saved;
    }

    private CertificateMetadata readMetadata(byte[] keystoreBytes, char[] password, String aliasFromRequest) {
        try {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(new ByteArrayInputStream(keystoreBytes), password);
            String alias = aliasFromRequest;
            if (alias == null || alias.isBlank()) {
                alias = keyStore.aliases().nextElement();
            }
            X509Certificate cert = (X509Certificate) keyStore.getCertificate(alias);
            if (cert == null) {
                throw new BusinessException("No fue posible encontrar certificado en el archivo P12.");
            }
            return new CertificateMetadata(
                    alias,
                    cert.getSerialNumber().toString(),
                    cert.getIssuerX500Principal().getName(),
                    cert.getSubjectX500Principal().getName(),
                    cert.getNotBefore().toInstant(),
                    cert.getNotAfter().toInstant(),
                    cryptoService.sha256Hex(cert.getEncoded())
            );
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("No fue posible leer metadata del certificado P12/PFX: " + ex.getMessage());
        }
    }

    private void deactivateActiveCredentials(String ruc) {
        credentialRepository.findFirstByRucAndActiveTrueOrderByIdDesc(ruc).ifPresent(existing -> {
            existing.setActive(false);
            credentialRepository.save(existing);
        });
    }

    public record RegisterCredentialCommand(
            String ruc,
            String razonSocial,
            String providerCode,
            SignatureProfile signatureProfile,
            String certificateAlias,
            String password,
            byte[] keystoreBytes
    ) {
    }

    private record CertificateMetadata(
            String alias,
            String serialNumber,
            String issuer,
            String subject,
            Instant notBefore,
            Instant notAfter,
            String fingerprintSha256
    ) {
    }

}
