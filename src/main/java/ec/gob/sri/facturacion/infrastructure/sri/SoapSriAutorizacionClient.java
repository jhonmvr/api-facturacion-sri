package ec.gob.sri.facturacion.infrastructure.sri;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import ec.gob.sri.facturacion.application.exception.EnProcesoException;
import ec.gob.sri.facturacion.infrastructure.config.SriProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

@Component
public class SoapSriAutorizacionClient implements SriAutorizacionClient {
    private static final Logger log = LoggerFactory.getLogger(SoapSriAutorizacionClient.class);
    private static final int LOG_SNIPPET_MAX = 5000;

    private final RestClient restClient;
    private final SriProperties properties;

    public SoapSriAutorizacionClient(RestClient restClient, SriProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    @Retryable(retryFor = EnProcesoException.class, maxAttempts = 3, backoff = @Backoff(delay = 1500))
    public AutorizacionResultado autorizar(String claveAcceso) {
        String body = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ec="http://ec.gob.sri.ws.autorizacion">
                    <soapenv:Header/>
                    <soapenv:Body>
                        <ec:autorizacionComprobante>
                            <claveAccesoComprobante>%s</claveAccesoComprobante>
                        </ec:autorizacionComprobante>
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(claveAcceso);
        if (log.isDebugEnabled()) {
            log.debug("SOAP autorizacion request claveAcceso={} endpoint={} requestSnippet={}",
                    claveAcceso,
                    properties.ws().autorizacionUrl(),
                    truncate(body));
        }
        String response = restClient.post()
                .uri(properties.ws().autorizacionUrl())
                .header("Content-Type", "text/xml;charset=UTF-8")
                .body(body)
                .retrieve()
                .body(String.class);
        if (log.isDebugEnabled()) {
            log.debug("SOAP autorizacion response claveAcceso={} responseSnippet={}", claveAcceso, truncate(response));
        }

        if (response == null) {
            return new AutorizacionResultado("NO AUTORIZADO", "NO_RESPONSE", null, "Respuesta vacia de autorizacion", null, body, null);
        }
        try {
            ParsedAutorizacion parsed = parseAutorizacionResponse(response);
            log.info("SOAP autorizacion parsed claveAcceso={} estado={} numeroAutorizacion={} mensaje={}",
                    claveAcceso, parsed.estado(), parsed.numeroAutorizacion(), parsed.mensaje());
            if ("EN PROCESO".equalsIgnoreCase(parsed.estado())) {
                throw new EnProcesoException(parsed.mensaje());
            }
            if ("AUTORIZADO".equalsIgnoreCase(parsed.estado())) {
                return new AutorizacionResultado(
                        parsed.estado(),
                        parsed.codigo(),
                        parsed.numeroAutorizacion(),
                        parsed.mensaje(),
                        parsed.xmlAutorizado(),
                        body,
                        response
                );
            }
            return new AutorizacionResultado(
                    parsed.estado(),
                    parsed.codigo(),
                    parsed.numeroAutorizacion(),
                    parsed.mensaje(),
                    response,
                    body,
                    response
            );
        } catch (EnProcesoException ex) {
            log.info("SOAP autorizacion en proceso claveAcceso={} mensaje={}", claveAcceso, ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.warn("No fue posible parsear respuesta SOAP autorizacion claveAcceso={}, error={}", claveAcceso, ex.getMessage());
            if (response.contains("EN PROCESO")) {
                throw new EnProcesoException("Comprobante en proceso en SRI.");
            }
            if (response.contains("AUTORIZADO")) {
                return new AutorizacionResultado("AUTORIZADO", "0", claveAcceso, "Autorizado por SRI", response, body, response);
            }
            return new AutorizacionResultado(
                    "NO AUTORIZADO",
                    "WS_PARSE_ERROR",
                    null,
                    "No fue posible parsear respuesta de autorizacion: " + ex.getMessage(),
                    response,
                    body,
                    response
            );
        }
    }

    private ParsedAutorizacion parseAutorizacionResponse(String response) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(response)));
        XPath xPath = XPathFactory.newInstance().newXPath();

        String estado = trimToNull((String) xPath.evaluate(
                "(//*[local-name()='autorizacion']/*[local-name()='estado']/text())[1]",
                document,
                XPathConstants.STRING
        ));
        if (estado == null) {
            if (response.contains("AUTORIZADO")) {
                estado = "AUTORIZADO";
            } else if (response.contains("EN PROCESO")) {
                estado = "EN PROCESO";
            } else {
                estado = "NO AUTORIZADO";
            }
        }

        String numeroAutorizacion = trimToNull((String) xPath.evaluate(
                "(//*[local-name()='autorizacion']/*[local-name()='numeroAutorizacion']/text())[1]",
                document,
                XPathConstants.STRING
        ));
        String xmlAutorizado = trimToNull((String) xPath.evaluate(
                "(//*[local-name()='autorizacion']/*[local-name()='comprobante']/text())[1]",
                document,
                XPathConstants.STRING
        ));

        NodeList mensajesNodes = (NodeList) xPath.evaluate(
                "//*[local-name()='autorizacion']//*[local-name()='mensajes']/*[local-name()='mensaje']",
                document,
                XPathConstants.NODESET
        );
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
        String mensajeFinal = !detalleMensajes.isEmpty()
                ? String.join(" | ", detalleMensajes)
                : soapFaultMessage(document, xPath, estado);

        return new ParsedAutorizacion(estado, codigo, numeroAutorizacion, mensajeFinal, xmlAutorizado);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String soapFaultMessage(Document document, XPath xPath, String estado) throws Exception {
        String fault = trimToNull((String) xPath.evaluate(
                "//*[local-name()='Fault']/*[local-name()='faultstring']/text()",
                document,
                XPathConstants.STRING
        ));
        String detail = trimToNull((String) xPath.evaluate(
                "//*[local-name()='Fault']/*[local-name()='detail']/text()",
                document,
                XPathConstants.STRING
        ));
        if (fault != null || detail != null) {
            return "SOAP_FAULT " +
                    (fault != null ? ("faultstring=" + fault + " ") : "") +
                    (detail != null ? ("detail=" + detail) : "");
        }
        return "Estado autorizacion SRI: " + estado;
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

    private record ParsedAutorizacion(
            String estado,
            String codigo,
            String numeroAutorizacion,
            String mensaje,
            String xmlAutorizado
    ) {
    }
}
