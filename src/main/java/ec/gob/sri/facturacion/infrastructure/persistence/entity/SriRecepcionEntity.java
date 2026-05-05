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
@Table(name = "sri_recepcion")
public class SriRecepcionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "comprobante_id")
    private ComprobanteEntity comprobante;

    @Column(nullable = false)
    private String estado;

    @Column
    private String codigo;

    @Column
    private String mensajes;

    @Column(name = "solicitud_soap")
    private String solicitudSoap;

    @Column(name = "respuesta_soap")
    private String respuestaSoap;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    public static SriRecepcionEntity of(ComprobanteEntity comprobante,
                                        String estado,
                                        String codigo,
                                        String mensajes,
                                        String solicitudSoap,
                                        String respuestaSoap) {
        SriRecepcionEntity entity = new SriRecepcionEntity();
        entity.comprobante = comprobante;
        entity.estado = estado;
        entity.codigo = codigo;
        entity.mensajes = mensajes;
        entity.solicitudSoap = solicitudSoap;
        entity.respuestaSoap = respuestaSoap;
        entity.fechaEvento = Instant.now();
        return entity;
    }
}
