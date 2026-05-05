package ec.gob.sri.facturacion.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotaDebitoMotivoRequest(
        @NotBlank String razon,
        @NotNull BigDecimal valor
) {
}
