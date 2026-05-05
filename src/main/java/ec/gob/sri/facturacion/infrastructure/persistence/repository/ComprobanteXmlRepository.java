package ec.gob.sri.facturacion.infrastructure.persistence.repository;

import java.util.Optional;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteXmlEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComprobanteXmlRepository extends JpaRepository<ComprobanteXmlEntity, Long> {
    Optional<ComprobanteXmlEntity> findByComprobante(ComprobanteEntity comprobante);
}
