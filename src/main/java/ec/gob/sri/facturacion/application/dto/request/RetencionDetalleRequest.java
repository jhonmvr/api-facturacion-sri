package ec.gob.sri.facturacion.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RetencionDetalleRequest(
        @NotBlank String codigo,
        @NotBlank String codigoRetencion,
        @NotNull BigDecimal baseImponible,
        @NotNull BigDecimal porcentajeRetener,
        @NotNull BigDecimal valorRetenido,
        @NotBlank String codDocSustento,
        @NotBlank String numDocSustento,
        @NotBlank String fechaEmisionDocSustento
) {
}
