package ec.gob.sri.facturacion.infrastructure.signature.provider;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.infrastructure.signature.FirmaService;
import ec.gob.sri.facturacion.infrastructure.signature.SignatureProviderType;
import org.springframework.stereotype.Component;

@Component
public class RemoteSignerProvider implements SignerProvider {
    @Override
    public SignatureProviderType type() {
        return SignatureProviderType.REMOTE;
    }

    @Override
    public String providerCode() {
        return "REMOTE_PROVIDER";
    }

    @Override
    public FirmaService.FirmaResultado sign(FirmaService.FirmaRequest request, SigningCredentialMaterial material) {
        throw new BusinessException("Proveedor de firma remota configurado, pero su integracion API aun no fue implementada.");
    }
}
