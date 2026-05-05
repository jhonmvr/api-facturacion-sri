/*
 * Decompiled with CFR 0.152.
 */
package ec.gob.sri.comprobantes.modelo.reportes;

import ec.gob.sri.comprobantes.modelo.factura.Factura;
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

public class FacturaReporte {
    private final SriCatalogService catalog;
    private Factura factura;
    private String detalle1;
    private String detalle2;
    private String detalle3;
    private List<DetallesAdicionalesReporte> detallesAdiciones;
    private List<InformacionAdicional> infoAdicional;
    private List<FormasPago> formasPago;
    private List<TotalesComprobante> totalesComprobante;

    public FacturaReporte(Factura factura, SriCatalogService catalog) {
        this.factura = factura;
        this.catalog = catalog;
    }

    public Factura getFactura() {
        return this.factura;
    }

    public void setFactura(Factura factura) {
        this.factura = factura;
    }

    public String getDetalle1() {
        return this.detalle1;
    }

    public void setDetalle1(String detalle1) {
        this.detalle1 = detalle1;
    }

    public String getDetalle2() {
        return this.detalle2;
    }

    public void setDetalle2(String detalle2) {
        this.detalle2 = detalle2;
    }

    public String getDetalle3() {
        return this.detalle3;
    }

    public void setDetalle3(String detalle3) {
        this.detalle3 = detalle3;
    }

    public List<DetallesAdicionalesReporte> getDetallesAdiciones() {
        this.detallesAdiciones = new ArrayList<DetallesAdicionalesReporte>();
        for (Factura.Detalles.Detalle det : this.getFactura().getDetalles().getDetalle()) {
            DetallesAdicionalesReporte detAd = new DetallesAdicionalesReporte();
            detAd.setCodigoPrincipal(det.getCodigoPrincipal());
            detAd.setCodigoAuxiliar(det.getCodigoAuxiliar());
            detAd.setDescripcion(det.getDescripcion());
            detAd.setCantidad(det.getCantidad().toPlainString());
            detAd.setPrecioTotalSinImpuesto(det.getPrecioTotalSinImpuesto().toString());
            detAd.setPrecioUnitario(det.getPrecioUnitario());
            detAd.setPrecioSinSubsidio(det.getPrecioSinSubsidio());
            if (det.getDescuento() != null) {
                detAd.setDescuento(det.getDescuento().toString());
            }
            int i = 0;
            if (det.getDetallesAdicionales() != null && det.getDetallesAdicionales().getDetAdicional() != null && !det.getDetallesAdicionales().getDetAdicional().isEmpty()) {
                for (Factura.Detalles.Detalle.DetallesAdicionales.DetAdicional detAdicional : det.getDetallesAdicionales().getDetAdicional()) {
                    if (i == 0) {
                        detAd.setDetalle1(detAdicional.getNombre());
                    }
                    if (i == 1) {
                        detAd.setDetalle2(detAdicional.getNombre());
                    }
                    if (i == 2) {
                        detAd.setDetalle3(detAdicional.getNombre());
                    }
                    ++i;
                }
            }
            detAd.setInfoAdicional(this.getInfoAdicional());
            if (this.getFormasPago() != null) {
                detAd.setFormasPago(this.getFormasPago());
            }
            detAd.setTotalesComprobante(this.getTotalesComprobante());
            this.detallesAdiciones.add(detAd);
        }
        return this.detallesAdiciones;
    }

    public void setDetallesAdiciones(List<DetallesAdicionalesReporte> detallesAdiciones) {
        this.detallesAdiciones = detallesAdiciones;
    }

    public List<InformacionAdicional> getInfoAdicional() {
        if (this.getFactura().getInfoAdicional() != null) {
            this.infoAdicional = new ArrayList<InformacionAdicional>();
            if (this.getFactura().getInfoAdicional().getCampoAdicional() != null && !this.factura.getInfoAdicional().getCampoAdicional().isEmpty()) {
                for (Factura.InfoAdicional.CampoAdicional ca : this.getFactura().getInfoAdicional().getCampoAdicional()) {
                    this.infoAdicional.add(new InformacionAdicional(ca.getValue(), ca.getNombre()));
                }
            }
        }
        return this.infoAdicional;
    }

    public void setInfoAdicional(List<InformacionAdicional> infoAdicional) {
        this.infoAdicional = infoAdicional;
    }

    public List<FormasPago> getFormasPago() {
        if (this.getFactura().getInfoFactura().getPagos() != null) {
            this.formasPago = new ArrayList<FormasPago>();
            if (this.getFactura().getInfoFactura().getPagos().getPagos() != null && !this.factura.getInfoFactura().getPagos().getPagos().isEmpty()) {
                for (Factura.InfoFactura.Pago.DetallePago pa : this.getFactura().getInfoFactura().getPagos().getPagos()) {
                    this.formasPago.add(new FormasPago(this.obtenerDetalleFormaPago(pa.getFormaPago()), pa.getTotal().setScale(2).toString()));
                }
            }
        }
        return this.formasPago;
    }

