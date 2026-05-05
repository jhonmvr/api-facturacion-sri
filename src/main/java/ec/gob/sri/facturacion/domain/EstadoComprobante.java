package ec.gob.sri.facturacion.domain;

public enum EstadoComprobante {
    CREADO,
    FIRMADO,
    ENVIANDO,
    RECIBIDA,
    DEVUELTA,
    AUTORIZANDO,
    AUTORIZADO,
    NO_AUTORIZADO,
    EN_PROCESO,
    ERROR
}
