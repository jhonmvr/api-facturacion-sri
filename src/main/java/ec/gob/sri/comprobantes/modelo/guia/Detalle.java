/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.xml.bind.annotation.XmlAccessType
 *  javax.xml.bind.annotation.XmlAccessorType
 *  javax.xml.bind.annotation.XmlAttribute
 *  javax.xml.bind.annotation.XmlElement
 *  javax.xml.bind.annotation.XmlType
 */
package ec.gob.sri.comprobantes.modelo.guia;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(value=XmlAccessType.FIELD)
@XmlType(name="detalle", propOrder={"codigoInterno", "codigoAdicional", "descripcion", "cantidad", "detallesAdicionales"})
public class Detalle {
    @XmlElement(required=true)
    protected String codigoInterno;
    protected String codigoAdicional;
    @XmlElement(required=true)
    protected String descripcion;
    @XmlElement(required=true)
    protected BigDecimal cantidad;
    protected DetallesAdicionales detallesAdicionales;

    public String getCodigoInterno() {
        return this.codigoInterno;
    }

    public void setCodigoInterno(String value) {
        this.codigoInterno = value;
    }

    public String getCodigoAdicional() {
        return this.codigoAdicional;
    }

    public void setCodigoAdicional(String value) {
        this.codigoAdicional = value;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String value) {
        this.descripcion = value;
    }

    public BigDecimal getCantidad() {
        return this.cantidad;
    }

    public void setCantidad(BigDecimal value) {
        this.cantidad = value;
    }

    public DetallesAdicionales getDetallesAdicionales() {
        return this.detallesAdicionales;
    }

    public void setDetallesAdicionales(DetallesAdicionales value) {
        this.detallesAdicionales = value;
    }

    @XmlAccessorType(value=XmlAccessType.FIELD)
    @XmlType(name="", propOrder={"detAdicional"})
    public static class DetallesAdicionales {
        protected List<DetAdicional> detAdicional;

        public List<DetAdicional> getDetAdicional() {
            if (this.detAdicional == null) {
                this.detAdicional = new ArrayList<DetAdicional>();
            }
            return this.detAdicional;
        }

        @XmlAccessorType(value=XmlAccessType.FIELD)
        @XmlType(name="")
        public static class DetAdicional {
            @XmlAttribute
            protected String nombre;
            @XmlAttribute
            protected String valor;

            public String getNombre() {
                return this.nombre;
            }

            public void setNombre(String value) {
                this.nombre = value;
            }

            public String getValor() {
                return this.valor;
            }

            public void setValor(String value) {
                this.valor = value;
            }
        }
    }
}

