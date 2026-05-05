package ec.gob.sri.facturacion.infrastructure.signature.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import ec.gob.sri.facturacion.infrastructure.config.S3StorageProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Service
public class S3CertificateStorageService implements CertificateStorageService {
    private final S3StorageProperties props;
    private final S3Client s3Client;
    private volatile boolean bucketReady;

    public S3CertificateStorageService(S3StorageProperties props, S3Client s3Client) {
        this.props = props;
        this.s3Client = s3Client;
    }

    @PostConstruct
    void init() {
        ensureBucketIfNeeded();
    }

    @Override
    public StorageObjectRef put(String objectKey, byte[] content) {
        if (!props.enabled()) {
            try {
                Path path = Path.of("data", "certificates", objectKey);
                Files.createDirectories(path.getParent());
                Files.write(path, content);
                return new StorageObjectRef(objectKey, "local");
            } catch (IOException e) {
                throw new IllegalStateException("No fue posible almacenar certificado en filesystem local.", e);
            }
        }
        ensureBucketIfNeeded();
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(props.bucket())
                .key(objectKey)
                .build();
        s3Client.putObject(request, RequestBody.fromBytes(content));
        return new StorageObjectRef(objectKey, null);
    }

    @Override
    public byte[] get(String objectKey, String objectVersion) {
        if (!props.enabled()) {
            try {
                return Files.readAllBytes(Path.of("data", "certificates", objectKey));
            } catch (IOException e) {
                throw new IllegalStateException("No fue posible leer certificado local " + objectKey, e);
            }
        }
        ensureBucketIfNeeded();
        try {
            GetObjectRequest.Builder builder = GetObjectRequest.builder()
                    .bucket(props.bucket())
                    .key(objectKey);
            if (objectVersion != null && !objectVersion.isBlank()) {
                builder.versionId(objectVersion);
            }
            return s3Client.getObjectAsBytes(builder.build()).asByteArray();
        } catch (S3Exception ex) {
            throw new IllegalStateException("No fue posible leer certificado desde S3 para key " + objectKey, ex);
        }
    }

    private void ensureBucketIfNeeded() {
        if (!props.enabled() || bucketReady) {
            return;
        }
        synchronized (this) {
            if (!props.enabled() || bucketReady) {
                return;
            }
            String bucket = props.bucket();
            if (bucket == null || bucket.isBlank()) {
                throw new IllegalStateException("S3_ENABLED=true pero S3_BUCKET no esta configurado.");
            }
            try {
                s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
                bucketReady = true;
                return;
            } catch (S3Exception ex) {
                if (ex.statusCode() != 404) {
                    throw new IllegalStateException("No fue posible validar bucket '" + bucket + "' en S3/MinIO.", ex);
                }
            }
            try {
                s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
                bucketReady = true;
            } catch (S3Exception ex) {
                // Maneja condición de carrera cuando múltiples instancias intentan crear el bucket.
                String errorCode = ex.awsErrorDetails() != null ? ex.awsErrorDetails().errorCode() : null;
                if ("BucketAlreadyOwnedByYou".equals(errorCode)
                        || "BucketAlreadyExists".equals(errorCode)) {
                    bucketReady = true;
                    return;
                }
                throw new IllegalStateException("No fue posible crear bucket '" + bucket + "' en S3/MinIO.", ex);
            }
        }
    }
}
