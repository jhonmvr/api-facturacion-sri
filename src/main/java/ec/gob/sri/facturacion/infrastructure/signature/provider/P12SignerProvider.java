package ec.gob.sri.facturacion.infrastructure.signature.provider;

import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLObject;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dom.DOMStructure;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.infrastructure.signature.FirmaService;
import ec.gob.sri.facturacion.infrastructure.signature.SignatureProfile;
import ec.gob.sri.facturacion.infrastructure.signature.SignatureProviderType;
import ec.gob.sri.facturacion.infrastructure.signature.crypto.CredentialCryptoService;
import ec.gob.sri.facturacion.infrastructure.signature.policy.CertificatePolicyValidator;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

@Component
public class P12SignerProvider implements SignerProvider {
    private static final String XADES_NS = "http://uri.etsi.org/01903/v1.3.2#";
    private static final String XADES_SIGNED_PROPS_TYPE = "http://uri.etsi.org/01903#SignedProperties";
    private static final String XMLNS_NS = "http://www.w3.org/2000/xmlns/";
    private static final String DIGEST_ALGO = DigestMethod.SHA1;
    private static final String SIGNATURE_ALGO = SignatureMethod.RSA_SHA1;

    private final CredentialCryptoService cryptoService;
    private final CertificatePolicyValidator policyValidator;

    public P12SignerProvider(CredentialCryptoService cryptoService, CertificatePolicyValidator policyValidator) {
        this.cryptoService = cryptoService;
        this.policyValidator = policyValidator;
    }

    @Override
    public SignatureProviderType type() {
        return SignatureProviderType.P12;
    }

    @Override
    public String providerCode() {
        return "P12_GENERIC";
    }

