package ec.gob.sri.facturacion.infrastructure.persistence.repository;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.SriRecepcionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SriRecepcionRepository extends JpaRepository<SriRecepcionEntity, Long> {
}
