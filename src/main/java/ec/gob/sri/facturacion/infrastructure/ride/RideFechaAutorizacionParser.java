package ec.gob.sri.facturacion.infrastructure.ride;

import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

/**
 * Extrae la fecha de autorización del XML SOAP guardado en {@code sri_autorizacion.respuesta_soap}
 * y la devuelve en formato legible para el RIDE (ficha técnica / Anexo 2: día/mes/año y hora local del valor recibido).
 */
public final class RideFechaAutorizacionParser {

    /** Formato de presentación en el PDF RIDE (no confundir con el ISO 8601 del mensaje SOAP). */
    private static final DateTimeFormatter RIDE_FECHA_HORA_AUT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private RideFechaAutorizacionParser() {
    }

    public static Optional<String> extraerDesdeRespuestaSoap(String respuestaSoap) {
        if (respuestaSoap == null || respuestaSoap.isBlank()) {
            return Optional.empty();
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(respuestaSoap)));
            var xPath = XPathFactory.newInstance().newXPath();
            String raw = (String) xPath.evaluate(
                    "(//*[local-name()='autorizacion']/*[local-name()='fechaAutorizacion']/text())[1]",
                    document,
                    XPathConstants.STRING
            );
            if (raw == null) {
                return Optional.empty();
            }
            String trimmed = raw.trim();
            return trimmed.isEmpty() ? Optional.empty() : Optional.of(formatearParaRide(trimmed));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    /**
     * Convierte {@code fechaAutorizacion} del SOAP (típicamente ISO-8601 con offset, p. ej. {@code 2026-04-19T10:15:30-05:00})
     * al texto mostrado en el parámetro Jasper {@code FECHA_AUT}. Si no es parseable, se devuelve el valor original.
     */
    static String formatearParaRide(String raw) {
        try {
            return OffsetDateTime.parse(raw).format(RIDE_FECHA_HORA_AUT);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(raw).format(RIDE_FECHA_HORA_AUT);
            } catch (DateTimeParseException ignored2) {
                return raw;
            }
        }
    }
}
