package ec.gob.sri.facturacion.infrastructure.signature.provider;

import ec.gob.sri.facturacion.infrastructure.signature.FirmaService;
import ec.gob.sri.facturacion.infrastructure.signature.SignatureProviderType;

public interface SignerProvider {
    SignatureProviderType type();

    String providerCode();

    FirmaService.FirmaResultado sign(FirmaService.FirmaRequest request, SigningCredentialMaterial material);
}
