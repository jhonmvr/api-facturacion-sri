package ec.gob.sri.facturacion.application.validation.comprobante;

import java.io.StringReader;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.config.ComprobanteValidationProperties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.InputSource;

@Component
public class ComprobanteXmlValidationService {
    private static final Pattern DD_MM_YYYY = Pattern.compile("\\d{2}/\\d{2}/\\d{4}");
    private static final Pattern MM_YYYY = Pattern.compile("\\d{2}/\\d{4}");
    private static final Pattern DECIMAL_2_6 = Pattern.compile("\\d+(\\.\\d{1,6})?");

    private static final Map<TipoComprobante, XmlProfile> XML_PROFILES = new EnumMap<>(TipoComprobante.class);

    static {
        XML_PROFILES.put(TipoComprobante.FACTURA, new XmlProfile("factura", "2.1.0", "factura_V2.1.0.xsd"));
        XML_PROFILES.put(TipoComprobante.LIQUIDACION_COMPRA, new XmlProfile("liquidacionCompra", "1.1.0", "LiquidacionCompra_V1.1.0.xsd"));
        XML_PROFILES.put(TipoComprobante.NOTA_CREDITO, new XmlProfile("notaCredito", "1.1.0", "NotaCredito_V1.1.0.xsd"));
        XML_PROFILES.put(TipoComprobante.NOTA_DEBITO, new XmlProfile("notaDebito", "1.0.0", "NotaDebito_V1.0.0.xsd"));
        XML_PROFILES.put(TipoComprobante.GUIA_REMISION, new XmlProfile("guiaRemision", "1.1.0", "GuiaRemision_V1.1.0.xsd"));
        XML_PROFILES.put(TipoComprobante.RETENCION, new XmlProfile("comprobanteRetencion", "2.0.0", "ComprobanteRetencion_V2.0.0.xsd"));
    }

    private final ComprobanteValidationProperties validationProperties;
    private final ResourceLoader resourceLoader;

    public ComprobanteXmlValidationService(ComprobanteValidationProperties validationProperties,
                                           ResourceLoader resourceLoader) {
        this.validationProperties = validationProperties;
        this.resourceLoader = resourceLoader;
    }

    public void validar(String xml,
                        TipoComprobante tipo,
                        String claveAcceso,
                        AmbienteSri ambiente,
                        String rucEmisor) {
        if (xml == null || xml.isBlank()) {
            throw new BusinessException("El XML generado no puede estar vacio.");
        }
        XmlProfile profile = XML_PROFILES.get(tipo);
        if (profile == null) {
            throw new BusinessException("No existe perfil XML para validar tipo " + tipo);
        }

        try {
            Document document = parse(xml);
            XPath xPath = XPathFactory.newInstance().newXPath();

            validateXsdIfConfigured(xml, profile);

            String rootName = trimToNull((String) xPath.evaluate("local-name(/*)", document, XPathConstants.STRING));
            assertEquals("raiz XML", profile.rootName(), rootName);

            String id = trimToNull((String) xPath.evaluate("/*/@id", document, XPathConstants.STRING));
            assertEquals("atributo id", "comprobante", id);

            String version = trimToNull((String) xPath.evaluate("/*/@version", document, XPathConstants.STRING));
            assertEquals("version XML", profile.version(), version);

            assertEquals("infoTributaria/codDoc", tipo.codigo(), value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='codDoc']/text()"));
            assertEquals("infoTributaria/claveAcceso", claveAcceso, value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='claveAcceso']/text()"));
            assertEquals("infoTributaria/ruc", rucEmisor, value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='ruc']/text()"));
            assertEquals("infoTributaria/ambiente", ambiente.codigo(), value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='ambiente']/text()"));
            assertEquals("infoTributaria/tipoEmision", "1", value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='tipoEmision']/text()"));

            assertPattern("infoTributaria/claveAcceso", value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='claveAcceso']/text()"), "\\d{49}");
            assertPattern("infoTributaria/estab", value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='estab']/text()"), "\\d{3}");
            assertPattern("infoTributaria/ptoEmi", value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='ptoEmi']/text()"), "\\d{3}");
            assertPattern("infoTributaria/secuencial", value(xPath, document, "/*[local-name()='" + rootName + "']/*[local-name()='infoTributaria']/*[local-name()='secuencial']/text()"), "\\d{9}");

            validateDateFields(document, xPath);
            validateIdentificationFields(document, xPath);
            validateDecimalFields(document, xPath);
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("El XML generado no es valido: " + ex.getMessage());
        }
    }

    private Document parse(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    private void validateXsdIfConfigured(String xml, XmlProfile profile) throws Exception {
        String xsdLocation = validationProperties.getXsdBasePath() + "/" + profile.xsdFile();
        Resource xsdResource = resourceLoader.getResource(xsdLocation);
        boolean hasXsd = xsdResource.exists();
        if (!hasXsd && validationProperties.isStrictXsd()) {
            throw new BusinessException("Validacion XSD estricta habilitada y no se encontro: " + xsdLocation);
        }
        if (!hasXsd) {
            return;
        }

        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file,jar");
        Validator validator = schemaFactory.newSchema(xsdResource.getURL()).newValidator();
        Source source = new StreamSource(new StringReader(xml));
        try {
            validator.validate(source);
        } catch (SAXException ex) {
            throw new BusinessException("XML no cumple XSD " + profile.xsdFile() + ": " + ex.getMessage());
        }
    }

    private String value(XPath xPath, Document document, String expression) throws Exception {
        String value = (String) xPath.evaluate(expression, document, XPathConstants.STRING);
        return trimToNull(value);
    }

    private void assertEquals(String field, String expected, String actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new BusinessException("XML invalido en " + field + ". Esperado: " + expected + ", actual: " + actual);
        }
    }

