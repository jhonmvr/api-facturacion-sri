package ec.gob.sri.facturacion.application.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GuiaDestinatarioRequest(
        @NotBlank String identificacionDestinatario,
        @NotBlank String razonSocialDestinatario,
        @NotBlank String dirDestinatario,
        @NotBlank String motivoTraslado,
        @NotBlank String docAduaneroUnico,
        @NotBlank String codEstabDestino,
        @NotBlank String ruta,
        @NotBlank String codDocSustento,
        @NotBlank String numDocSustento,
        @NotBlank String numAutDocSustento,
        @NotBlank String fechaEmisionDocSustento,
        @Valid @Size(min = 1) List<GuiaDestinatarioDetalleRequest> detalles
) {
}
