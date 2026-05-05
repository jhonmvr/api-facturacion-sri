package ec.gob.sri.facturacion.application.dto;

import java.time.LocalDate;

import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.domain.TipoComprobante;

public record ComprobanteResponse(
        Long id,
        TipoComprobante tipo,
        String claveAcceso,
        EstadoComprobante estado,
        String ambiente,
        String ruc,
        String serie,
        String secuencial,
        LocalDate fechaEmision) {
}
