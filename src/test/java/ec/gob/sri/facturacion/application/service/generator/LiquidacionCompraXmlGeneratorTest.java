package ec.gob.sri.facturacion.application.service.generator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import ec.gob.sri.comprobantes.util.xml.XML2Java;
import ec.gob.sri.facturacion.SriRestApiApplication;
import ec.gob.sri.facturacion.application.dto.request.DetalleRequest;
import ec.gob.sri.facturacion.application.dto.request.ImpuestoRequest;
import ec.gob.sri.facturacion.application.dto.request.LiquidacionCompraRequest;
import ec.gob.sri.facturacion.application.dto.request.PagoRequest;
import ec.gob.sri.facturacion.application.validation.comprobante.ComprobanteXmlValidationService;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.ClaveAccesoGenerator;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.config.ComprobanteValidationProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest(classes = SriRestApiApplication.class)
class LiquidacionCompraXmlGeneratorTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("sri_api_test")
            .withUsername("sri")
            .withPassword("sri");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    private static final String CLAVE = new ClaveAccesoGenerator().generar(
            LocalDate.of(2026, 4, 15),
            TipoComprobante.LIQUIDACION_COMPRA,
            "1790012345001",
            AmbienteSri.PRUEBAS,
            "001001",
            "000000001",
            "12345678",
            "1"
    );

    @Autowired
    private LiquidacionCompraXmlGenerator generator;

    @Test
    void xmlGenerado_cumpleValidacionConXsdLiquidacion() throws Exception {
        LiquidacionCompraRequest request = new LiquidacionCompraRequest(
                "1790012345001",
                "001001",
                "000000001",
                "12345678",
                LocalDate.of(2026, 4, 15),
                "EMISOR SA",
                "EMISOR",
                "MATRIZ",
                "ESTAB",
                "0912345678",
                "05",
                "PROVEEDOR SA",
                "DIR PROVEEDOR",
                new BigDecimal("10.00"),
                new BigDecimal("0.00"),
                new BigDecimal("11.30"),
                List.of(new DetalleRequest(
                        "A1",
                        null,
                        "DET",
                        new BigDecimal("1.0"),
                        new BigDecimal("10.0"),
                        new BigDecimal("0.0"),
                        new BigDecimal("10.0"),
                        List.of(new ImpuestoRequest(
                                "2",
                                "2",
                                new BigDecimal("10.0"),
                                new BigDecimal("13.0"),
                                new BigDecimal("1.3")
                        ))
                )),
                List.of(new PagoRequest("01", new BigDecimal("11.30"), null, null)),
                List.of()
        );

        generator.validar(request);
        String xml = generator.generarXml(request, CLAVE, AmbienteSri.PRUEBAS);

        ComprobanteValidationProperties props = new ComprobanteValidationProperties();
        props.setStrictXsd(true);
        props.setXsdBasePath("classpath:sri/xsd");
        ComprobanteXmlValidationService service = new ComprobanteXmlValidationService(props, new DefaultResourceLoader());
        service.validar(xml, TipoComprobante.LIQUIDACION_COMPRA, CLAVE, AmbienteSri.PRUEBAS, "1790012345001");

        Assertions.assertNotNull(XML2Java.unmarshalLiquidacionCompraXml(xml).getInfoLiquidacionCompra());
    }
}
