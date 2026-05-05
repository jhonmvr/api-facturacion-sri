package ec.gob.sri.facturacion.application.dto;

import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.domain.TipoComprobante;

public record CreateComprobanteResponse(
        Long id,
        TipoComprobante tipo,
        String claveAcceso,
        EstadoComprobante estado) {
}
