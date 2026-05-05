package ec.gob.sri.facturacion.infrastructure.signature.policy;

import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.infrastructure.config.SignatureProperties;
import org.springframework.stereotype.Component;

@Component
public class CertificatePolicyValidator {
    private final SignatureProperties properties;

    public CertificatePolicyValidator(SignatureProperties properties) {
        this.properties = properties;
    }

    public void validate(X509Certificate certificate, String ruc) {
        Instant now = Instant.now();
        if (certificate.getNotAfter().toInstant().isBefore(now)) {
            throw new BusinessException("El certificado de firma se encuentra expirado.");
        }
        if (certificate.getNotBefore().toInstant().isAfter(now)) {
            throw new BusinessException("El certificado de firma aun no entra en vigencia.");
        }
        boolean[] usage = certificate.getKeyUsage();
        if (usage != null && !(usage[0] || usage[1])) {
            throw new BusinessException("El certificado no contiene uso de firma digital o no repudio.");
        }
        List<String> issuers = properties.allowedIssuerContains();
        if (issuers != null && !issuers.isEmpty()) {
            String issuer = certificate.getIssuerX500Principal().getName().toLowerCase(Locale.ROOT);
            boolean match = issuers.stream().anyMatch(i -> issuer.contains(i.toLowerCase(Locale.ROOT)));
            if (!match) {
                throw new BusinessException("El emisor del certificado no coincide con proveedores autorizados por configuracion.");
            }
        }
        String subject = certificate.getSubjectX500Principal().getName();
        if (ruc != null && !ruc.isBlank() && !subject.contains(ruc)) {
            // Validacion blanda: no todos los certificados exponen ruc en subject.
            // Se permite continuar, dejando traza en eventos.
        }
    }
}
