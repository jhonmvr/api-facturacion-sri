package ec.gob.sri.facturacion.infrastructure.config;

import java.util.concurrent.Executor;
import java.net.URI;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestClient;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;

@Configuration
@EnableConfigurationProperties({
        SriProperties.class,
        SignatureProperties.class,
        S3StorageProperties.class,
        ComprobanteValidationProperties.class
})
public class AppConfig {

    @Bean
    public Executor sriTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("sri-worker-");
        executor.initialize();
        return executor;
    }

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }

    @Bean
    public S3Client s3Client(S3StorageProperties props) {
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(props.region() == null || props.region().isBlank() ? "us-east-1" : props.region()))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .build());
        if (props.accessKey() != null && !props.accessKey().isBlank()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(props.accessKey(), props.secretKey())
            ));
        }
        if (props.endpoint() != null && !props.endpoint().isBlank()) {
            builder.endpointOverride(URI.create(props.endpoint()));
        }
        return builder.build();
    }
}
