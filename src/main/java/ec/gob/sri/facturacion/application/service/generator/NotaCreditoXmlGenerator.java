package ec.gob.sri.facturacion.application.service.generator;

import ec.gob.sri.facturacion.application.dto.request.DetalleRequest;
import ec.gob.sri.facturacion.application.dto.request.ImpuestoRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaCreditoRequest;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.domain.xml.XmlBuilderSupport;
import org.springframework.stereotype.Component;

@Component
public class NotaCreditoXmlGenerator extends AbstractComprobanteXmlGenerator<NotaCreditoRequest> {

    private final SriCatalogService sriCatalogService;

    public NotaCreditoXmlGenerator(SriCatalogService sriCatalogService) {
        this.sriCatalogService = sriCatalogService;
    }

    @Override
    public TipoComprobante tipo() {
        return TipoComprobante.NOTA_CREDITO;
    }

    @Override
    public Class<NotaCreditoRequest> payloadType() {
        return NotaCreditoRequest.class;
    }

    @Override
    public void validar(NotaCreditoRequest payload) {
        validarBase(payload);
        if (payload.documentoModificado() == null) {
            throw new BusinessException("Debe incluir documento modificado en nota de credito.");
        }
        if (payload.detalles() == null || payload.detalles().isEmpty()) {
            throw new BusinessException("La nota de credito requiere al menos un detalle.");
        }
    }

    @Override
    public String generarXml(NotaCreditoRequest payload, String claveAcceso, AmbienteSri ambiente) {
        StringBuilder detalles = new StringBuilder("<detalles>");
        for (DetalleRequest detalle : payload.detalles()) {
            detalles.append("<detalle>")
                    .append(XmlBuilderSupport.tag("codigoInterno", detalle.codigoPrincipal()))
                    .append(XmlBuilderSupport.optionalTag("codigoAdicional", detalle.codigoAuxiliar()))
                    .append(XmlBuilderSupport.tag("descripcion", detalle.descripcion()))
                    .append(XmlBuilderSupport.tag("cantidad", XmlBuilderSupport.money(detalle.cantidad())))
                    .append(XmlBuilderSupport.tag("precioUnitario", XmlBuilderSupport.money(detalle.precioUnitario())))
                    .append(XmlBuilderSupport.tag("descuento", XmlBuilderSupport.money(detalle.descuento())))
                    .append(XmlBuilderSupport.tag("precioTotalSinImpuesto", XmlBuilderSupport.money(detalle.precioTotalSinImpuesto())))
                    .append("<impuestos>");
            for (ImpuestoRequest impuesto : detalle.impuestos()) {
                String codigoImp = sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo());
                if ("2".equals(codigoImp)) {
                    sriCatalogService.requireIvaCodigoPorcentajeSiInformado(impuesto.codigoPorcentaje());
                }
                detalles.append("<impuesto>")
                        .append(XmlBuilderSupport.tag("codigo", codigoImp))
                        .append(XmlBuilderSupport.tag("codigoPorcentaje", impuesto.codigoPorcentaje()))
                        .append(XmlBuilderSupport.tag("tarifa", XmlBuilderSupport.money(impuesto.tarifa())))
                        .append(XmlBuilderSupport.tag("baseImponible", XmlBuilderSupport.money(impuesto.baseImponible())))
                        .append(XmlBuilderSupport.tag("valor", XmlBuilderSupport.money(impuesto.valor())))
                        .append("</impuesto>");
            }
            detalles.append("</impuestos></detalle>");
        }
        detalles.append("</detalles>");

        return """
                <notaCredito id="comprobante" version="1.1.0">
                  %s
                  <infoNotaCredito>
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                  </infoNotaCredito>
                  %s
                  %s
                </notaCredito>
                """.formatted(
                infoTributaria(payload, claveAcceso, ambiente, tipo().codigo()),
                XmlBuilderSupport.tag("fechaEmision", formatSriDate(payload.fechaEmision(), "fechaEmision")),
                XmlBuilderSupport.optionalTag("dirEstablecimiento", payload.direccionEstablecimiento()),
                XmlBuilderSupport.tag("tipoIdentificacionComprador",
                        sriCatalogService.requireTipoIdentificacionCodigo(payload.tipoIdentificacionReceptor())),
                XmlBuilderSupport.tag("razonSocialComprador", payload.razonSocialReceptor()),
                XmlBuilderSupport.tag("identificacionComprador", payload.identificacionReceptor()),
                XmlBuilderSupport.tag("codDocModificado", payload.documentoModificado().codDocModificado()),
                XmlBuilderSupport.tag("numDocModificado", payload.documentoModificado().numDocModificado()),
                XmlBuilderSupport.tag("fechaEmisionDocSustento", normalizeSriDate(payload.documentoModificado().fechaEmisionDocSustento(), "fechaEmisionDocSustento")),
                XmlBuilderSupport.tag("valorModificacion", XmlBuilderSupport.money(payload.valorModificacion())),
                XmlBuilderSupport.optionalTag("motivo", payload.documentoModificado().motivo()),
                detalles,
                infoAdicional(payload.adicionales())
        );
    }
}
