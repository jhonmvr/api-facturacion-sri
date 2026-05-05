package ec.gob.sri.facturacion.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "evento_comprobante")
public class EventoComprobanteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "comprobante_id")
    private ComprobanteEntity comprobante;

    @Column(name = "tipo_evento", nullable = false)
    private String tipoEvento;

    @Column
    private String detalle;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    public static EventoComprobanteEntity of(ComprobanteEntity comprobante, String tipoEvento, String detalle) {
        EventoComprobanteEntity entity = new EventoComprobanteEntity();
        entity.comprobante = comprobante;
        entity.tipoEvento = tipoEvento;
        entity.detalle = detalle;
        entity.fechaEvento = Instant.now();
        return entity;
    }
}
