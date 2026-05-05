package ec.gob.sri.facturacion.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PagoRequest(
        @NotBlank @Pattern(regexp = "\\d{2}") String formaPago,
        @NotNull BigDecimal total,
        Integer plazo,
        String unidadTiempo
) {
}
