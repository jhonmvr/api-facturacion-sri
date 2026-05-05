package ec.gob.sri.facturacion.infrastructure.sri;

public interface SriRecepcionClient {
    RecepcionResultado enviar(String xmlFirmado, String claveAcceso);

    record RecepcionResultado(String estado,
                              String codigo,
                              String mensaje,
                              String solicitudSoap,
                              String respuestaSoap) {
    }
}
