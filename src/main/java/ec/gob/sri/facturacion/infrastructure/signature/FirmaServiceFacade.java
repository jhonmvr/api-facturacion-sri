package ec.gob.sri.facturacion.infrastructure.signature;

import ec.gob.sri.facturacion.infrastructure.signature.provider.SignerProvider;
import ec.gob.sri.facturacion.infrastructure.signature.provider.SignerProviderRegistry;
import ec.gob.sri.facturacion.infrastructure.signature.provider.SigningCredentialMaterial;
import org.springframework.stereotype.Service;

@Service
public class FirmaServiceFacade implements FirmaService {
    private final SignatureCredentialService credentialService;
    private final SignerProviderRegistry providerRegistry;

    public FirmaServiceFacade(SignatureCredentialService credentialService,
                              SignerProviderRegistry providerRegistry) {
        this.credentialService = credentialService;
        this.providerRegistry = providerRegistry;
    }

    @Override
    public FirmaResultado firmar(FirmaRequest request) {
        SigningCredentialMaterial material = credentialService.resolveActiveCredentialByRuc(request.ruc());
        SignerProvider provider = providerRegistry.resolve(material.credential().getProviderCode());
        return provider.sign(request, material);
    }
}
