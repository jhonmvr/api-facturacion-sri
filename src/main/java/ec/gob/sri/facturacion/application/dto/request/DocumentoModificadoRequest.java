package ec.gob.sri.facturacion.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DocumentoModificadoRequest(
        @NotBlank String codDocModificado,
        @NotBlank String numDocModificado,
        @NotBlank String fechaEmisionDocSustento,
        String motivo
) {
}
