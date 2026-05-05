/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.xml.bind.annotation.XmlAccessType
 *  javax.xml.bind.annotation.XmlAccessorType
 *  javax.xml.bind.annotation.XmlElement
 *  javax.xml.bind.annotation.XmlType
 */
package ec.gob.sri.comprobantes.modelo.notacredito;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(value=XmlAccessType.FIELD)
@XmlType(name="detalle", propOrder={"motivoModificacion"})
public class Detalle {
    @XmlElement(required=true)
    protected String motivoModificacion;

    public String getMotivoModificacion() {
        return this.motivoModificacion;
    }

    public void setMotivoModificacion(String value) {
        this.motivoModificacion = value;
    }
}

