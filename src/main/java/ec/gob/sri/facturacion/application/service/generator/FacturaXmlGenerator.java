package ec.gob.sri.facturacion.application.service.generator;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import ec.gob.sri.facturacion.application.dto.request.DetalleRequest;
import ec.gob.sri.facturacion.application.dto.request.FacturaRequest;
import ec.gob.sri.facturacion.application.dto.request.ImpuestoRequest;
import ec.gob.sri.facturacion.application.dto.request.PagoRequest;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.domain.xml.XmlBuilderSupport;
import org.springframework.stereotype.Component;

@Component
public class FacturaXmlGenerator extends AbstractComprobanteXmlGenerator<FacturaRequest> {

    private final SriCatalogService sriCatalogService;

    public FacturaXmlGenerator(SriCatalogService sriCatalogService) {
        this.sriCatalogService = sriCatalogService;
    }

    @Override
    public TipoComprobante tipo() {
        return TipoComprobante.FACTURA;
    }

    @Override
    public Class<FacturaRequest> payloadType() {
        return FacturaRequest.class;
    }

    @Override
    public void validar(FacturaRequest payload) {
        validarBase(payload);
        if (payload.detalles() == null || payload.detalles().isEmpty()) {
            throw new BusinessException("La factura debe tener al menos un detalle.");
        }
        if (payload.pagos() == null || payload.pagos().isEmpty()) {
            throw new BusinessException("La factura debe incluir formas de pago.");
        }
    }

    @Override
    public String generarXml(FacturaRequest payload, String claveAcceso, AmbienteSri ambiente) {
        StringBuilder detalles = new StringBuilder("<detalles>");
        for (DetalleRequest detalle : payload.detalles()) {
            detalles.append("<detalle>")
                    .append(XmlBuilderSupport.tag("codigoPrincipal", detalle.codigoPrincipal()))
                    .append(XmlBuilderSupport.optionalTag("codigoAuxiliar", detalle.codigoAuxiliar()))
                    .append(XmlBuilderSupport.tag("descripcion", detalle.descripcion()))
                    .append(XmlBuilderSupport.tag("cantidad", XmlBuilderSupport.money(detalle.cantidad())))
                    .append(XmlBuilderSupport.tag("precioUnitario", XmlBuilderSupport.money(detalle.precioUnitario())))
                    .append(XmlBuilderSupport.tag("descuento", XmlBuilderSupport.money(detalle.descuento())))
                    .append(XmlBuilderSupport.tag("precioTotalSinImpuesto", XmlBuilderSupport.money(detalle.precioTotalSinImpuesto())))
                    .append("<impuestos>");
            for (ImpuestoRequest impuesto : detalle.impuestos()) {
                String codigoImpuesto = sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo());
                if ("2".equals(codigoImpuesto)) {
                    sriCatalogService.requireIvaCodigoPorcentajeSiInformado(impuesto.codigoPorcentaje());
                }
                detalles.append("<impuesto>")
                        .append(XmlBuilderSupport.tag("codigo", codigoImpuesto))
                        .append(XmlBuilderSupport.tag("codigoPorcentaje", impuesto.codigoPorcentaje()))
                        .append(XmlBuilderSupport.tag("tarifa", XmlBuilderSupport.money(impuesto.tarifa())))
                        .append(XmlBuilderSupport.tag("baseImponible", XmlBuilderSupport.money(impuesto.baseImponible())))
                        .append(XmlBuilderSupport.tag("valor", XmlBuilderSupport.money(impuesto.valor())))
                        .append("</impuesto>");
            }
            detalles.append("</impuestos></detalle>");
        }
        detalles.append("</detalles>");

        StringBuilder pagos = new StringBuilder("<pagos>");
        for (PagoRequest pago : payload.pagos()) {
            String formaPago = sriCatalogService.requireFormaPagoParaXml(pago.formaPago());
            pagos.append("<pago>")
                    .append(XmlBuilderSupport.tag("formaPago", formaPago))
                    .append(XmlBuilderSupport.tag("total", XmlBuilderSupport.money(pago.total())))
                    .append(pago.plazo() != null ? XmlBuilderSupport.tag("plazo", String.valueOf(pago.plazo())) : "")
                    .append(XmlBuilderSupport.optionalTag("unidadTiempo", pago.unidadTiempo()))
                    .append("</pago>");
        }
        pagos.append("</pagos>");

