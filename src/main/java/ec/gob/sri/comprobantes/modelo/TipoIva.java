/*
 * Decompiled with CFR 0.152.
 */
package ec.gob.sri.comprobantes.modelo;

public class TipoIva {
    private Integer codigoPorcentajeImpuesto;
    private String descripcion;
    private String abreviatura;
    private String gravaIVA;
    private Integer porcentaje;

    public Integer getCodigoPorcentajeImpuesto() {
        return this.codigoPorcentajeImpuesto;
    }

    public void setCodigoPorcentajeImpuesto(Integer codigoPorcentajeImpuesto) {
        this.codigoPorcentajeImpuesto = codigoPorcentajeImpuesto;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getAbreviatura() {
        return this.abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        this.abreviatura = abreviatura;
    }

    public String getGravaIVA() {
        return this.gravaIVA;
    }

    public void setGravaIVA(String gravaIVA) {
        this.gravaIVA = gravaIVA;
    }

    public Integer getPorcentaje() {
        return this.porcentaje;
    }

    public void setPorcentaje(Integer porcentaje) {
        this.porcentaje = porcentaje;
    }
}

