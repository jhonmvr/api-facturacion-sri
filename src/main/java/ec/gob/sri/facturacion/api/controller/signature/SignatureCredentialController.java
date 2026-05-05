package ec.gob.sri.facturacion.api.controller.signature;

import java.util.Base64;

import ec.gob.sri.facturacion.application.dto.signature.RegisterSignatureCredentialRequest;
import ec.gob.sri.facturacion.application.dto.signature.RegisterSignatureCredentialResponse;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialEntity;
import ec.gob.sri.facturacion.infrastructure.signature.SignatureCredentialService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/signature/credentials")
public class SignatureCredentialController {
    private final SignatureCredentialService credentialService;

    public SignatureCredentialController(SignatureCredentialService credentialService) {
        this.credentialService = credentialService;
    }

    @PostMapping("/p12")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterSignatureCredentialResponse registerP12(@RequestBody @Valid RegisterSignatureCredentialRequest request) {
        byte[] p12Bytes = Base64.getDecoder().decode(request.p12Base64());
        SignatureCredentialEntity entity = credentialService.registerP12Credential(
                new SignatureCredentialService.RegisterCredentialCommand(
                        request.ruc(),
                        request.razonSocial(),
                        request.providerCode(),
                        request.signatureProfile(),
                        request.certificateAlias(),
                        request.password(),
                        p12Bytes
                )
        );
        return new RegisterSignatureCredentialResponse(
                entity.getId(),
                entity.getRuc(),
                entity.getProviderCode(),
                entity.getCertificateAlias(),
                entity.getCertFingerprintSha256(),
                entity.getCertNotAfter() != null ? entity.getCertNotAfter().toString() : null
        );
    }
}
