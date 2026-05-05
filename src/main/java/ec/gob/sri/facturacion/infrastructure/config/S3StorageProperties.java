package ec.gob.sri.facturacion.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storage.s3")
public record S3StorageProperties(
        boolean enabled,
        String bucket,
        String region,
        String endpoint,
        String accessKey,
        String secretKey
) {
}
