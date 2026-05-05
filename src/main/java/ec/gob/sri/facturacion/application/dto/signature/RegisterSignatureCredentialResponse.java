package ec.gob.sri.facturacion.application.dto.signature;

public record RegisterSignatureCredentialResponse(
        Long credentialId,
        String ruc,
        String providerCode,
        String certificateAlias,
        String certFingerprintSha256,
        String certNotAfter
) {
}
