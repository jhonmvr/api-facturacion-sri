package ec.gob.sri.facturacion.application.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NotaDebitoRequest(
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
        @NotNull BigDecimal totalSinImpuestos,
        @NotNull BigDecimal valorTotal,
        @Valid @NotNull DocumentoModificadoRequest documentoModificado,
        @Valid @Size(min = 1) List<ImpuestoRequest> impuestos,
        @Valid @Size(min = 1) List<NotaDebitoMotivoRequest> motivos,
        @Valid List<PagoRequest> pagos,
        @Valid List<AdicionalRequest> adicionales
) implements ComprobantePayload {
}
