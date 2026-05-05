package ec.gob.sri.facturacion.infrastructure.sri;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import ec.gob.sri.facturacion.infrastructure.config.SriProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

@Component
public class SoapSriRecepcionClient implements SriRecepcionClient {
    private static final Logger log = LoggerFactory.getLogger(SoapSriRecepcionClient.class);
    private static final int LOG_SNIPPET_MAX = 5000;

    private final RestClient restClient;
    private final SriProperties properties;

    public SoapSriRecepcionClient(RestClient restClient, SriProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public RecepcionResultado enviar(String xmlFirmado, String claveAcceso) {
        String payload = Base64.getEncoder().encodeToString(xmlFirmado.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String body = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ec="http://ec.gob.sri.ws.recepcion">
                    <soapenv:Header/>
                    <soapenv:Body>
                        <ec:validarComprobante>
                            <xml>%s</xml>
                        </ec:validarComprobante>
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(payload);
        if (log.isDebugEnabled()) {
            log.debug("SOAP recepcion request claveAcceso={} endpoint={} xmlFirmadoLength={} requestSnippet={}",
                    claveAcceso,
                    properties.ws().recepcionUrl(),
                    xmlFirmado.length(),
                    truncate(body));
        }
        String response = restClient.post()
                .uri(properties.ws().recepcionUrl())
                .header("Content-Type", "text/xml;charset=UTF-8")
                .body(body)
                .retrieve()
                .body(String.class);
        if (log.isDebugEnabled()) {
            log.debug("SOAP recepcion response claveAcceso={} responseSnippet={}", claveAcceso, truncate(response));
        }

        if (response == null) {
            return new RecepcionResultado("DEVUELTA", "NO_RESPONSE", "Respuesta vacia desde SRI", body, null);
        }
        try {
            ParsedRecepcion parsed = parseRecepcionResponse(response);
            log.info("SOAP recepcion parsed claveAcceso={} estado={} codigo={} mensaje={}",
                    claveAcceso, parsed.estado(), parsed.codigo(), parsed.mensaje());
            return new RecepcionResultado(parsed.estado(), parsed.codigo(), parsed.mensaje(), body, response);
        } catch (Exception ex) {
            log.warn("No fue posible parsear respuesta SOAP recepcion claveAcceso={}, error={}", claveAcceso, ex.getMessage());
            if (response.contains("RECIBIDA")) {
                return new RecepcionResultado("RECIBIDA", "0", "Comprobante recibido por SRI", body, response);
            }
            return new RecepcionResultado("DEVUELTA", "WS_PARSE_ERROR", "No fue posible parsear respuesta SRI: " + ex.getMessage(), body, response);
        }
    }

    private ParsedRecepcion parseRecepcionResponse(String response) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(response)));
        XPath xPath = XPathFactory.newInstance().newXPath();

        String estado = firstNonBlank(
                trimToNull((String) xPath.evaluate(
                        "//*[local-name()='RespuestaRecepcionComprobante']/*[local-name()='estado']/text()",
                        document,
                        XPathConstants.STRING
                )),
                trimToNull((String) xPath.evaluate(
                        "//*[local-name()='RespuestaSolicitud']/*[local-name()='estado']/text()",
                        document,
                        XPathConstants.STRING
                ))
        );
        if (estado == null) {
            estado = response.contains("RECIBIDA") ? "RECIBIDA" : "DEVUELTA";
        }

        NodeList mensajesNodes = (NodeList) xPath.evaluate(
                "//*[local-name()='RespuestaRecepcionComprobante']//*[local-name()='mensajes']/*[local-name()='mensaje']",
                document,
                XPathConstants.NODESET
        );
        if (mensajesNodes == null || mensajesNodes.getLength() == 0) {
            mensajesNodes = (NodeList) xPath.evaluate(
                    "//*[local-name()='RespuestaSolicitud']//*[local-name()='mensajes']/*[local-name()='mensaje']",
                    document,
                    XPathConstants.NODESET
            );
        }
        List<String> detalleMensajes = new ArrayList<>();
        String codigo = "0";
        for (int i = 0; i < mensajesNodes.getLength(); i++) {
            Node node = mensajesNodes.item(i);
            String identificador = trimToNull((String) xPath.evaluate("./*[local-name()='identificador']/text()", node, XPathConstants.STRING));
            String mensaje = trimToNull((String) xPath.evaluate("./*[local-name()='mensaje']/text()", node, XPathConstants.STRING));
            String adicional = trimToNull((String) xPath.evaluate("./*[local-name()='informacionAdicional']/text()", node, XPathConstants.STRING));
            String tipo = trimToNull((String) xPath.evaluate("./*[local-name()='tipo']/text()", node, XPathConstants.STRING));
            if (identificador != null && "0".equals(codigo)) {
                codigo = identificador;
            }
            StringBuilder item = new StringBuilder();
            if (identificador != null) item.append("id=").append(identificador).append(" ");
            if (tipo != null) item.append("tipo=").append(tipo).append(" ");
            if (mensaje != null) item.append("msg=").append(mensaje).append(" ");
            if (adicional != null) item.append("info=").append(adicional);
            if (!item.isEmpty()) {
                detalleMensajes.add(item.toString().trim());
            }
        }

        String mensajeFinal;
        if (!detalleMensajes.isEmpty()) {
            mensajeFinal = String.join(" | ", detalleMensajes);
        } else if ("RECIBIDA".equalsIgnoreCase(estado)) {
            mensajeFinal = "Comprobante recibido por SRI";
        } else {
            String soapFault = trimToNull((String) xPath.evaluate(
                    "//*[local-name()='Fault']/*[local-name()='faultstring']/text()",
                    document,
                    XPathConstants.STRING
            ));
            String soapFaultDetail = trimToNull((String) xPath.evaluate(
                    "//*[local-name()='Fault']/*[local-name()='detail']/text()",
                    document,
                    XPathConstants.STRING
            ));
            if (soapFault != null || soapFaultDetail != null) {
                mensajeFinal = "SOAP_FAULT " +
                        (soapFault != null ? ("faultstring=" + soapFault + " ") : "") +
                        (soapFaultDetail != null ? ("detail=" + soapFaultDetail) : "");
            } else {
                mensajeFinal = "SRI devolvio el comprobante sin detalle de mensajes";
            }
        }
        return new ParsedRecepcion(estado, codigo, mensajeFinal);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        if (value.length() <= LOG_SNIPPET_MAX) {
            return value;
        }
        return value.substring(0, LOG_SNIPPET_MAX) + "...[truncated]";
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private record ParsedRecepcion(String estado, String codigo, String mensaje) {
    }
}
