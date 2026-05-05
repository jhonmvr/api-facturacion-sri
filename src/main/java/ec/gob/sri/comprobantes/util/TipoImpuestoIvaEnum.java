/*
 * Decompiled with CFR 0.152.
 */
package ec.gob.sri.comprobantes.util;

public enum TipoImpuestoIvaEnum {
    IVA_VENTA_0("0"),
    IVA_VENTA_12("2"),
    IVA_VENTA_15("4"),
    IVA_VENTA_5("5"),
    IVA_NO_OBJETO("6"),
    IVA_EXCENTO("7"),
    IVA_DIFERENCIADO("8");

    private String code;

    private TipoImpuestoIvaEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }
}