    private void assertPattern(String field, String actual, String regex) {
        if (actual == null || !actual.matches(regex)) {
            throw new BusinessException("XML invalido en " + field + ". Valor: " + actual + ", formato esperado: " + regex);
        }
    }

    private void validateDateFields(Document document, XPath xPath) throws Exception {
        List<String> ddmmyyyyFields = List.of(
                "//*[local-name()='fechaEmision']/text()",
                "//*[local-name()='fechaEmisionDocSustento']/text()",
                "//*[local-name()='fechaIniTransporte']/text()",
                "//*[local-name()='fechaFinTransporte']/text()"
        );
        for (String expression : ddmmyyyyFields) {
            for (String value : evaluateTextValues(xPath, document, expression)) {
                if (!DD_MM_YYYY.matcher(value).matches()) {
                    throw new BusinessException("Formato de fecha invalido (" + value + "). Debe ser dd/MM/yyyy.");
                }
            }
        }
        for (String periodoFiscal : evaluateTextValues(xPath, document, "//*[local-name()='periodoFiscal']/text()")) {
            if (!MM_YYYY.matcher(periodoFiscal).matches()) {
                throw new BusinessException("Formato de periodoFiscal invalido (" + periodoFiscal + "). Debe ser MM/yyyy.");
            }
        }
    }

    private void validateIdentificationFields(Document document, XPath xPath) throws Exception {
        String tipoId = firstNonBlank(
                trimToNull((String) xPath.evaluate("//*[local-name()='tipoIdentificacionComprador']/text()", document, XPathConstants.STRING)),
                trimToNull((String) xPath.evaluate("//*[local-name()='tipoIdentificacionProveedor']/text()", document, XPathConstants.STRING)),
                trimToNull((String) xPath.evaluate("//*[local-name()='tipoIdentificacionSujetoRetenido']/text()", document, XPathConstants.STRING))
        );
        String identificacion = firstNonBlank(
                trimToNull((String) xPath.evaluate("//*[local-name()='identificacionComprador']/text()", document, XPathConstants.STRING)),
                trimToNull((String) xPath.evaluate("//*[local-name()='identificacionProveedor']/text()", document, XPathConstants.STRING)),
                trimToNull((String) xPath.evaluate("//*[local-name()='identificacionSujetoRetenido']/text()", document, XPathConstants.STRING))
        );
        if (tipoId == null || identificacion == null) {
            return;
        }
        switch (tipoId) {
            case "04":
                assertPattern("identificacion (RUC)", identificacion, "\\d{13}");
                break;
            case "05":
                assertPattern("identificacion (cedula)", identificacion, "\\d{10}");
                break;
            case "07":
                if (!"9999999999999".equals(identificacion)) {
                    throw new BusinessException("Para consumidor final (07) la identificacion debe ser 9999999999999.");
                }
                break;
            case "06":
            case "08":
                if (identificacion.isBlank()) {
                    throw new BusinessException("Identificacion no puede estar vacia para tipo " + tipoId + ".");
                }
                break;
            default:
                throw new BusinessException("tipoIdentificacion no soportado: " + tipoId);
        }
    }

    private void validateDecimalFields(Document document, XPath xPath) throws Exception {
        List<String> decimalFields = List.of(
                "//*[local-name()='cantidad']/text()",
                "//*[local-name()='precioUnitario']/text()",
                "//*[local-name()='descuento']/text()",
                "//*[local-name()='precioTotalSinImpuesto']/text()",
                "//*[local-name()='baseImponible']/text()",
                "//*[local-name()='valor']/text()",
                "//*[local-name()='tarifa']/text()",
                "//*[local-name()='totalSinImpuestos']/text()",
                "//*[local-name()='totalDescuento']/text()",
                "//*[local-name()='importeTotal']/text()",
                "//*[local-name()='valorTotal']/text()",
                "//*[local-name()='valorRetenido']/text()",
                "//*[local-name()='porcentajeRetener']/text()",
                "//*[local-name()='total']/text()"
        );
        for (String expression : decimalFields) {
            for (String value : evaluateTextValues(xPath, document, expression)) {
                if (!DECIMAL_2_6.matcher(value).matches()) {
                    throw new BusinessException("Valor decimal invalido (" + value + "). Debe usar punto y maximo 6 decimales.");
                }
            }
        }
    }

    private List<String> evaluateTextValues(XPath xPath, Document document, String expression) throws Exception {
        NodeList nodes = (NodeList) xPath.evaluate(expression, document, XPathConstants.NODESET);
        java.util.ArrayList<String> values = new java.util.ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            String text = trimToNull(nodes.item(i).getTextContent());
            if (text != null) {
                values.add(text);
            }
        }
        return values;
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

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record XmlProfile(String rootName, String version, String xsdFile) {
    }
}
