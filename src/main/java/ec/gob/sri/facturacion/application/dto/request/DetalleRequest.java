package ec.gob.sri.facturacion.application.dto.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DetalleRequest(
        @NotBlank String codigoPrincipal,
        String codigoAuxiliar,
        @NotBlank String descripcion,
        @NotNull BigDecimal cantidad,
        @NotNull BigDecimal precioUnitario,
        @NotNull BigDecimal descuento,
        @NotNull BigDecimal precioTotalSinImpuesto,
        @Valid @Size(min = 1) List<ImpuestoRequest> impuestos
) {
}
