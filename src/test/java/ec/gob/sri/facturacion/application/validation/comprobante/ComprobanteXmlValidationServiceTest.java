package ec.gob.sri.facturacion.application.validation.comprobante;

import java.time.LocalDate;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.ClaveAccesoGenerator;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.config.ComprobanteValidationProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

class ComprobanteXmlValidationServiceTest {

    private static final String CLAVE_FACTURA_PRUEBAS = new ClaveAccesoGenerator().generar(
            LocalDate.of(2026, 4, 15),
            TipoComprobante.FACTURA,
            "1790012345001",
            AmbienteSri.PRUEBAS,
            "001001",
            "000000001",
            "12345678",
            "1"
    );

    @Test
    void validarXmlFactura_ok() {
        ComprobanteValidationProperties props = new ComprobanteValidationProperties();
        props.setStrictXsd(false);
        props.setXsdBasePath("classpath:/xsd-no-presente-en-este-test/");
        ComprobanteXmlValidationService service = new ComprobanteXmlValidationService(props, new DefaultResourceLoader());

        service.validar(xmlFactura(), TipoComprobante.FACTURA, CLAVE_FACTURA_PRUEBAS, AmbienteSri.PRUEBAS, "1790012345001");
    }

    @Test
    void validarXmlFacturaFechaInvalida_falla() {
        ComprobanteValidationProperties props = new ComprobanteValidationProperties();
        props.setStrictXsd(false);
        props.setXsdBasePath("classpath:/xsd-no-presente-en-este-test/");
        ComprobanteXmlValidationService service = new ComprobanteXmlValidationService(props, new DefaultResourceLoader());

        String xml = xmlFactura().replace("15/04/2026", "2026-04-15");
        Assertions.assertThrows(BusinessException.class, () ->
                service.validar(xml, TipoComprobante.FACTURA, CLAVE_FACTURA_PRUEBAS, AmbienteSri.PRUEBAS, "1790012345001"));
    }

    private String xmlFactura() {
        return "<factura id=\"comprobante\" version=\"2.1.0\">"
                + "<infoTributaria>"
                + "<ambiente>1</ambiente>"
                + "<tipoEmision>1</tipoEmision>"
                + "<razonSocial>EMISOR</razonSocial>"
                + "<ruc>1790012345001</ruc>"
                + "<claveAcceso>" + CLAVE_FACTURA_PRUEBAS + "</claveAcceso>"
                + "<codDoc>01</codDoc>"
                + "<estab>001</estab>"
                + "<ptoEmi>001</ptoEmi>"
                + "<secuencial>000000001</secuencial>"
                + "<dirMatriz>MATRIZ</dirMatriz>"
                + "</infoTributaria>"
                + "<infoFactura>"
                + "<fechaEmision>15/04/2026</fechaEmision>"
                + "<tipoIdentificacionComprador>05</tipoIdentificacionComprador>"
                + "<razonSocialComprador>CLIENTE</razonSocialComprador>"
                + "<identificacionComprador>0912345678</identificacionComprador>"
                + "<totalSinImpuestos>10.00</totalSinImpuestos>"
                + "<totalDescuento>0.00</totalDescuento>"
                + "<propina>0.00</propina>"
                + "<importeTotal>11.30</importeTotal>"
                + "</infoFactura>"
                + "</factura>";
    }
}
