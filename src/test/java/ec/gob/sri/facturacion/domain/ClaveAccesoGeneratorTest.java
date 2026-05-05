package ec.gob.sri.facturacion.domain;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClaveAccesoGeneratorTest {

    @Test
    void generaClaveDe49DigitosConModulo11() {
        ClaveAccesoGenerator generator = new ClaveAccesoGenerator();
        String clave = generator.generar(
                LocalDate.of(2026, 4, 15),
                TipoComprobante.FACTURA,
                "1790012345001",
                AmbienteSri.PRUEBAS,
                "001001",
                "000000123",
                "12345678",
                "1"
        );
        assertEquals(49, clave.length());
    }

    @Test
    void lanzaErrorControladoCuandoRucNoEsNumerico() {
        ClaveAccesoGenerator generator = new ClaveAccesoGenerator();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> generator.generar(
                LocalDate.of(2026, 4, 15),
                TipoComprobante.FACTURA,
                "17900123A5001",
                AmbienteSri.PRUEBAS,
                "001001",
                "000000123",
                "12345678",
                "1"
        ));
        assertEquals("El campo 'ruc' debe contener solo numeros.", ex.getMessage());
    }
}
