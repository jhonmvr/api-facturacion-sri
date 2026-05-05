package ec.gob.sri.facturacion.infrastructure.signature.provider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import org.springframework.stereotype.Component;

@Component
public class SignerProviderRegistry {
    private final Map<String, SignerProvider> providers = new HashMap<>();

    public SignerProviderRegistry(List<SignerProvider> providers) {
        for (SignerProvider provider : providers) {
            this.providers.put(provider.providerCode(), provider);
        }
    }

    public SignerProvider resolve(String providerCode) {
        SignerProvider provider = providers.get(providerCode);
        if (provider == null) {
            throw new BusinessException("No existe adaptador de firma para providerCode " + providerCode);
        }
        return provider;
    }
}
