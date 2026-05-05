package ec.gob.sri.facturacion.infrastructure.persistence.entity.signature;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "signature_credential_secret")
public class SignatureCredentialSecretEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "credential_id")
    private SignatureCredentialEntity credential;

    @Column(name = "encrypted_password", nullable = false)
    private String encryptedPassword;

    @Column(name = "key_ref", nullable = false)
    private String keyRef;

    @Column(name = "algorithm", nullable = false)
    private String algorithm;

    @Column(nullable = false)
    private String iv;

    @Column(nullable = false)
    private String salt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public SignatureCredentialEntity getCredential() {
        return credential;
    }

    public void setCredential(SignatureCredentialEntity credential) {
        this.credential = credential;
    }

    public String getEncryptedPassword() {
        return encryptedPassword;
    }

    public void setEncryptedPassword(String encryptedPassword) {
        this.encryptedPassword = encryptedPassword;
    }

    public String getKeyRef() {
        return keyRef;
    }

    public void setKeyRef(String keyRef) {
        this.keyRef = keyRef;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }
}
