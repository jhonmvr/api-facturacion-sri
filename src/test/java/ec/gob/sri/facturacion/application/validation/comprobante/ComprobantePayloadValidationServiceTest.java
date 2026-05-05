package ec.gob.sri.facturacion.application.validation.comprobante;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import ec.gob.sri.facturacion.application.dto.request.AdicionalRequest;
import ec.gob.sri.facturacion.application.dto.request.DetalleRequest;
import ec.gob.sri.facturacion.application.dto.request.FacturaRequest;
import ec.gob.sri.facturacion.application.dto.request.ImpuestoRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaCreditoRequest;
import ec.gob.sri.facturacion.application.dto.request.PagoRequest;
import ec.gob.sri.facturacion.application.dto.request.DocumentoModificadoRequest;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.application.service.catalog.TaxCatalogService;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.config.ComprobanteValidationProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ComprobantePayloadValidationServiceTest {

    /**
     * Stub mínimo de {@link SriCatalogService} para pruebas unitarias sin base de datos (solo códigos oficiales).
     */
    private static SriCatalogService sriCatalogPermisivo() {
        SriCatalogService m = Mockito.mock(SriCatalogService.class);
        Mockito.when(m.requireCodigoImpuestoParaXml(Mockito.any())).thenAnswer(inv -> {
            String raw = inv.getArgument(0, String.class);
            if (raw == null || raw.isBlank()) {
                throw new BusinessException("codigo impuesto requerido en test.");
            }
            String t = raw.trim();
            if (!t.matches("\\d{1,2}")) {
                throw new BusinessException("codigo impuesto debe ser numerico en test.");
            }
            return t;
        });
        Mockito.when(m.requireFormaPagoParaXml(Mockito.any())).thenAnswer(inv -> {
            String raw = inv.getArgument(0, String.class);
            if (raw == null || raw.isBlank()) {
                throw new BusinessException("formaPago requerida en test.");
            }
            String t = raw.trim();
            if (!t.matches("\\d{2}")) {
                throw new BusinessException("formaPago debe ser dos digitos en test.");
            }
            return t;
        });
        Mockito.when(m.requireTipoIdentificacionCodigo(Mockito.anyString())).thenAnswer(inv -> {
            String raw = inv.getArgument(0, String.class);
            if (raw == null || raw.isBlank()) {
                throw new BusinessException("tipo identificacion requerido en test.");
            }
            String t = raw.trim();
            if (!t.matches("\\d{2}")) {
                throw new BusinessException("tipo identificacion debe ser dos digitos en test.");
            }
            return t;
        });
        Mockito.doNothing().when(m).requireIvaCodigoPorcentajeSiInformado(Mockito.any());
        return m;
    }

    @Test
    void validarFactura_ok() {
        TaxCatalogService catalogService = Mockito.mock(TaxCatalogService.class);
        Mockito.when(catalogService.isRateAllowed(Mockito.any(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(true);
        ComprobanteValidationProperties props = new ComprobanteValidationProperties();
        props.setStrictCatalogs(true);
        ComprobantePayloadValidationService service = new ComprobantePayloadValidationService(catalogService, sriCatalogPermisivo(), props);

        service.validar(TipoComprobante.FACTURA, facturaBase());
    }

    @Test
    void consumidorFinalNoPermitidoEnNotaCredito() {
        TaxCatalogService catalogService = Mockito.mock(TaxCatalogService.class);
        ComprobanteValidationProperties props = new ComprobanteValidationProperties();
        ComprobantePayloadValidationService service = new ComprobantePayloadValidationService(catalogService, sriCatalogPermisivo(), props);

        NotaCreditoRequest request = new NotaCreditoRequest(
                "1790012345001",
                "001001",
                "000000001",
                "12345678",
                LocalDate.now(),
                "EMISOR",
                null,
                "MATRIZ",
                "ESTAB",
                "9999999999999",
                "07",
                "CONSUMIDOR FINAL",
                new BigDecimal("10.00"),
                new BigDecimal("10.00"),
                "DOLAR",
                new DocumentoModificadoRequest("01", "001001000000001", "01/01/2026", "motivo"),
                List.of(new DetalleRequest("A1", null, "DET", new BigDecimal("1"), new BigDecimal("10"), BigDecimal.ZERO, new BigDecimal("10"),
                        List.of(new ImpuestoRequest("2", "2", new BigDecimal("10"), new BigDecimal("13"), new BigDecimal("1.3"))))),
                List.of(new AdicionalRequest("k", "v"))
        );

        Assertions.assertThrows(BusinessException.class, () -> service.validar(TipoComprobante.NOTA_CREDITO, request));
    }

    private FacturaRequest facturaBase() {
        return new FacturaRequest(
                "1790012345001",
                "001001",
                "000000001",
                "12345678",
                LocalDate.now(),
                "EMISOR S.A.",
                "COMERCIAL",
                "MATRIZ",
                "ESTAB",
                "0912345678",
                "05",
                "CLIENTE",
                "DIR",
                null,
                new BigDecimal("10.00"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("11.30"),
                List.of(new DetalleRequest(
                        "A1",
                        null,
                        "DETALLE",
                        new BigDecimal("1"),
                        new BigDecimal("10"),
                        BigDecimal.ZERO,
                        new BigDecimal("10"),
                        List.of(new ImpuestoRequest("2", "2", new BigDecimal("10"), new BigDecimal("13"), new BigDecimal("1.3")))
                )),
                List.of(new PagoRequest("01", new BigDecimal("11.30"), null, null)),
                List.of()
        );
    }
}
