package ec.gob.sri.facturacion.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

@Component
public class ClaveAccesoGenerator {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("ddMMyyyy");

    public String generar(LocalDate fechaEmision,
                          TipoComprobante tipoComprobante,
                          String ruc,
                          AmbienteSri ambiente,
                          String serie,
                          String secuencial,
                          String codigoNumerico,
                          String tipoEmision) {
        requireDigits("ruc", ruc);
        requireDigits("serie", serie);
        requireDigits("secuencial", secuencial);
        requireDigits("codigoNumerico", codigoNumerico);
        requireDigits("tipoEmision", tipoEmision);
        StringBuilder clave = new StringBuilder();
        clave.append(fechaEmision.format(FORMAT));
        clave.append(tipoComprobante.codigo());
        clave.append(padLeft(ruc, 13));
        clave.append(ambiente.codigo());
        clave.append(padLeft(serie, 6));
        clave.append(padLeft(secuencial, 9));
        clave.append(padLeft(codigoNumerico, 8));
        clave.append(tipoEmision);
        int digito = generarDigitoModulo11(clave.toString());
        clave.append(digito);
        String resultado = clave.toString();
        if (resultado.length() != 49) {
            throw new IllegalArgumentException("La clave de acceso generada no tiene 49 digitos.");
        }
        return resultado;
    }

    int generarDigitoModulo11(String cadena) {
        int baseMultiplicador = 7;
        int multiplicador = 2;
        int total = 0;
        for (int i = cadena.length() - 1; i >= 0; i--) {
            int valor = Character.digit(cadena.charAt(i), 10);
            if (valor < 0) {
                throw new IllegalArgumentException("La clave de acceso contiene caracteres no numericos.");
            }
            total += valor * multiplicador;
            multiplicador++;
            if (multiplicador > baseMultiplicador) {
                multiplicador = 2;
            }
        }
        int verificador = (11 - (total % 11));
        if (verificador == 11) {
            return 0;
        }
        if (verificador == 10) {
            return 1;
        }
        return verificador;
    }

    private String padLeft(String valor, int longitud) {
        String normalized = valor == null ? null : valor.trim();
        if (normalized == null || normalized.isEmpty()) {
            throw new IllegalArgumentException("Valor requerido para construir clave de acceso.");
        }
        if (normalized.length() > longitud) {
            throw new IllegalArgumentException("El valor '" + normalized + "' excede la longitud esperada de " + longitud + " digitos.");
        }
        return String.format("%1$" + longitud + "s", normalized).replace(' ', '0');
    }

    private void requireDigits(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El campo '" + field + "' es obligatorio para generar la clave de acceso.");
        }
        if (!value.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("El campo '" + field + "' debe contener solo numeros.");
        }
    }
}
