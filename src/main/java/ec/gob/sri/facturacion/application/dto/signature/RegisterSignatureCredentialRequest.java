package ec.gob.sri.facturacion.application.dto.signature;

import ec.gob.sri.facturacion.infrastructure.signature.SignatureProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RegisterSignatureCredentialRequest(
        @NotBlank @Pattern(regexp = "\\d{13}") String ruc,
        @NotBlank String razonSocial,
        @NotBlank String providerCode,
        @NotNull SignatureProfile signatureProfile,
        String certificateAlias,
        @NotBlank String password,
        @NotBlank String p12Base64
) {
}
