package ec.gob.sri.facturacion.infrastructure.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "signature")
public record SignatureProperties(
        String masterKey,
        String defaultProviderCode,
        String keyRef,
        List<String> allowedIssuerContains
) {
}
