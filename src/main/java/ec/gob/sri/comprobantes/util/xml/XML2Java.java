/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  ec.gob.sri.comprobantes.ws.aut.Autorizacion
 *  javax.xml.bind.JAXBContext
 *  javax.xml.bind.Unmarshaller
 */
package ec.gob.sri.comprobantes.util.xml;

import ec.gob.sri.comprobantes.modelo.factura.Factura;
import ec.gob.sri.comprobantes.modelo.liquidacion.LiquidacionCompra;
import ec.gob.sri.comprobantes.modelo.guia.GuiaRemision;
import ec.gob.sri.comprobantes.modelo.notacredito.NotaCredito;
import ec.gob.sri.comprobantes.modelo.notadebito.NotaDebito;
import ec.gob.sri.comprobantes.modelo.rentencion.ComprobanteRetencion;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import org.w3c.dom.Node;

public class XML2Java {
    public static Factura unmarshalFacturaXml(String xml) throws Exception {
        JAXBContext context = JAXBContext.newInstance("ec.gob.sri.comprobantes.modelo.factura");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xml)) {
            return (Factura) unmarshaller.unmarshal(reader);
        }
    }

    public static Factura unmarshalFactura(String pathArchivo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.factura");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        Factura item = (Factura)unmarshaller.unmarshal((Reader)new InputStreamReader((InputStream)new FileInputStream(pathArchivo), "UTF-8"));
        return item;
    }

    public static Factura unmarshalFactura(Node nodo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.factura");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        Factura item = (Factura)unmarshaller.unmarshal(nodo);
        return item;
    }

    public static NotaDebito unmarshalNotaDebitoXml(String xml) throws Exception {
        JAXBContext context = JAXBContext.newInstance("ec.gob.sri.comprobantes.modelo.notadebito");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xml)) {
            return (NotaDebito) unmarshaller.unmarshal(reader);
        }
    }

    public static NotaDebito unmarshalNotaDebito(String pathArchivo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.notadebito");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        NotaDebito item = (NotaDebito)unmarshaller.unmarshal((Reader)new InputStreamReader((InputStream)new FileInputStream(pathArchivo), "UTF-8"));
        return item;
    }

    public static NotaDebito unmarshalNotaDebito(Node nodo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.notadebito");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        NotaDebito item = (NotaDebito)unmarshaller.unmarshal(nodo);
        return item;
    }

    public static NotaCredito unmarshalNotaCreditoXml(String xml) throws Exception {
        JAXBContext context = JAXBContext.newInstance("ec.gob.sri.comprobantes.modelo.notacredito");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xml)) {
            return (NotaCredito) unmarshaller.unmarshal(reader);
        }
    }

    public static NotaCredito unmarshalNotaCredito(String pathArchivo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.notacredito");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        NotaCredito item = (NotaCredito)unmarshaller.unmarshal((Reader)new InputStreamReader((InputStream)new FileInputStream(pathArchivo), "UTF-8"));
        return item;
    }

    public static NotaCredito unmarshalNotaCredito(Node nodo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.notacredito");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        NotaCredito item = (NotaCredito)unmarshaller.unmarshal(nodo);
        return item;
    }

    public static GuiaRemision unmarshalGuiaRemisionXml(String xml) throws Exception {
        JAXBContext context = JAXBContext.newInstance("ec.gob.sri.comprobantes.modelo.guia");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xml)) {
            return (GuiaRemision) unmarshaller.unmarshal(reader);
        }
    }

    public static GuiaRemision unmarshalGuiaRemision(String pathArchivo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.guia");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        GuiaRemision item = (GuiaRemision)unmarshaller.unmarshal((Reader)new InputStreamReader((InputStream)new FileInputStream(pathArchivo), "UTF-8"));
        return item;
    }

    public static GuiaRemision unmarshalGuiaRemision(Node nodo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.guia");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        GuiaRemision item = (GuiaRemision)unmarshaller.unmarshal(nodo);
        return item;
    }

    public static ComprobanteRetencion unmarshalComprobanteRetencionXml(String xml) throws Exception {
        JAXBContext context = JAXBContext.newInstance("ec.gob.sri.comprobantes.modelo.rentencion");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xml)) {
            return (ComprobanteRetencion) unmarshaller.unmarshal(reader);
        }
    }

    public static ComprobanteRetencion unmarshalComprobanteRetencion(String pathArchivo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.rentencion");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        ComprobanteRetencion item = (ComprobanteRetencion)unmarshaller.unmarshal((Reader)new InputStreamReader((InputStream)new FileInputStream(pathArchivo), StandardCharsets.UTF_8));
        return item;
    }

    public static ComprobanteRetencion unmarshalComprobanteRetencion(Node nodo) throws Exception {
        JAXBContext context = JAXBContext.newInstance((String)"ec.gob.sri.comprobantes.modelo.rentencion");
        Unmarshaller unmarshaller = context.createUnmarshaller();
        ComprobanteRetencion item = (ComprobanteRetencion)unmarshaller.unmarshal(nodo);
        return item;
    }

    public static LiquidacionCompra unmarshalLiquidacionCompraXml(String xml) throws Exception {
        JAXBContext context = JAXBContext.newInstance(
                LiquidacionCompra.class,
                ec.gob.sri.comprobantes.modelo.InfoTributaria.class,
                ec.gob.sri.comprobantes.modelo.factura.Impuesto.class
        );
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xml)) {
            return (LiquidacionCompra) unmarshaller.unmarshal(reader);
        }
    }

}

