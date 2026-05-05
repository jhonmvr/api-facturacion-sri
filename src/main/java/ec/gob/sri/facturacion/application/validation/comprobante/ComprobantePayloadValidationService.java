package ec.gob.sri.facturacion.application.validation.comprobante;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import ec.gob.sri.facturacion.application.dto.request.ComprobantePayload;
import ec.gob.sri.facturacion.application.dto.request.FacturaRequest;
import ec.gob.sri.facturacion.application.dto.request.LiquidacionCompraRequest;
import ec.gob.sri.facturacion.application.dto.request.GuiaDestinatarioRequest;
import ec.gob.sri.facturacion.application.dto.request.GuiaRemisionRequest;
import ec.gob.sri.facturacion.application.dto.request.ImpuestoRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaCreditoRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaDebitoRequest;
import ec.gob.sri.facturacion.application.dto.request.RetencionDetalleRequest;
import ec.gob.sri.facturacion.application.dto.request.RetencionRequest;
import ec.gob.sri.facturacion.application.dto.request.PagoRequest;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.application.service.catalog.TaxCatalogService;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.domain.catalog.TaxCatalogType;
import ec.gob.sri.facturacion.infrastructure.config.ComprobanteValidationProperties;
import org.springframework.stereotype.Component;

@Component
public class ComprobantePayloadValidationService {
    private static final DateTimeFormatter DD_MM_YYYY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MM_YYYY = DateTimeFormatter.ofPattern("MM/yyyy");
    private final TaxCatalogService taxCatalogService;
    private final SriCatalogService sriCatalogService;
    private final ComprobanteValidationProperties validationProperties;

    public ComprobantePayloadValidationService(TaxCatalogService taxCatalogService,
                                               SriCatalogService sriCatalogService,
                                               ComprobanteValidationProperties validationProperties) {
        this.taxCatalogService = taxCatalogService;
        this.sriCatalogService = sriCatalogService;
        this.validationProperties = validationProperties;
    }

    public void validar(TipoComprobante tipo, ComprobantePayload payload) {
        requireDigits("ruc", payload.ruc(), 13);
        requireDigits("serie", payload.serie(), 6);
        requireDigits("secuencial", payload.secuencial(), 9);
        requireDigits("codigoNumerico", payload.codigoNumerico(), 8);
        if (payload.fechaEmision() == null) {
            throw new BusinessException("El campo fechaEmision es obligatorio.");
        }

        String identificacion = payload.identificacionReceptor();
        if (identificacion == null || identificacion.isBlank()) {
            throw new BusinessException("La identificacion del receptor es obligatoria.");
        }

        // Regla SRI: consumidor final solo aplica a factura.
        String idTrim = identificacion.trim();

        if (!TipoComprobante.FACTURA.equals(tipo) && "9999999999999".equals(idTrim)) {
            throw new BusinessException("Consumidor final (9999999999999) solo aplica en facturas.");
        }

        if (tipo == TipoComprobante.GUIA_REMISION) {
            if (!"9999999999999".equals(idTrim) && !(idTrim.matches("\\d{10}") || idTrim.matches("\\d{13}"))) {
                throw new BusinessException(
                        "La identificacion del receptor debe ser cedula (10) o RUC (13), salvo consumidor final.");
            }
        } else if (tipo == TipoComprobante.FACTURA
                || tipo == TipoComprobante.LIQUIDACION_COMPRA
                || tipo == TipoComprobante.NOTA_CREDITO
                || tipo == TipoComprobante.NOTA_DEBITO
                || tipo == TipoComprobante.RETENCION) {
            String tipoId = tipoIdentificacionReceptorDe(payload, tipo);
            sriCatalogService.requireTipoIdentificacionCodigo(tipoId);
            validarCoherenciaTipoIdentificacionConDocumento(tipoId, idTrim);
        }

        switch (tipo) {
            case FACTURA:
                validarFactura((FacturaRequest) payload);
                break;
            case LIQUIDACION_COMPRA:
                validarLiquidacionCompra((LiquidacionCompraRequest) payload);
                break;
            case NOTA_CREDITO:
                validarNotaCredito((NotaCreditoRequest) payload);
                break;
            case NOTA_DEBITO:
                validarNotaDebito((NotaDebitoRequest) payload);
                break;
            case GUIA_REMISION:
                validarGuia((GuiaRemisionRequest) payload);
                break;
            case RETENCION:
                validarRetencion((RetencionRequest) payload);
                break;
            default:
                throw new BusinessException("Tipo de comprobante no soportado: " + tipo);
        }
    }

    private static String tipoIdentificacionReceptorDe(ComprobantePayload payload, TipoComprobante tipo) {
        return switch (tipo) {
            case FACTURA -> ((FacturaRequest) payload).tipoIdentificacionReceptor();
            case LIQUIDACION_COMPRA -> ((LiquidacionCompraRequest) payload).tipoIdentificacionReceptor();
            case NOTA_CREDITO -> ((NotaCreditoRequest) payload).tipoIdentificacionReceptor();
            case NOTA_DEBITO -> ((NotaDebitoRequest) payload).tipoIdentificacionReceptor();
            case RETENCION -> ((RetencionRequest) payload).tipoIdentificacionReceptor();
            default -> throw new BusinessException("tipoIdentificacionReceptor no aplica a " + tipo);
        };
    }

