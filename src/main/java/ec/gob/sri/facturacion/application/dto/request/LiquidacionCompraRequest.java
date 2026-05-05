package ec.gob.sri.facturacion.application.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de liquidación de compra electrónica.
 * <p>Los campos {@code identificacionReceptor}, {@code razonSocialReceptor} y {@code direccionReceptor}
 * del {@link ComprobantePayload} representan al <strong>proveedor</strong> (se mapean a {@code infoLiquidacionCompra} del XML).</p>
 */
public record LiquidacionCompraRequest(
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
        String direccionReceptor,
        @NotNull BigDecimal totalSinImpuestos,
        @NotNull BigDecimal totalDescuento,
        @NotNull BigDecimal importeTotal,
        @Valid @Size(min = 1) List<DetalleRequest> detalles,
        @Valid @Size(min = 1) List<PagoRequest> pagos,
        @Valid List<AdicionalRequest> adicionales
) implements ComprobantePayload {
}
