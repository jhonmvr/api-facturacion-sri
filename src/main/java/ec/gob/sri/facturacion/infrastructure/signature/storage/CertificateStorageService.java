package ec.gob.sri.facturacion.infrastructure.signature.storage;

public interface CertificateStorageService {
    StorageObjectRef put(String objectKey, byte[] content);

    byte[] get(String objectKey, String objectVersion);

    record StorageObjectRef(String objectKey, String objectVersion) {
    }
}