        String totalConImpuestos = buildTotalConImpuestos(payload);

        String xml = """
                <factura id="comprobante" version="2.1.0">
                  %s
                  <infoFactura>
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                  </infoFactura>
                  %s
                  %s
                </factura>
                """.formatted(
                infoTributaria(payload, claveAcceso, ambiente, tipo().codigo()),
                XmlBuilderSupport.tag("fechaEmision", formatSriDate(payload.fechaEmision(), "fechaEmision")),
                XmlBuilderSupport.optionalTag("dirEstablecimiento", payload.direccionEstablecimiento()),
                XmlBuilderSupport.optionalTag("guiaRemision", payload.guiaRemision()),
                XmlBuilderSupport.tag("tipoIdentificacionComprador",
                        sriCatalogService.requireTipoIdentificacionCodigo(payload.tipoIdentificacionReceptor())),
                XmlBuilderSupport.tag("razonSocialComprador", payload.razonSocialReceptor()),
                XmlBuilderSupport.tag("identificacionComprador", payload.identificacionReceptor()),
                XmlBuilderSupport.optionalTag("direccionComprador", payload.direccionReceptor()),
                XmlBuilderSupport.tag("totalSinImpuestos", XmlBuilderSupport.money(payload.totalSinImpuestos())),
                XmlBuilderSupport.tag("totalDescuento", XmlBuilderSupport.money(payload.totalDescuento())),
                totalConImpuestos,
                XmlBuilderSupport.tag("propina", XmlBuilderSupport.money(payload.propina())),
                XmlBuilderSupport.tag("importeTotal", XmlBuilderSupport.money(payload.importeTotal())),
                pagos,
                detalles,
                infoAdicional(payload.adicionales())
        );

        return xml;
    }

    private String buildTotalConImpuestos(FacturaRequest payload) {
        Map<ImpuestoKey, TotalesImpuesto> acumulados = new LinkedHashMap<>();
        for (DetalleRequest detalle : payload.detalles()) {
            for (ImpuestoRequest impuesto : detalle.impuestos()) {
                ImpuestoKey key = new ImpuestoKey(
                        sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo()),
                        impuesto.codigoPorcentaje(),
                        impuesto.tarifa() == null ? BigDecimal.ZERO : impuesto.tarifa()
                );
                TotalesImpuesto totales = acumulados.computeIfAbsent(key, ignored -> new TotalesImpuesto());
                totales.baseImponible = totales.baseImponible.add(impuesto.baseImponible());
                totales.valor = totales.valor.add(impuesto.valor());
            }
        }
        StringBuilder xml = new StringBuilder("<totalConImpuestos>");
        for (Map.Entry<ImpuestoKey, TotalesImpuesto> entry : acumulados.entrySet()) {
            ImpuestoKey key = entry.getKey();
            TotalesImpuesto totales = entry.getValue();
            xml.append("<totalImpuesto>")
                    .append(XmlBuilderSupport.tag("codigo", key.codigo()))
                    .append(XmlBuilderSupport.tag("codigoPorcentaje", key.codigoPorcentaje()))
                    .append(XmlBuilderSupport.tag("baseImponible", XmlBuilderSupport.money(totales.baseImponible)))
                    .append(XmlBuilderSupport.tag("tarifa", XmlBuilderSupport.money(key.tarifa())))
                    .append(XmlBuilderSupport.tag("valor", XmlBuilderSupport.money(totales.valor)))
                    .append("</totalImpuesto>");
        }
        xml.append("</totalConImpuestos>");
        return xml.toString();
    }

    private record ImpuestoKey(String codigo, String codigoPorcentaje, BigDecimal tarifa) {
    }

    private static final class TotalesImpuesto {
        private BigDecimal baseImponible = BigDecimal.ZERO;
        private BigDecimal valor = BigDecimal.ZERO;
    }
}
