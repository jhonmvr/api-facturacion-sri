package ec.gob.sri.facturacion.application.service.generator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import ec.gob.sri.facturacion.application.dto.request.AdicionalRequest;
import ec.gob.sri.facturacion.application.dto.request.ComprobantePayload;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.xml.XmlBuilderSupport;

public abstract class AbstractComprobanteXmlGenerator<T extends ComprobantePayload> implements ComprobanteXmlGenerator<T> {
    private static final DateTimeFormatter SRI_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    protected String infoTributaria(T payload, String claveAcceso, AmbienteSri ambiente, String codDoc) {
        return """
                <infoTributaria>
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
                </infoTributaria>
                """.formatted(
                XmlBuilderSupport.tag("ambiente", ambiente.codigo()),
                XmlBuilderSupport.tag("tipoEmision", "1"),
                XmlBuilderSupport.tag("razonSocial", payload.razonSocialEmisor()),
                XmlBuilderSupport.optionalTag("nombreComercial", payload.nombreComercial()),
                XmlBuilderSupport.tag("ruc", payload.ruc()),
                XmlBuilderSupport.tag("claveAcceso", claveAcceso),
                XmlBuilderSupport.tag("codDoc", codDoc),
                XmlBuilderSupport.tag("estab", payload.serie().substring(0, 3)),
                XmlBuilderSupport.tag("ptoEmi", payload.serie().substring(3)),
                XmlBuilderSupport.tag("secuencial", payload.secuencial()),
                XmlBuilderSupport.tag("dirMatriz", payload.direccionMatriz())
        );
    }

    protected String infoAdicional(List<AdicionalRequest> adicionales) {
        if (adicionales == null || adicionales.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder("<infoAdicional>");
        for (AdicionalRequest adicional : adicionales) {
            builder.append("<campoAdicional nombre=\"")
                    .append(XmlBuilderSupport.escape(adicional.nombre()))
                    .append("\">")
                    .append(XmlBuilderSupport.escape(adicional.valor()))
                    .append("</campoAdicional>");
        }
        builder.append("</infoAdicional>");
        return builder.toString();
    }

    protected void validarBase(T payload) {
        if (payload.serie() == null || payload.serie().length() != 6) {
            throw new BusinessException("La serie debe tener formato de 6 digitos.");
        }
        if (payload.ruc() == null || !payload.ruc().matches("\\d{13}")) {
            throw new BusinessException("El RUC del emisor debe tener exactamente 13 digitos.");
        }
    }

    protected String formatSriDate(LocalDate date, String fieldName) {
        if (date == null) {
            throw new BusinessException("El campo " + fieldName + " es obligatorio.");
        }
        return date.format(SRI_DATE_FORMAT);
    }

    protected String normalizeSriDate(String rawDate, String fieldName) {
        if (rawDate == null || rawDate.isBlank()) {
            throw new BusinessException("El campo " + fieldName + " es obligatorio.");
        }
        String value = rawDate.trim();
        try {
            if (value.contains("-")) {
                return LocalDate.parse(value).format(SRI_DATE_FORMAT);
            }
            return LocalDate.parse(value, SRI_DATE_FORMAT).format(SRI_DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new BusinessException("Formato invalido para " + fieldName + ". Use dd/MM/yyyy o yyyy-MM-dd.");
        }
    }
}
