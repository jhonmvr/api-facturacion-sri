package ec.gob.sri.facturacion.infrastructure.persistence.repository;

import java.util.Optional;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.SriAutorizacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SriAutorizacionRepository extends JpaRepository<SriAutorizacionEntity, Long> {

    Optional<SriAutorizacionEntity> findTopByComprobanteOrderByFechaEventoDesc(ComprobanteEntity comprobante);
}