    @Override
    public FirmaService.FirmaResultado sign(FirmaService.FirmaRequest request, SigningCredentialMaterial material) {
        try {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(new ByteArrayInputStream(material.keystoreBytes()), material.password());
            String alias = material.credential().getCertificateAlias();
            if (alias == null || alias.isBlank()) {
                alias = keyStore.aliases().nextElement();
            }
            PrivateKey privateKey = (PrivateKey) keyStore.getKey(alias, material.password());
            X509Certificate certificate = (X509Certificate) keyStore.getCertificate(alias);
            if (privateKey == null || certificate == null) {
                throw new BusinessException("No fue posible resolver llave privada/certificado para firma.");
            }
            policyValidator.validate(certificate, request.ruc());

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            Document document = dbf.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(request.xml().getBytes(StandardCharsets.UTF_8)));
            Element root = document.getDocumentElement();
            String rootId = root.getAttribute("id");
            if (rootId == null || rootId.isBlank()) {
                throw new BusinessException("El XML a firmar no contiene atributo id en el nodo raiz.");
            }

            XMLSignatureFactory signatureFactory = XMLSignatureFactory.getInstance("DOM");
            String signatureId = "Signature-SRI";
            String keyInfoId = "KeyInfo-SRI";
            String signedPropsId = "SignedProperties-SRI";

            KeyInfoFactory kif = signatureFactory.getKeyInfoFactory();
            X509Data x509Data = kif.newX509Data(Collections.singletonList(certificate));
            KeyInfo keyInfo = kif.newKeyInfo(Collections.singletonList(x509Data), keyInfoId);

            XMLObject xadesObject = buildXadesObject(
                    document,
                    signatureFactory,
                    certificate,
                    signatureId,
                    signedPropsId
            );

            Reference comprobanteRef = signatureFactory.newReference(
                    "#" + rootId,
                    signatureFactory.newDigestMethod(DIGEST_ALGO, null),
                    Collections.singletonList(signatureFactory.newTransform(Transform.ENVELOPED, (javax.xml.crypto.dsig.spec.TransformParameterSpec) null)),
                    null,
                    null
            );

            Reference signedPropertiesRef = signatureFactory.newReference(
                    "#" + signedPropsId,
                    signatureFactory.newDigestMethod(DIGEST_ALGO, null),
                    Collections.singletonList(signatureFactory.newTransform(CanonicalizationMethod.INCLUSIVE, (javax.xml.crypto.dsig.spec.TransformParameterSpec) null)),
                    XADES_SIGNED_PROPS_TYPE,
                    null
            );

            Reference keyInfoRef = signatureFactory.newReference(
                    "#" + keyInfoId,
                    signatureFactory.newDigestMethod(DIGEST_ALGO, null),
                    Collections.singletonList(signatureFactory.newTransform(CanonicalizationMethod.INCLUSIVE, (javax.xml.crypto.dsig.spec.TransformParameterSpec) null)),
                    null,
                    null
            );

            List<Reference> references = new ArrayList<>();
            references.add(comprobanteRef);
            references.add(signedPropertiesRef);
            references.add(keyInfoRef);

            SignedInfo signedInfo = signatureFactory.newSignedInfo(
                    signatureFactory.newCanonicalizationMethod(CanonicalizationMethod.INCLUSIVE, (javax.xml.crypto.dsig.spec.C14NMethodParameterSpec) null),
                    signatureFactory.newSignatureMethod(SIGNATURE_ALGO, null),
                    references
            );

            DOMSignContext signContext = new DOMSignContext(privateKey, document.getDocumentElement());
            signContext.setIdAttributeNS(root, null, "id");
            signContext.setProperty("org.jcp.xml.dsig.secureValidation", Boolean.FALSE);
            XMLSignature signature = signatureFactory.newXMLSignature(
                    signedInfo,
                    keyInfo,
                    Collections.singletonList(xadesObject),
                    signatureId,
                    null
            );
            signature.sign(signContext);

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.INDENT, "no");
            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(document), new StreamResult(writer));
            String xmlFirmado = writer.toString();

            return new FirmaService.FirmaResultado(
                    xmlFirmado,
                    cryptoService.sha256Hex(xmlFirmado.getBytes(StandardCharsets.UTF_8)),
                    providerCode(),
                    cryptoService.sha256Hex(certificate.getEncoded()),
                    SignatureProfile.XMLDSIG_ENVELOPED
            );
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("No fue posible firmar el XML con certificado P12/PFX: " + ex.getMessage());
        } catch (Throwable ex) {
            throw ex;
        }
    }

    private XMLObject buildXadesObject(Document document,
                                       XMLSignatureFactory signatureFactory,
                                       X509Certificate certificate,
                                       String signatureId,
                                       String signedPropsId) throws Exception {
        Element qualifyingProperties = document.createElementNS(XADES_NS, "xades:QualifyingProperties");
        qualifyingProperties.setAttribute("Target", "#" + signatureId);
        qualifyingProperties.setAttributeNS(XMLNS_NS, "xmlns:xades", XADES_NS);
        qualifyingProperties.setAttributeNS(XMLNS_NS, "xmlns:ds", javax.xml.crypto.dsig.XMLSignature.XMLNS);

        Element signedProperties = document.createElementNS(XADES_NS, "xades:SignedProperties");
        signedProperties.setAttribute("Id", signedPropsId);
        signedProperties.setIdAttribute("Id", true);

        Element signedSignatureProperties = document.createElementNS(XADES_NS, "xades:SignedSignatureProperties");

        Element signingTime = document.createElementNS(XADES_NS, "xades:SigningTime");
        String signingTimeValue = OffsetDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        signingTime.setTextContent(signingTimeValue);
        signedSignatureProperties.appendChild(signingTime);

        Element signingCertificate = document.createElementNS(XADES_NS, "xades:SigningCertificate");
        Element cert = document.createElementNS(XADES_NS, "xades:Cert");
        Element certDigest = document.createElementNS(XADES_NS, "xades:CertDigest");
        Element digestMethod = document.createElementNS(javax.xml.crypto.dsig.XMLSignature.XMLNS, "ds:DigestMethod");
        digestMethod.setAttribute("Algorithm", DIGEST_ALGO);
        Element digestValue = document.createElementNS(javax.xml.crypto.dsig.XMLSignature.XMLNS, "ds:DigestValue");
        digestValue.setTextContent(base64Sha1(certificate.getEncoded()));
        certDigest.appendChild(digestMethod);
        certDigest.appendChild(digestValue);

        Element issuerSerial = document.createElementNS(XADES_NS, "xades:IssuerSerial");
        Element issuerName = document.createElementNS(javax.xml.crypto.dsig.XMLSignature.XMLNS, "ds:X509IssuerName");
        issuerName.setTextContent(certificate.getIssuerX500Principal().getName());
        Element serialNumber = document.createElementNS(javax.xml.crypto.dsig.XMLSignature.XMLNS, "ds:X509SerialNumber");
        serialNumber.setTextContent(toUnsignedSerial(certificate.getSerialNumber()));
        issuerSerial.appendChild(issuerName);
        issuerSerial.appendChild(serialNumber);

        cert.appendChild(certDigest);
        cert.appendChild(issuerSerial);
        signingCertificate.appendChild(cert);
        signedSignatureProperties.appendChild(signingCertificate);

        signedProperties.appendChild(signedSignatureProperties);
        qualifyingProperties.appendChild(signedProperties);

        return signatureFactory.newXMLObject(
                Collections.singletonList(new DOMStructure(qualifyingProperties)),
                null,
                null,
                null
        );
    }

    private String toUnsignedSerial(BigInteger serial) {
        if (serial == null) {
            return "0";
        }
        return serial.signum() < 0 ? serial.negate().toString() : serial.toString();
    }

    private String base64Sha1(byte[] content) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        byte[] result = digest.digest(content);
        return Base64.getEncoder().encodeToString(result);
    }

    private SignatureValidationResult validateLocally(Document document,
                                                      X509Certificate certificate,
                                                      String rootId,
                                                      String signedPropsId,
                                                      String keyInfoId) throws Exception {
        XMLSignatureFactory signatureFactory = XMLSignatureFactory.getInstance("DOM");
        NodeList signatures = document.getElementsByTagNameNS(javax.xml.crypto.dsig.XMLSignature.XMLNS, "Signature");
        if (signatures == null || signatures.getLength() == 0) {
            return new SignatureValidationResult(false, false, 0, "[]");
        }
        Element signatureElement = (Element) signatures.item(0);
        DOMValidateContext validateContext = new DOMValidateContext(certificate.getPublicKey(), signatureElement);
        validateContext.setProperty("org.jcp.xml.dsig.secureValidation", Boolean.FALSE);
        Element root = document.getDocumentElement();
        root.setIdAttribute("id", true);
        markIdAttribute(document, XADES_NS, "SignedProperties", "Id", signedPropsId);
        markIdAttribute(document, javax.xml.crypto.dsig.XMLSignature.XMLNS, "KeyInfo", "Id", keyInfoId);
        validateContext.setIdAttributeNS(root, null, "id");

        XMLSignature xmlSignature = signatureFactory.unmarshalXMLSignature(validateContext);
        boolean coreValid = xmlSignature.validate(validateContext);
        boolean signatureValueValid = xmlSignature.getSignatureValue().validate(validateContext);
        List<?> refs = xmlSignature.getSignedInfo().getReferences();
        java.util.ArrayList<String> refsJson = new java.util.ArrayList<>();
        for (int i = 0; i < refs.size(); i++) {
            Reference reference = (Reference) refs.get(i);
            boolean valid = reference.validate(validateContext);
            String uri = reference.getURI() == null ? "" : reference.getURI();
            refsJson.add("{\"idx\":" + i + ",\"uri\":\"" + uri + "\",\"valid\":" + valid + "}");
        }
        String referencesValidJson = "[" + String.join(",", refsJson) + "]";
        return new SignatureValidationResult(coreValid, signatureValueValid, refs.size(), referencesValidJson);
    }

    private SignatureValidationResult validateRoundTrip(String xmlFirmado,
                                                        X509Certificate certificate,
                                                        String rootId,
                                                        String signedPropsId,
                                                        String keyInfoId) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        Document parsed = dbf.newDocumentBuilder()
                .parse(new ByteArrayInputStream(xmlFirmado.getBytes(StandardCharsets.UTF_8)));
        return validateLocally(parsed, certificate, rootId, signedPropsId, keyInfoId);
    }

    private void markIdAttribute(Document document,
                                 String namespace,
                                 String localName,
                                 String idAttribute,
                                 String expectedId) {
        NodeList nodes = document.getElementsByTagNameNS(namespace, localName);
        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            String value = element.getAttribute(idAttribute);
            if (expectedId == null || expectedId.equals(value)) {
                element.setIdAttribute(idAttribute, true);
            }
        }
    }

    private record SignatureValidationResult(boolean coreValid,
                                             boolean signatureValueValid,
                                             int referenceCount,
                                             String referencesValidJson) {
    }
}
