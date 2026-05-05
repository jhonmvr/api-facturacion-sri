package ec.gob.sri.facturacion.infrastructure.signature.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import ec.gob.sri.facturacion.infrastructure.config.SignatureProperties;
import org.springframework.stereotype.Service;

@Service
public class CredentialCryptoService {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int SALT_LENGTH = 16;
    private static final int TAG_LENGTH = 128;

    private final SignatureProperties signatureProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public CredentialCryptoService(SignatureProperties signatureProperties) {
        this.signatureProperties = signatureProperties;
    }

    public EncryptedSecret encrypt(String plainText) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            byte[] salt = new byte[SALT_LENGTH];
            secureRandom.nextBytes(iv);
            secureRandom.nextBytes(salt);
            SecretKey key = deriveKey(salt);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return new EncryptedSecret(
                    Base64.getEncoder().encodeToString(encrypted),
                    Base64.getEncoder().encodeToString(iv),
                    Base64.getEncoder().encodeToString(salt),
                    ALGORITHM,
                    signatureProperties.keyRef()
            );
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible cifrar secreto de credencial.", ex);
        }
    }

    public String decrypt(EncryptedSecret encryptedSecret) {
        try {
            SecretKey key = deriveKey(Base64.getDecoder().decode(encryptedSecret.salt()));
            Cipher cipher = Cipher.getInstance(encryptedSecret.algorithm());
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    key,
                    new GCMParameterSpec(TAG_LENGTH, Base64.getDecoder().decode(encryptedSecret.iv()))
            );
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedSecret.encryptedValue()));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible descifrar secreto de credencial.", ex);
        }
    }

    private SecretKey deriveKey(byte[] salt) throws Exception {
        String masterKey = signatureProperties.masterKey();
        if (masterKey == null || masterKey.isBlank()) {
            throw new IllegalStateException("signature.master-key no configurada.");
        }
        PBEKeySpec spec = new PBEKeySpec(masterKey.toCharArray(), salt, 65536, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] encoded = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(encoded, "AES");
    }

    public String sha256Hex(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest(bytes);
            StringBuilder sb = new StringBuilder();
            for (byte b : result) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible calcular SHA-256.", ex);
        }
    }

    public record EncryptedSecret(
            String encryptedValue,
            String iv,
            String salt,
            String algorithm,
            String keyRef
    ) {
    }
}
