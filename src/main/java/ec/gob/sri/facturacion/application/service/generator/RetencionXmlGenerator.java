package ec.gob.sri.facturacion.application.service.generator;

import ec.gob.sri.facturacion.application.dto.request.RetencionDetalleRequest;
import ec.gob.sri.facturacion.application.dto.request.RetencionRequest;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.domain.xml.XmlBuilderSupport;
import org.springframework.stereotype.Component;

@Component
public class RetencionXmlGenerator extends AbstractComprobanteXmlGenerator<RetencionRequest> {

    private final SriCatalogService sriCatalogService;

    public RetencionXmlGenerator(SriCatalogService sriCatalogService) {
        this.sriCatalogService = sriCatalogService;
    }

    @Override
    public TipoComprobante tipo() {
        return TipoComprobante.RETENCION;
    }

    @Override
    public Class<RetencionRequest> payloadType() {
        return RetencionRequest.class;
    }

    @Override
    public void validar(RetencionRequest payload) {
        validarBase(payload);
        if (payload.retenciones() == null || payload.retenciones().isEmpty()) {
            throw new BusinessException("El comprobante de retencion requiere detalles de retencion.");
        }
        if (payload.periodoFiscal() == null || payload.periodoFiscal().isBlank()) {
            throw new BusinessException("El periodo fiscal es obligatorio para retencion.");
        }
    }

    @Override
    public String generarXml(RetencionRequest payload, String claveAcceso, AmbienteSri ambiente) {
        StringBuilder impuestos = new StringBuilder("<impuestos>");
        for (RetencionDetalleRequest detalle : payload.retenciones()) {
            impuestos.append("<impuesto>")
                    .append(XmlBuilderSupport.tag("codigo", detalle.codigo()))
                    .append(XmlBuilderSupport.tag("codigoRetencion", detalle.codigoRetencion()))
                    .append(XmlBuilderSupport.tag("baseImponible", XmlBuilderSupport.money(detalle.baseImponible())))
                    .append(XmlBuilderSupport.tag("porcentajeRetener", XmlBuilderSupport.money(detalle.porcentajeRetener())))
                    .append(XmlBuilderSupport.tag("valorRetenido", XmlBuilderSupport.money(detalle.valorRetenido())))
                    .append(XmlBuilderSupport.tag("codDocSustento", detalle.codDocSustento()))
                    .append(XmlBuilderSupport.tag("numDocSustento", detalle.numDocSustento()))
                    .append(XmlBuilderSupport.tag("fechaEmisionDocSustento", normalizeSriDate(detalle.fechaEmisionDocSustento(), "fechaEmisionDocSustento")))
                    .append("</impuesto>");
        }
        impuestos.append("</impuestos>");

        return """
                <comprobanteRetencion id="comprobante" version="2.0.0">
                  %s
                  <infoCompRetencion>
                    %s
                    %s
                    %s
                    %s
                    %s
                    %s
                  </infoCompRetencion>
                  %s
                  %s
                </comprobanteRetencion>
                """.formatted(
                infoTributaria(payload, claveAcceso, ambiente, tipo().codigo()),
                XmlBuilderSupport.tag("fechaEmision", formatSriDate(payload.fechaEmision(), "fechaEmision")),
                XmlBuilderSupport.optionalTag("dirEstablecimiento", payload.direccionEstablecimiento()),
                XmlBuilderSupport.tag("tipoIdentificacionSujetoRetenido",
                        sriCatalogService.requireTipoIdentificacionCodigo(payload.tipoIdentificacionReceptor())),
                XmlBuilderSupport.tag("razonSocialSujetoRetenido", payload.razonSocialReceptor()),
                XmlBuilderSupport.tag("identificacionSujetoRetenido", payload.identificacionReceptor()),
                XmlBuilderSupport.tag("periodoFiscal", payload.periodoFiscal()),
                impuestos,
                infoAdicional(payload.adicionales())
        );
    }
}
