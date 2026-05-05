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
@Table(name = "sri_autorizacion")
public class SriAutorizacionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "comprobante_id")
    private ComprobanteEntity comprobante;

    @Column(nullable = false)
    private String estado;

    @Column(name = "numero_autorizacion")
    private String numeroAutorizacion;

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

    public static SriAutorizacionEntity of(ComprobanteEntity comprobante,
                                           String estado,
                                           String codigo,
                                           String numeroAutorizacion,
                                           String mensajes,
                                           String solicitudSoap,
                                           String respuestaSoap) {
        SriAutorizacionEntity entity = new SriAutorizacionEntity();
        entity.comprobante = comprobante;
        entity.estado = estado;
        entity.codigo = codigo;
        entity.numeroAutorizacion = numeroAutorizacion;
        entity.mensajes = mensajes;
        entity.solicitudSoap = solicitudSoap;
        entity.respuestaSoap = respuestaSoap;
        entity.fechaEvento = Instant.now();
        return entity;
    }

    public Long getId() {
        return id;
    }

    public ComprobanteEntity getComprobante() {
        return comprobante;
    }

    public String getEstado() {
        return estado;
    }

    public String getNumeroAutorizacion() {
        return numeroAutorizacion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensajes() {
        return mensajes;
    }

    public String getSolicitudSoap() {
        return solicitudSoap;
    }

    public String getRespuestaSoap() {
        return respuestaSoap;
    }

    public Instant getFechaEvento() {
        return fechaEvento;
    }
}
