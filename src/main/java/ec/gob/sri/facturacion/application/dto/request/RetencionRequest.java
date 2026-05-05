package ec.gob.sri.facturacion.application.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RetencionRequest(
        @NotBlank @Pattern(regexp = "\\d{13}") String ruc,
        @NotBlank @Pattern(regexp = "\\d{6}") String serie,
        @NotBlank @Pattern(regexp = "\\d{9}") String secuencial,
        @NotBlank @Pattern(regexp = "\\d{8}") String codigoNumerico,
        @NotNull LocalDate fechaEmision,
        @NotBlank String razonSocialEmisor,
        String nombreComercial,
        @NotBlank String direccionMatriz,
        String direccionEstablecimiento,
        @NotBlank String identificacionReceptor,
        @NotBlank @Pattern(regexp = "\\d{2}") String tipoIdentificacionReceptor,
        @NotBlank String razonSocialReceptor,
        @NotBlank String periodoFiscal,
        @Valid @Size(min = 1) List<RetencionDetalleRequest> retenciones,
        @Valid List<AdicionalRequest> adicionales
) implements ComprobantePayload {
}
