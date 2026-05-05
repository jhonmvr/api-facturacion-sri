package ec.gob.sri.facturacion.infrastructure.persistence.repository.signature;

import java.util.Optional;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignatureCredentialRepository extends JpaRepository<SignatureCredentialEntity, Long> {
    Optional<SignatureCredentialEntity> findFirstByRucAndActiveTrueOrderByIdDesc(String ruc);
}
