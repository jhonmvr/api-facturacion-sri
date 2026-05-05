package ec.gob.sri.facturacion.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AdicionalRequest(
        @NotBlank String nombre,
        @NotBlank String valor
) {
}
