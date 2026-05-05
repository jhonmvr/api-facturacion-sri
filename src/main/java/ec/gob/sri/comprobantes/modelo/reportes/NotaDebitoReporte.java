/*
 * Decompiled with CFR 0.152.
 */
package ec.gob.sri.comprobantes.modelo.reportes;

import ec.gob.sri.comprobantes.modelo.notadebito.Impuesto;
import ec.gob.sri.comprobantes.modelo.notadebito.NotaDebito;
import ec.gob.sri.comprobantes.modelo.reportes.DetallesAdicionalesReporte;
import ec.gob.sri.comprobantes.modelo.reportes.FormasPago;
import ec.gob.sri.comprobantes.modelo.reportes.InformacionAdicional;
import ec.gob.sri.comprobantes.modelo.reportes.IvaDiferenteCeroReporte;
import ec.gob.sri.comprobantes.modelo.reportes.TotalComprobante;
import ec.gob.sri.comprobantes.modelo.reportes.TotalesComprobante;
import ec.gob.sri.comprobantes.util.TipoImpuestoEnum;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.comprobantes.util.TipoImpuestoIvaEnum;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NotaDebitoReporte {
    private final SriCatalogService catalog;
    private NotaDebito notaDebito;
    private List<DetallesAdicionalesReporte> detallesAdiciones;
    private List<InformacionAdicional> infoAdicional;
    private List<FormasPago> formasPago;
    private List<TotalesComprobante> totalesComprobante;

    public NotaDebitoReporte(NotaDebito notaDebito, SriCatalogService catalog) {
        this.notaDebito = notaDebito;
        this.catalog = catalog;
    }

    public List<DetallesAdicionalesReporte> getDetallesAdiciones() {
        this.detallesAdiciones = new ArrayList<DetallesAdicionalesReporte>();
        for (NotaDebito.Motivos.Motivo motivo : this.notaDebito.getMotivos().getMotivo()) {
            DetallesAdicionalesReporte detAd = new DetallesAdicionalesReporte();
            detAd.setRazonModificacion(motivo.getRazon());
            detAd.setValorModificacion(motivo.getValor().toString());
            detAd.setInfoAdicional(this.getInfoAdicional());
            if (this.getFormasPago() != null) {
                detAd.setFormasPago(this.getFormasPago());
            }
            detAd.setTotalesComprobante(this.getTotalesComprobante());
            this.detallesAdiciones.add(detAd);
        }
        return this.detallesAdiciones;
    }

    private String obtenerDetalleFormaPago(String codigo) {
        return catalog.descripcionFormaPago(codigo).orElse(codigo != null ? codigo : "");
    }

    public void setDetallesAdiciones(List<DetallesAdicionalesReporte> detallesAdiciones) {
        this.detallesAdiciones = detallesAdiciones;
    }

    public NotaDebito getNotaDebito() {
        return this.notaDebito;
    }

    public void setNotaDebito(NotaDebito notaDebito) {
        this.notaDebito = notaDebito;
    }

    public List<InformacionAdicional> getInfoAdicional() {
        if (this.notaDebito.getInfoAdicional() != null && !this.notaDebito.getInfoAdicional().getCampoAdicional().isEmpty()) {
            this.infoAdicional = new ArrayList<InformacionAdicional>();
            for (NotaDebito.InfoAdicional.CampoAdicional info : this.notaDebito.getInfoAdicional().getCampoAdicional()) {
                InformacionAdicional ia = new InformacionAdicional(info.getValue(), info.getNombre());
                this.infoAdicional.add(ia);
            }
        }
        return this.infoAdicional;
    }

    public void setInfoAdicional(List<InformacionAdicional> infoAdicional) {
        this.infoAdicional = infoAdicional;
    }

    public List<FormasPago> getFormasPago() {
        if (this.getNotaDebito().getInfoNotaDebito().getPagos() != null) {
            this.formasPago = new ArrayList<FormasPago>();
            if (this.getNotaDebito().getInfoNotaDebito().getPagos().getPagos() != null && !this.getNotaDebito().getInfoNotaDebito().getPagos().getPagos().isEmpty()) {
                for (NotaDebito.InfoNotaDebito.Pago.DetallePago pa : this.getNotaDebito().getInfoNotaDebito().getPagos().getPagos()) {
                    this.formasPago.add(new FormasPago(this.obtenerDetalleFormaPago(pa.getFormaPago()), pa.getTotal().setScale(2).toString()));
                }
            }
        }
        return this.formasPago;
    }

    public void setFormasPago(List<FormasPago> formasPago) {
        this.formasPago = formasPago;
    }

    public List<TotalesComprobante> getTotalesComprobante() {
        this.totalesComprobante = new ArrayList<TotalesComprobante>();
        BigDecimal importeTotal = BigDecimal.ZERO.setScale(2);
        BigDecimal compensaciones = BigDecimal.ZERO.setScale(2);
        TotalComprobante tc = this.getTotalesND(this.notaDebito.getInfoNotaDebito());
        for (IvaDiferenteCeroReporte iva : tc.getIvaDistintoCero()) {
            if (iva.getSubtotal().compareTo(BigDecimal.ZERO) <= 0) continue;
            this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL " + iva.getTarifa() + "%", iva.getSubtotal(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDiferenciado()) {
            if (iva.getSubtotal().compareTo(BigDecimal.ZERO) <= 0) continue;
            this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL TARIFA ESPECIAL " + iva.getTarifa() + "%", iva.getSubtotal(), false));
        }
        if (tc.getSubtotal0().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL IVA 0%", tc.getSubtotal0(), false));
        }
        if (tc.getSubtotalNoSujetoIva().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL NO OBJETO IVA", tc.getSubtotalNoSujetoIva(), false));
        }
        if (tc.getSubtotalExentoIVA().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL EXENTO IVA", tc.getSubtotalExentoIVA(), false));
        }
        this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL SIN IMPUESTOS", this.notaDebito.getInfoNotaDebito().getTotalSinImpuestos(), false));
        if (tc.getTotalIce().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("ICE", tc.getTotalIce(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDistintoCero()) {
            this.totalesComprobante.add(new TotalesComprobante("IVA " + iva.getTarifa() + "%", iva.getValor(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDiferenciado()) {
            this.totalesComprobante.add(new TotalesComprobante("IVA " + iva.getTarifa() + "%", iva.getValor(), false));
        }
        if (tc.getTotalIRBPNR().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("IRBPNR", tc.getTotalIRBPNR(), false));
        }
        if (this.notaDebito.getInfoNotaDebito().getCompensaciones() != null) {
            for (NotaDebito.InfoNotaDebito.compensacion.detalleCompensaciones compensacion2 : this.notaDebito.getInfoNotaDebito().getCompensaciones().getCompensaciones()) {
                compensaciones = compensaciones.add(compensacion2.getValor());
            }
            importeTotal = this.notaDebito.getInfoNotaDebito().getValorTotal().add(compensaciones);
        }
        if (!compensaciones.equals(BigDecimal.ZERO.setScale(2))) {
            this.totalesComprobante.add(new TotalesComprobante("VALOR TOTAL", importeTotal, false));
            for (NotaDebito.InfoNotaDebito.compensacion.detalleCompensaciones compensacion2 : this.notaDebito.getInfoNotaDebito().getCompensaciones().getCompensaciones()) {
                if (compensacion2.getValor().equals(BigDecimal.ZERO.setScale(2))) continue;
                String detalleCompensacion = catalog.descripcionCompensacion(compensacion2.getCodigo())
                        .orElse("Compensación " + compensacion2.getCodigo());
                this.totalesComprobante.add(new TotalesComprobante("(-) " + detalleCompensacion, compensacion2.getValor(), true));
            }
            this.totalesComprobante.add(new TotalesComprobante("VALOR A PAGAR", this.notaDebito.getInfoNotaDebito().getValorTotal(), false));
        } else {
            this.totalesComprobante.add(new TotalesComprobante("VALOR TOTAL", this.notaDebito.getInfoNotaDebito().getValorTotal(), false));
        }
        return this.totalesComprobante;
    }

    private TotalComprobante getTotalesND(NotaDebito.InfoNotaDebito infoNotaDebito) {
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenteCero = new ArrayList<IvaDiferenteCeroReporte>();
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenciado = new ArrayList<IvaDiferenteCeroReporte>();
        BigDecimal totalIva = new BigDecimal(0.0);
        BigDecimal totalIva0 = new BigDecimal(0.0);
        BigDecimal totalICE = new BigDecimal(0.0);
        BigDecimal totalIRBPNR = new BigDecimal(0.0);
        BigDecimal totalExentoIVA = new BigDecimal(0.0);
        BigDecimal totalSinImpuesto = new BigDecimal(0.0);
        TotalComprobante tc = new TotalComprobante();
        for (Impuesto ti : infoNotaDebito.getImpuestos().getImpuesto()) {
            Integer cod = new Integer(ti.getCodigo());
            if (TipoImpuestoEnum.IVA.getCode() == cod.intValue() && ti.getValor().doubleValue() > 0.0) {
                IvaDiferenteCeroReporte iva;
                String tarifaEtiqueta = catalog.ivaPorcentajeEtiqueta(ti.getCodigoPorcentaje(), ti.getTarifa());
                if (ti.getCodigoPorcentaje().equals(TipoImpuestoIvaEnum.IVA_DIFERENCIADO.getCode())) {
                    iva = new IvaDiferenteCeroReporte(ti.getBaseImponible(), tarifaEtiqueta, ti.getValor());
                    ivaDiferenciado.add(iva);
                } else {
                    iva = new IvaDiferenteCeroReporte(ti.getBaseImponible(), tarifaEtiqueta, ti.getValor());
                    ivaDiferenteCero.add(iva);
                }
            }
            if (TipoImpuestoEnum.IVA.getCode() == cod.intValue() && TipoImpuestoIvaEnum.IVA_VENTA_0.getCode().equals(ti.getCodigoPorcentaje())) {
                totalIva0 = totalIva0.add(ti.getBaseImponible());
            }
            if (TipoImpuestoEnum.IVA.getCode() == cod.intValue() && TipoImpuestoIvaEnum.IVA_NO_OBJETO.getCode().equals(ti.getCodigoPorcentaje())) {
                totalSinImpuesto = totalSinImpuesto.add(ti.getBaseImponible());
            }
            if (TipoImpuestoEnum.IVA.getCode() == cod.intValue() && TipoImpuestoIvaEnum.IVA_EXCENTO.getCode().equals(ti.getCodigoPorcentaje())) {
                totalExentoIVA = totalExentoIVA.add(ti.getBaseImponible());
            }
            if (TipoImpuestoEnum.ICE.getCode() == cod.intValue()) {
                totalICE = totalICE.add(ti.getValor());
            }
            if (TipoImpuestoEnum.IRBPNR.getCode() != cod.intValue()) continue;
            totalIRBPNR = totalIRBPNR.add(ti.getValor());
        }
        tc.setSubtotal0(totalIva0);
        tc.setSubtotal(totalIva.add(totalIva0).add(totalExentoIVA).add(totalSinImpuesto).setScale(2));
        tc.setTotalIce(totalICE);
        tc.setTotalIRBPNR(totalIRBPNR);
        tc.setIvaDistintoCero(ivaDiferenteCero);
        tc.setIvaDiferenciado(ivaDiferenciado);
        tc.setSubtotalExentoIVA(totalExentoIVA.setScale(2));
        tc.setSubtotalNoSujetoIva(totalSinImpuesto);
        return tc;
    }

    public Date DeStringADate(String fecha) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String strFecha = fecha;
        Date fechaDate = null;
        try {
            fechaDate = formato.parse(strFecha);
            return fechaDate;
        }
        catch (ParseException ex) {
            return fechaDate;
        }
    }

}

