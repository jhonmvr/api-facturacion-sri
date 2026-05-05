package ec.gob.sri.facturacion.infrastructure.signature.provider;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialEntity;

public record SigningCredentialMaterial(
        SignatureCredentialEntity credential,
        char[] password,
        byte[] keystoreBytes
) {
}
