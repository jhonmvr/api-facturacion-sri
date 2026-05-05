package ec.gob.sri.facturacion.domain;

public enum AmbienteSri {
    PRUEBAS("1"),
    PRODUCCION("2");

    private final String codigo;

    AmbienteSri(String codigo) {
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }
}
