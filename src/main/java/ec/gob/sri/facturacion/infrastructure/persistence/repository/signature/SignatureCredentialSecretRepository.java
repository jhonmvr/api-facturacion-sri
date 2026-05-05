package ec.gob.sri.facturacion.infrastructure.persistence.repository.signature;

import java.util.Optional;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialSecretEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignatureCredentialSecretRepository extends JpaRepository<SignatureCredentialSecretEntity, Long> {
    Optional<SignatureCredentialSecretEntity> findByCredential(SignatureCredentialEntity credential);
}
