package ec.gob.sri.facturacion.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComprobanteRepository extends JpaRepository<ComprobanteEntity, Long> {
    Optional<ComprobanteEntity> findByClaveAcceso(String claveAcceso);

    List<ComprobanteEntity> findByEstadoAndTipo(EstadoComprobante estado, TipoComprobante tipo);

    Optional<ComprobanteEntity> findTopByTipoOrderByIdDesc(TipoComprobante tipo);

    Optional<ComprobanteEntity> findByClaveAccesoAndRuc(String claveAcceso, String ruc);

    List<ComprobanteEntity> findByRuc(String ruc);

    List<ComprobanteEntity> findByRucAndEstadoAndTipo(String ruc, EstadoComprobante estado, TipoComprobante tipo);
}
