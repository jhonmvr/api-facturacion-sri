package ec.gob.sri.facturacion.infrastructure.signature;

import java.util.List;

import ec.gob.sri.facturacion.infrastructure.config.SignatureProperties;
import ec.gob.sri.facturacion.infrastructure.signature.crypto.CredentialCryptoService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class CredentialCryptoServiceTest {

    @Test
    void encryptAndDecryptRoundTrip() {
        SignatureProperties properties = new SignatureProperties(
                "unit-test-master-key",
                "P12_GENERIC",
                "unit-key-ref",
                List.of("SECURITY DATA")
        );
        CredentialCryptoService service = new CredentialCryptoService(properties);
        String source = "clave-super-secreta";
        CredentialCryptoService.EncryptedSecret encrypted = service.encrypt(source);

        assertNotEquals(source, encrypted.encryptedValue());
        assertEquals(source, service.decrypt(encrypted));
    }
}
