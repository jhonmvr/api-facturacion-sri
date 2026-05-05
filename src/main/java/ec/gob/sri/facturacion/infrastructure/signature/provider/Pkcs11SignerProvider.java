package ec.gob.sri.facturacion.infrastructure.signature.provider;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.infrastructure.signature.FirmaService;
import ec.gob.sri.facturacion.infrastructure.signature.SignatureProviderType;
import org.springframework.stereotype.Component;

@Component
public class Pkcs11SignerProvider implements SignerProvider {
    @Override
    public SignatureProviderType type() {
        return SignatureProviderType.PKCS11;
    }

    @Override
    public String providerCode() {
        return "SECURITY_DATA_PKCS11";
    }

    @Override
    public FirmaService.FirmaResultado sign(FirmaService.FirmaRequest request, SigningCredentialMaterial material) {
        throw new BusinessException("Proveedor PKCS11 configurado, pero el adaptador nativo aun no esta implementado en este entorno.");
    }
}
