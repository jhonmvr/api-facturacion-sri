package ec.gob.sri.facturacion.infrastructure.ride;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;

/**
 * Imágenes mínimas por defecto cuando no existen assets en classpath (logo / marca de agua).
 */
public final class RideImageStreams {

    private static final byte[] ONE_PIXEL_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==");

    private RideImageStreams() {
    }

    public static InputStream defaultLogoOrMarcaAgua() {
        return new ByteArrayInputStream(ONE_PIXEL_PNG);
    }
}
