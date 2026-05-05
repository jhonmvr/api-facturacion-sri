package ec.gob.sri.facturacion.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ImpuestoRequest(
        @NotBlank @Pattern(regexp = "\\d{1,2}") String codigo,
        @NotBlank String codigoPorcentaje,
        @NotNull BigDecimal baseImponible,
        @NotNull BigDecimal tarifa,
        @NotNull BigDecimal valor
) {
}
