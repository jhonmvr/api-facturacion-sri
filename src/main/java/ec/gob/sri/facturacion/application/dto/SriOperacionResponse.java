package ec.gob.sri.facturacion.application.dto;

import ec.gob.sri.facturacion.domain.EstadoComprobante;

public record SriOperacionResponse(
        String claveAcceso,
        EstadoComprobante estadoActual,
        String mensaje) {
}
