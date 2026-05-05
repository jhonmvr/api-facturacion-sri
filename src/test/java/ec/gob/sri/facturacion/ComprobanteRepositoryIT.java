package ec.gob.sri.facturacion;

import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.ComprobanteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest
class ComprobanteRepositoryIT {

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
    private ComprobanteRepository repository;

    @Test
    void persisteComprobante() {
        ComprobanteEntity entity = new ComprobanteEntity();
        entity.setTipo(TipoComprobante.FACTURA);
        entity.setClaveAcceso("150420260117900123450011001001000000123123456781");
        entity.setSecuencial("000000123");
        entity.setAmbiente("PRUEBAS");
        entity.setEstado(EstadoComprobante.CREADO);
        entity.setCodigoNumerico("12345678");
        entity.setSerie("001001");
        entity.setRuc("1790012345001");
        entity.setFechaEmision(LocalDate.of(2026, 4, 15));

        repository.save(entity);
        assertTrue(repository.findByClaveAcceso(entity.getClaveAcceso()).isPresent());
    }
}
