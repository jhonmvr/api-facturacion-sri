package ec.gob.sri.comprobantes.modelo.reportes;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import ec.gob.sri.comprobantes.modelo.InfoTributaria;
import ec.gob.sri.comprobantes.modelo.factura.Factura;
import ec.gob.sri.comprobantes.modelo.factura.Impuesto;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Comprueba totales y textos del RIDE sin base HSQL del escritorio (criterio FAQ: datos = XML).
 */
@ExtendWith(MockitoExtension.class)
class FacturaReporteRideTest {

    @Mock
    private SriCatalogService catalog;

    @Test
    void totalesIvaYFormaPagoSinHsql() {
        when(catalog.ivaPorcentajeEtiqueta(eq("4"), any())).thenAnswer(invocation -> {
            BigDecimal tarifa = invocation.getArgument(1);
            if (tarifa != null && tarifa.compareTo(BigDecimal.ZERO) > 0) {
                return tarifa.setScale(0, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
            }
            return "15";
        });
        when(catalog.descripcionFormaPago(eq("01"))).thenReturn(Optional.of("SIN UTILIZACION DEL SISTEMA FINANCIERO"));

        Factura f = facturaMinimaIva15();
        FacturaReporte rep = new FacturaReporte(f, catalog);
        List<TotalesComprobante> totales = rep.getTotalesComprobante();
        assertTrue(totales.stream().anyMatch(t -> "SUBTOTAL 15%".equals(t.getDescripcion())));
        assertTrue(totales.stream().anyMatch(t -> "IVA 15%".equals(t.getDescripcion())));
        List<FormasPago> fp = rep.getFormasPago();
        assertTrue(fp != null && fp.stream().anyMatch(p -> p.getFormaPago() != null && p.getFormaPago().contains("SIN UTILIZACION")));
    }

    private static Factura facturaMinimaIva15() {
        Factura f = new Factura();
        InfoTributaria it = new InfoTributaria();
        it.setAmbiente("1");
        it.setTipoEmision("1");
        it.setRazonSocial("Emisor Test");
        it.setRuc("1234567890001");
        it.setClaveAcceso("1234567890123456789012345678901234567890");
        it.setCodDoc("01");
        it.setEstab("001");
        it.setPtoEmi("001");
        it.setSecuencial("000000001");
        it.setDirMatriz("Dir");
        f.setInfoTributaria(it);

        Factura.InfoFactura info = new Factura.InfoFactura();
        info.setFechaEmision("19/04/2026");
        info.setDirEstablecimiento("Suc");
        info.setTipoIdentificacionComprador("04");
        info.setRazonSocialComprador("Cliente");
        info.setIdentificacionComprador("1717171717");
        info.setTotalSinImpuestos(new BigDecimal("100.00"));
        info.setTotalSubsidio(BigDecimal.ZERO);
        info.setTotalDescuento(BigDecimal.ZERO);
        info.setPropina(BigDecimal.ZERO);
        info.setImporteTotal(new BigDecimal("115.00"));

        Factura.InfoFactura.TotalConImpuestos tic = new Factura.InfoFactura.TotalConImpuestos();
        Factura.InfoFactura.TotalConImpuestos.TotalImpuesto ti = new Factura.InfoFactura.TotalConImpuestos.TotalImpuesto();
        ti.setCodigo("2");
        ti.setCodigoPorcentaje("4");
        ti.setBaseImponible(new BigDecimal("100.00"));
        ti.setTarifa(new BigDecimal("15"));
        ti.setValor(new BigDecimal("15.00"));
        tic.getTotalImpuesto().add(ti);
        info.setTotalConImpuestos(tic);

        Factura.InfoFactura.Pago pago = new Factura.InfoFactura.Pago();
        Factura.InfoFactura.Pago.DetallePago dp = new Factura.InfoFactura.Pago.DetallePago();
        dp.setFormaPago("01");
        dp.setTotal(new BigDecimal("115.00"));
        pago.getPagos().add(dp);
        info.setPagos(pago);

        Factura.Detalles detalles = new Factura.Detalles();
        Factura.Detalles.Detalle d = new Factura.Detalles.Detalle();
        d.setCodigoPrincipal("X");
        d.setDescripcion("Item");
        d.setCantidad(BigDecimal.ONE);
        d.setPrecioUnitario(new BigDecimal("100.00"));
        d.setPrecioSinSubsidio(new BigDecimal("100.00"));
        d.setDescuento(BigDecimal.ZERO);
        d.setPrecioTotalSinImpuesto(new BigDecimal("100.00"));
        Factura.Detalles.Detalle.Impuestos impuestosDet = new Factura.Detalles.Detalle.Impuestos();
        Impuesto im = new Impuesto();
        im.setCodigo("2");
        im.setCodigoPorcentaje("4");
        im.setTarifa(new BigDecimal("15"));
        im.setBaseImponible(new BigDecimal("100.00"));
        im.setValor(new BigDecimal("15.00"));
        impuestosDet.getImpuesto().add(im);
        d.setImpuestos(impuestosDet);
        detalles.getDetalle().add(d);
        f.setDetalles(detalles);
        f.setInfoFactura(info);

        return f;
    }
}
