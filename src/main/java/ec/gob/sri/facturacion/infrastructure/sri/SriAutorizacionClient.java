package ec.gob.sri.facturacion.infrastructure.sri;

public interface SriAutorizacionClient {
    AutorizacionResultado autorizar(String claveAcceso);

    record AutorizacionResultado(String estado,
                                 String codigo,
                                 String numeroAutorizacion,
                                 String mensaje,
                                 String xmlAutorizado,
                                 String solicitudSoap,
                                 String respuestaSoap) {
    }
}
