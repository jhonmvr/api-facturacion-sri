package ec.gob.sri.facturacion.application.service.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import ec.gob.sri.facturacion.SriRestApiApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest(classes = SriRestApiApplication.class)
class SriCatalogServiceIT {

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

    @Autowired
    private SriCatalogService sriCatalogService;

    @Test
    void ivaEtiquetaPriorizaTarifaDelXml() {
        assertEquals("15", sriCatalogService.ivaPorcentajeEtiqueta("4", new BigDecimal("15.0")));
    }

    @Test
    void ivaEtiquetaSinTarifaUsaTabla17EnBd() {
        assertEquals("15", sriCatalogService.ivaPorcentajeEtiqueta("4", null));
        assertEquals("12", sriCatalogService.ivaPorcentajeEtiqueta("2", null));
    }

    @Test
    void formaPago01() {
        assertTrue(sriCatalogService.descripcionFormaPago("01").orElse("").contains("SIN UTILIZACION"));
    }

    @Test
    void compensacion1() {
        assertTrue(sriCatalogService.descripcionCompensacion(1).orElse("").contains("2%"));
    }
}
