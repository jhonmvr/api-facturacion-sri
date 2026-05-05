package ec.gob.sri.facturacion.application.service.generator;

import ec.gob.sri.facturacion.application.dto.request.ImpuestoRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaDebitoMotivoRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaDebitoRequest;
import ec.gob.sri.facturacion.application.dto.request.PagoRequest;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.domain.xml.XmlBuilderSupport;
import org.springframework.stereotype.Component;

@Component
public class NotaDebitoXmlGenerator extends AbstractComprobanteXmlGenerator<NotaDebitoRequest> {

    private final SriCatalogService sriCatalogService;

    public NotaDebitoXmlGenerator(SriCatalogService sriCatalogService) {
        this.sriCatalogService = sriCatalogService;
    }

    @Override
    public TipoComprobante tipo() {
        return TipoComprobante.NOTA_DEBITO;
    }

    @Override
    public Class<NotaDebitoRequest> payloadType() {
        return NotaDebitoRequest.class;
    }

    @Override
    public void validar(NotaDebitoRequest payload) {
        validarBase(payload);
        if (payload.documentoModificado() == null) {
            throw new BusinessException("Debe incluir documento modificado en nota de debito.");
        }
        if (payload.motivos() == null || payload.motivos().isEmpty()) {
            throw new BusinessException("La nota de debito debe incluir motivos.");
        }
    }

    @Override
    public String generarXml(NotaDebitoRequest payload, String claveAcceso, AmbienteSri ambiente) {
        StringBuilder impuestos = new StringBuilder("<impuestos>");
        for (ImpuestoRequest impuesto : payload.impuestos()) {
            String codigoImp = sriCatalogService.requireCodigoImpuestoParaXml(impuesto.codigo());
            if ("2".equals(codigoImp)) {
                sriCatalogService.requireIvaCodigoPorcentajeSiInformado(impuesto.codigoPorcentaje());
            }
            impuestos.append("<impuesto>")
                    .append(XmlBuilderSupport.tag("codigo", codigoImp))
                    .append(XmlBuilderSupport.tag("codigoPorcentaje", impuesto.codigoPorcentaje()))
                    .append(XmlBuilderSupport.tag("tarifa", XmlBuilderSupport.money(impuesto.tarifa())))
                    .append(XmlBuilderSupport.tag("baseImponible", XmlBuilderSupport.money(impuesto.baseImponible())))
                    .append(XmlBuilderSupport.tag("valor", XmlBuilderSupport.money(impuesto.valor())))
                    .append("</impuesto>");
        }
        impuestos.append("</impuestos>");

        StringBuilder motivos = new StringBuilder("<motivos>");
        for (NotaDebitoMotivoRequest motivo : payload.motivos()) {
            motivos.append("<motivo>")
                    .append(XmlBuilderSupport.tag("razon", motivo.razon()))
                    .append(XmlBuilderSupport.tag("valor", XmlBuilderSupport.money(motivo.valor())))
                    .append("</motivo>");
        }
        motivos.append("</motivos>");

        StringBuilder pagos = new StringBuilder();
        if (payload.pagos() != null && !payload.pagos().isEmpty()) {
            pagos.append("<pagos>");
            for (PagoRequest pago : payload.pagos()) {
                pagos.append("<pago>")
                        .append(XmlBuilderSupport.tag("formaPago", sriCatalogService.requireFormaPagoParaXml(pago.formaPago())))
                        .append(XmlBuilderSupport.tag("total", XmlBuilderSupport.money(pago.total())))
                        .append(pago.plazo() != null ? XmlBuilderSupport.tag("plazo", String.valueOf(pago.plazo())) : "")
                        .append(XmlBuilderSupport.optionalTag("unidadTiempo", pago.unidadTiempo()))
                        .append("</pago>");
            }
            pagos.append("</pagos>");
        }

        return """
                <notaDebito id="comprobante" version="1.0.0">
                  %s
                  <infoNotaDebito>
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
                  </infoNotaDebito>
                  %s
                  %s
                  %s
                  %s
                </notaDebito>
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
                XmlBuilderSupport.tag("totalSinImpuestos", XmlBuilderSupport.money(payload.totalSinImpuestos())),
                XmlBuilderSupport.tag("valorTotal", XmlBuilderSupport.money(payload.valorTotal())),
                impuestos,
                motivos,
                pagos.toString(),
                infoAdicional(payload.adicionales())
        );
    }
}
