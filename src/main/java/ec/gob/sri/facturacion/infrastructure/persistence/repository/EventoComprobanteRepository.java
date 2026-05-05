package ec.gob.sri.facturacion.infrastructure.persistence.repository;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.EventoComprobanteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoComprobanteRepository extends JpaRepository<EventoComprobanteEntity, Long> {
}
