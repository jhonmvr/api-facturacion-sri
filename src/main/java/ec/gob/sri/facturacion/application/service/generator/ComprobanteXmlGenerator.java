package ec.gob.sri.facturacion.application.service.generator;

import ec.gob.sri.facturacion.application.dto.request.ComprobantePayload;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.TipoComprobante;

public interface ComprobanteXmlGenerator<T extends ComprobantePayload> {
    TipoComprobante tipo();

    Class<T> payloadType();

    void validar(T payload);

    String generarXml(T payload, String claveAcceso, AmbienteSri ambiente);
}
