package ec.gob.sri.facturacion.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sri")
public record SriProperties(String ambiente, Ws ws) {
    public record Ws(String recepcionUrl, String autorizacionUrl) {
    }
}
