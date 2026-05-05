package ec.gob.sri.facturacion.application.dto.request;

import java.time.LocalDate;
import java.util.List;

public interface ComprobantePayload {
    String ruc();

    String serie();

    String secuencial();

    String codigoNumerico();

    LocalDate fechaEmision();

    String razonSocialEmisor();

    String nombreComercial();

    String direccionMatriz();

    String direccionEstablecimiento();

    String identificacionReceptor();

    String razonSocialReceptor();

    List<AdicionalRequest> adicionales();
}