    private String obtenerDetalleFormaPago(String codigo) {
        return catalog.descripcionFormaPago(codigo).orElse(codigo != null ? codigo : "");
    }

    public void setFormasPago(List<FormasPago> formasPago) {
        this.formasPago = formasPago;
    }

    public List<TotalesComprobante> getTotalesComprobante() {
        this.totalesComprobante = new ArrayList<TotalesComprobante>();
        BigDecimal importeTotal = BigDecimal.ZERO.setScale(2);
        BigDecimal compensaciones = BigDecimal.ZERO.setScale(2);
        TotalComprobante tc = this.getTotales(this.factura.getInfoFactura());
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
        this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL SIN IMPUESTOS", this.factura.getInfoFactura().getTotalSinImpuestos(), false));
        if (this.factura.getInfoFactura().getTotalDescuento().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("DESCUENTO", this.factura.getInfoFactura().getTotalDescuento(), false));
        }
        if (tc.getTotalIce().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("ICE", tc.getTotalIce(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDistintoCero()) {
            if (iva.getValor().compareTo(BigDecimal.ZERO) <= 0) continue;
            this.totalesComprobante.add(new TotalesComprobante("IVA " + iva.getTarifa() + "%", iva.getValor(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDiferenciado()) {
            if (iva.getValor().compareTo(BigDecimal.ZERO) <= 0) continue;
            this.totalesComprobante.add(new TotalesComprobante("IVA " + iva.getTarifa() + "%", iva.getValor(), false));
        }
        if (tc.getTotalIRBPNR().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("IRBPNR", tc.getTotalIRBPNR(), false));
        }
        if (this.factura.getInfoFactura().getPropina().compareTo(BigDecimal.ZERO) > 0) {
            this.totalesComprobante.add(new TotalesComprobante("PROPINA", this.factura.getInfoFactura().getPropina(), false));
        }
        if (this.factura.getInfoFactura().getCompensaciones() != null) {
            for (Factura.InfoFactura.compensacion.detalleCompensaciones compensacion2 : this.factura.getInfoFactura().getCompensaciones().getCompensaciones()) {
                compensaciones = compensaciones.add(compensacion2.getValor());
            }
            importeTotal = this.factura.getInfoFactura().getImporteTotal().add(compensaciones);
        }
        if (!compensaciones.equals(BigDecimal.ZERO.setScale(2))) {
            this.totalesComprobante.add(new TotalesComprobante("VALOR TOTAL", importeTotal, false));
            for (Factura.InfoFactura.compensacion.detalleCompensaciones compensacion2 : this.factura.getInfoFactura().getCompensaciones().getCompensaciones()) {
                if (compensacion2.getValor().equals(BigDecimal.ZERO.setScale(2))) continue;
                String detalleCompensacion = catalog.descripcionCompensacion(compensacion2.getCodigo())
                        .orElse("Compensación " + compensacion2.getCodigo());
                this.totalesComprobante.add(new TotalesComprobante("(-) " + detalleCompensacion, compensacion2.getValor(), true));
            }
            this.totalesComprobante.add(new TotalesComprobante("VALOR A PAGAR", this.factura.getInfoFactura().getImporteTotal(), false));
        } else {
            this.totalesComprobante.add(new TotalesComprobante("VALOR TOTAL", this.factura.getInfoFactura().getImporteTotal(), false));
        }
        return this.totalesComprobante;
    }

    public void setTotalesComprobante(List<TotalesComprobante> totalesComprobante) {
        this.totalesComprobante = totalesComprobante;
    }

    private TotalComprobante getTotales(Factura.InfoFactura infoFactura) {
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenteCero = new ArrayList<IvaDiferenteCeroReporte>();
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenciado = new ArrayList<IvaDiferenteCeroReporte>();
        BigDecimal totalIva = new BigDecimal(0.0);
        BigDecimal totalIva0 = new BigDecimal(0.0);
        BigDecimal totalExentoIVA = new BigDecimal(0.0);
        BigDecimal totalICE = new BigDecimal(0.0);
        BigDecimal totalIRBPNR = new BigDecimal(0.0);
        BigDecimal totalSinImpuesto = new BigDecimal(0.0);
        TotalComprobante tc = new TotalComprobante();
        for (Factura.InfoFactura.TotalConImpuestos.TotalImpuesto ti : infoFactura.getTotalConImpuestos().getTotalImpuesto()) {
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
        tc.setIvaDistintoCero(ivaDiferenteCero);
        tc.setIvaDiferenciado(ivaDiferenciado);
        tc.setSubtotal0(totalIva0);
        tc.setTotalIce(totalICE);
        tc.setSubtotal(totalIva0.add(totalIva).add(totalSinImpuesto).add(totalExentoIVA));
        tc.setSubtotalExentoIVA(totalExentoIVA);
        tc.setTotalIRBPNR(totalIRBPNR);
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

