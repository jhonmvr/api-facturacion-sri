package ec.gob.sri.facturacion.application.service.generator;

import ec.gob.sri.facturacion.application.dto.request.GuiaDestinatarioDetalleRequest;
import ec.gob.sri.facturacion.application.dto.request.GuiaDestinatarioRequest;
import ec.gob.sri.facturacion.application.dto.request.GuiaRemisionRequest;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.domain.xml.XmlBuilderSupport;
import org.springframework.stereotype.Component;

@Component
public class GuiaRemisionXmlGenerator extends AbstractComprobanteXmlGenerator<GuiaRemisionRequest> {
    @Override
    public TipoComprobante tipo() {
        return TipoComprobante.GUIA_REMISION;
    }

    @Override
    public Class<GuiaRemisionRequest> payloadType() {
        return GuiaRemisionRequest.class;
    }

    @Override
    public void validar(GuiaRemisionRequest payload) {
        validarBase(payload);
        if (payload.destinatarios() == null || payload.destinatarios().isEmpty()) {
            throw new BusinessException("La guia de remision requiere al menos un destinatario.");
        }
    }

    @Override
    public String generarXml(GuiaRemisionRequest payload, String claveAcceso, AmbienteSri ambiente) {
        StringBuilder destinatarios = new StringBuilder("<destinatarios>");
        for (GuiaDestinatarioRequest destinatario : payload.destinatarios()) {
            destinatarios.append("<destinatario>")
                    .append(XmlBuilderSupport.tag("identificacionDestinatario", destinatario.identificacionDestinatario()))
                    .append(XmlBuilderSupport.tag("razonSocialDestinatario", destinatario.razonSocialDestinatario()))
                    .append(XmlBuilderSupport.tag("dirDestinatario", destinatario.dirDestinatario()))
                    .append(XmlBuilderSupport.tag("motivoTraslado", destinatario.motivoTraslado()))
                    .append(XmlBuilderSupport.tag("docAduaneroUnico", destinatario.docAduaneroUnico()))
                    .append(XmlBuilderSupport.tag("codEstabDestino", destinatario.codEstabDestino()))
                    .append(XmlBuilderSupport.tag("ruta", destinatario.ruta()))
                    .append(XmlBuilderSupport.tag("codDocSustento", destinatario.codDocSustento()))
                    .append(XmlBuilderSupport.tag("numDocSustento", destinatario.numDocSustento()))
                    .append(XmlBuilderSupport.tag("numAutDocSustento", destinatario.numAutDocSustento()))
                    .append(XmlBuilderSupport.tag("fechaEmisionDocSustento", normalizeSriDate(destinatario.fechaEmisionDocSustento(), "fechaEmisionDocSustento")))
                    .append("<detalles>");
            for (GuiaDestinatarioDetalleRequest detalle : destinatario.detalles()) {
                destinatarios.append("<detalle>")
                        .append(XmlBuilderSupport.tag("codigoInterno", detalle.codigoInterno()))
                        .append(XmlBuilderSupport.tag("descripcion", detalle.descripcion()))
                        .append(XmlBuilderSupport.tag("cantidad", XmlBuilderSupport.money(detalle.cantidad())))
                        .append("</detalle>");
            }
            destinatarios.append("</detalles></destinatario>");
        }
        destinatarios.append("</destinatarios>");

        return """
                <guiaRemision id="comprobante" version="1.1.0">
                  %s
                  <infoGuiaRemision>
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
                  </infoGuiaRemision>
                  %s
                  %s
                </guiaRemision>
                """.formatted(
                infoTributaria(payload, claveAcceso, ambiente, tipo().codigo()),
                XmlBuilderSupport.tag("fechaIniTransporte", payload.fechaInicioTransporte()),
                XmlBuilderSupport.tag("fechaFinTransporte", payload.fechaFinTransporte()),
                XmlBuilderSupport.tag("rucTransportista", payload.rucTransportista()),
                XmlBuilderSupport.tag("razonSocialTransportista", payload.razonSocialTransportista()),
                XmlBuilderSupport.tag("tipoIdentificacionTransportista", payload.tipoIdentificacionTransportista()),
                XmlBuilderSupport.tag("dirPartida", payload.direccionPartida()),
                XmlBuilderSupport.tag("codDocSustento", "01"),
                XmlBuilderSupport.tag("numDocSustento", payload.secuencial()),
                XmlBuilderSupport.tag("numAutDocSustento", claveAcceso),
                XmlBuilderSupport.tag("fechaEmisionDocSustento", formatSriDate(payload.fechaEmision(), "fechaEmision")),
                XmlBuilderSupport.tag("placa", payload.placa()),
                destinatarios,
                infoAdicional(payload.adicionales())
        );
    }
}