    /**
     * Coherencia entre código Tabla 6 y número de identificación (alineado a {@code ComprobanteXmlValidationService}).
     */
    private static void validarCoherenciaTipoIdentificacionConDocumento(String tipoId, String identificacion) {
        switch (tipoId) {
            case "04":
                if (!identificacion.matches("\\d{13}")) {
                    throw new BusinessException("Para tipoIdentificacionReceptor 04 (RUC) la identificacion debe tener 13 digitos.");
                }
                break;
            case "05":
                if (!identificacion.matches("\\d{10}")) {
                    throw new BusinessException("Para tipoIdentificacionReceptor 05 (cedula) la identificacion debe tener 10 digitos.");
                }
                break;
            case "07":
                if (!"9999999999999".equals(identificacion)) {
                    throw new BusinessException("Para tipoIdentificacionReceptor 07 (consumidor final) la identificacion debe ser 9999999999999.");
                }
                break;
            case "06":
            case "08":
                if (identificacion.isBlank()) {
                    throw new BusinessException("La identificacion no puede estar vacia para tipo " + tipoId + ".");
                }
                break;
            default:
                if (identificacion.isBlank()) {
                    throw new BusinessException("La identificacion no puede estar vacia.");
                }
        }
    }

    private void requireDigits(String field, String value, int exactLength) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("El campo " + field + " es obligatorio.");
        }
        String trimmed = value.trim();
        if (!trimmed.chars().allMatch(Character::isDigit)) {
            throw new BusinessException("El campo " + field + " debe contener solo numeros.");
        }
        if (trimmed.length() != exactLength) {
            throw new BusinessException("El campo " + field + " debe tener exactamente " + exactLength + " digitos.");
        }
    }

    private void validarFactura(FacturaRequest payload) {
        requirePositive("totalSinImpuestos", payload.totalSinImpuestos());
        requirePositiveOrZero("totalDescuento", payload.totalDescuento());
        requirePositiveOrZero("propina", payload.propina());
        requirePositive("importeTotal", payload.importeTotal());
        for (PagoRequest pago : payload.pagos()) {
            sriCatalogService.requireFormaPagoParaXml(pago.formaPago());
        }
        validateIvaCatalog(payload);
    }

    private void validarLiquidacionCompra(LiquidacionCompraRequest payload) {
        requirePositive("totalSinImpuestos", payload.totalSinImpuestos());
        requirePositiveOrZero("totalDescuento", payload.totalDescuento());
        requirePositive("importeTotal", payload.importeTotal());
        for (PagoRequest pago : payload.pagos()) {
            sriCatalogService.requireFormaPagoParaXml(pago.formaPago());
        }
        validateIvaCatalog(payload);
    }

    private void validarNotaCredito(NotaCreditoRequest payload) {
        requirePositive("totalSinImpuestos", payload.totalSinImpuestos());
        requirePositive("valorModificacion", payload.valorModificacion());
        normalizeDate(payload.documentoModificado().fechaEmisionDocSustento(), "fechaEmisionDocSustento");
        validateIvaCatalog(payload);
    }

    private void validarNotaDebito(NotaDebitoRequest payload) {
        requirePositive("totalSinImpuestos", payload.totalSinImpuestos());
        requirePositive("valorTotal", payload.valorTotal());
        normalizeDate(payload.documentoModificado().fechaEmisionDocSustento(), "fechaEmisionDocSustento");
        if (payload.pagos() != null) {
            for (PagoRequest pago : payload.pagos()) {
                sriCatalogService.requireFormaPagoParaXml(pago.formaPago());
            }
        }
        for (ImpuestoRequest impuesto : payload.impuestos()) {
            String codigoImp = sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo());
            if ("2".equals(codigoImp)) {
                sriCatalogService.requireIvaCodigoPorcentajeSiInformado(impuesto.codigoPorcentaje());
            }
            validateRateCatalog(TaxCatalogType.IVA, codigoImp, impuesto.codigoPorcentaje(), impuesto.tarifa(), payload.fechaEmision());
        }
    }

    private void validarGuia(GuiaRemisionRequest payload) {
        requireDigits("rucTransportista", payload.rucTransportista(), 13);
        sriCatalogService.requireTipoIdentificacionCodigo(payload.tipoIdentificacionTransportista());
        LocalDate fechaEmision = payload.fechaEmision();
        LocalDate fechaInicio = normalizeDate(payload.fechaInicioTransporte(), "fechaInicioTransporte");
        LocalDate fechaFin = normalizeDate(payload.fechaFinTransporte(), "fechaFinTransporte");
        if (fechaInicio.isBefore(fechaEmision)) {
            throw new BusinessException("fechaInicioTransporte no puede ser menor a fechaEmision.");
        }
        if (fechaFin.isBefore(fechaInicio)) {
            throw new BusinessException("fechaFinTransporte no puede ser menor a fechaInicioTransporte.");
        }
        for (GuiaDestinatarioRequest destinatario : payload.destinatarios()) {
            normalizeDate(destinatario.fechaEmisionDocSustento(), "fechaEmisionDocSustento");
        }
    }

    private void validarRetencion(RetencionRequest payload) {
        if (!payload.periodoFiscal().matches("\\d{2}/\\d{4}")) {
            throw new BusinessException("periodoFiscal debe tener formato MM/yyyy.");
        }
        parseMonthYear(payload.periodoFiscal(), "periodoFiscal");
        for (RetencionDetalleRequest detalle : payload.retenciones()) {
            normalizeDate(detalle.fechaEmisionDocSustento(), "fechaEmisionDocSustento");
            requirePositive("baseImponible", detalle.baseImponible());
            requirePositiveOrZero("porcentajeRetener", detalle.porcentajeRetener());
            requirePositiveOrZero("valorRetenido", detalle.valorRetenido());
            validateRateCatalog(TaxCatalogType.RETENCION, detalle.codigo(), detalle.codigoRetencion(), detalle.porcentajeRetener(), payload.fechaEmision());
        }
    }

    private void validateIvaCatalog(ec.gob.sri.facturacion.application.dto.request.ComprobantePayload payload) {
        if (payload instanceof LiquidacionCompraRequest liquidacion) {
            liquidacion.detalles().forEach(detalle ->
                    detalle.impuestos().forEach(impuesto -> {
                        String codigoImp = sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo());
                        if ("2".equals(codigoImp)) {
                            sriCatalogService.requireIvaCodigoPorcentajeSiInformado(impuesto.codigoPorcentaje());
                        }
                        validateRateCatalog(TaxCatalogType.IVA, codigoImp, impuesto.codigoPorcentaje(), impuesto.tarifa(), payload.fechaEmision());
                    })
            );
            return;
        }
        if (!(payload instanceof FacturaRequest)) {
            if (payload instanceof NotaCreditoRequest) {
                NotaCreditoRequest notaCredito = (NotaCreditoRequest) payload;
                notaCredito.detalles().forEach(detalle ->
                        detalle.impuestos().forEach(impuesto -> {
                            String codigoImp = sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo());
                            if ("2".equals(codigoImp)) {
                                sriCatalogService.requireIvaCodigoPorcentajeSiInformado(impuesto.codigoPorcentaje());
                            }
                            validateRateCatalog(TaxCatalogType.IVA, codigoImp, impuesto.codigoPorcentaje(), impuesto.tarifa(), payload.fechaEmision());
                        })
                );
            }
            return;
        }
        FacturaRequest factura = (FacturaRequest) payload;
        factura.detalles().forEach(detalle ->
                detalle.impuestos().forEach(impuesto -> {
                    String codigoImp = sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo());
                    if ("2".equals(codigoImp)) {
                        sriCatalogService.requireIvaCodigoPorcentajeSiInformado(impuesto.codigoPorcentaje());
                    }
                    validateRateCatalog(TaxCatalogType.IVA, codigoImp, impuesto.codigoPorcentaje(), impuesto.tarifa(), payload.fechaEmision());
                })
        );
    }

    private void validateRateCatalog(TaxCatalogType type,
                                     String mainCode,
                                     String auxCode,
                                     BigDecimal rate,
                                     LocalDate emissionDate) {
        boolean allowed = taxCatalogService.isRateAllowed(type, mainCode, auxCode, rate, emissionDate);
        if (!allowed && validationProperties.isStrictCatalogs()) {
            throw new BusinessException("Catalogo no vigente para type=" + type + ", mainCode=" + mainCode + ", auxCode=" + auxCode + ", rate=" + rate);
        }
    }

    private void requirePositive(String field, BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El campo " + field + " debe ser mayor a 0.");
        }
    }

    private void requirePositiveOrZero(String field, BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("El campo " + field + " no puede ser negativo.");
        }
    }

    private LocalDate normalizeDate(String rawDate, String fieldName) {
        if (rawDate == null || rawDate.isBlank()) {
            throw new BusinessException("El campo " + fieldName + " es obligatorio.");
        }
        String value = rawDate.trim();
        try {
            if (value.contains("-")) {
                return LocalDate.parse(value);
            }
            return LocalDate.parse(value, DD_MM_YYYY);
        } catch (DateTimeParseException ex) {
            throw new BusinessException("Formato invalido para " + fieldName + ". Use dd/MM/yyyy o yyyy-MM-dd.");
        }
    }

    private void parseMonthYear(String rawValue, String fieldName) {
        try {
            MM_YYYY.parse(rawValue);
        } catch (DateTimeParseException ex) {
            throw new BusinessException("Formato invalido para " + fieldName + ". Use MM/yyyy.");
        }
    }
}
