/*
 * Decompiled with CFR 0.152.
 */
package ec.gob.sri.comprobantes.modelo.reportes;

import ec.gob.sri.comprobantes.modelo.notacredito.NotaCredito;
import ec.gob.sri.comprobantes.modelo.notacredito.TotalConImpuestos;
import ec.gob.sri.comprobantes.modelo.reportes.DetallesAdicionalesReporte;
import ec.gob.sri.comprobantes.modelo.reportes.InformacionAdicional;
import ec.gob.sri.comprobantes.modelo.reportes.IvaDiferenteCeroReporte;
import ec.gob.sri.comprobantes.modelo.reportes.TotalComprobante;
import ec.gob.sri.comprobantes.modelo.reportes.TotalesComprobante;
import ec.gob.sri.comprobantes.util.TipoImpuestoEnum;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.comprobantes.util.TipoImpuestoIvaEnum;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class NotaCreditoReporte {
    private final SriCatalogService catalog;
    private NotaCredito notaCredito;
    private List<DetallesAdicionalesReporte> detallesAdiciones;
    private List<InformacionAdicional> infoAdicional;
    private List<TotalesComprobante> totalesComprobante;

    public NotaCreditoReporte(NotaCredito notaCredito, SriCatalogService catalog) {
        this.notaCredito = notaCredito;
        this.catalog = catalog;
    }

    public NotaCredito getNotaCredito() {
        return this.notaCredito;
    }

    public void setNotaCredito(NotaCredito notaCredito) {
        this.notaCredito = notaCredito;
    }

    public List<DetallesAdicionalesReporte> getDetallesAdiciones() {
        this.detallesAdiciones = new ArrayList<DetallesAdicionalesReporte>();
        for (NotaCredito.Detalles.Detalle det : this.getNotaCredito().getDetalles().getDetalle()) {
            DetallesAdicionalesReporte detAd = new DetallesAdicionalesReporte();
            detAd.setCodigoPrincipal(det.getCodigoInterno());
            detAd.setCodigoAuxiliar(det.getCodigoAdicional());
            detAd.setDescripcion(det.getDescripcion());
            detAd.setCantidad(det.getCantidad().toPlainString());
            detAd.setPrecioTotalSinImpuesto(det.getPrecioTotalSinImpuesto().toString());
            detAd.setPrecioUnitario(det.getPrecioUnitario());
            detAd.setDescuento(det.getDescuento().toString());
            int i = 0;
            if (det.getDetallesAdicionales() != null && det.getDetallesAdicionales().getDetAdicional() != null) {
                for (NotaCredito.Detalles.Detalle.DetallesAdicionales.DetAdicional detAdicional : det.getDetallesAdicionales().getDetAdicional()) {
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
            detAd.setTotalesComprobante(this.getTotalesComprobante());
            this.detallesAdiciones.add(detAd);
        }
        return this.detallesAdiciones;
    }

    public void setDetallesAdiciones(List<DetallesAdicionalesReporte> detallesAdiciones) {
        this.detallesAdiciones = detallesAdiciones;
    }

    public List<InformacionAdicional> getInfoAdicional() {
        if (this.notaCredito.getInfoAdicional() != null) {
            this.infoAdicional = new ArrayList<InformacionAdicional>();
            if (this.notaCredito.getInfoAdicional().getCampoAdicional() != null && !this.notaCredito.getInfoAdicional().getCampoAdicional().isEmpty()) {
                for (NotaCredito.InfoAdicional.CampoAdicional ca : this.notaCredito.getInfoAdicional().getCampoAdicional()) {
                    this.infoAdicional.add(new InformacionAdicional(ca.getValue(), ca.getNombre()));
                }
            }
        }
        return this.infoAdicional;
    }

    public void setInfoAdicional(List<InformacionAdicional> infoAdicional) {
        this.infoAdicional = infoAdicional;
    }

    public List<TotalesComprobante> getTotalesComprobante() {
        this.totalesComprobante = new ArrayList<TotalesComprobante>();
        BigDecimal importeTotal = BigDecimal.ZERO.setScale(2);
        TotalComprobante tc = this.getTotalesNC(this.notaCredito.getInfoNotaCredito());
        BigDecimal compensaciones = BigDecimal.ZERO.setScale(2);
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
        this.totalesComprobante.add(new TotalesComprobante("SUBTOTAL SIN IMPUESTOS", this.notaCredito.getInfoNotaCredito().getTotalSinImpuestos(), false));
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
        if (this.notaCredito.getInfoNotaCredito().getCompensaciones() != null) {
            for (NotaCredito.InfoNotaCredito.compensacion.detalleCompensaciones compensacion2 : this.notaCredito.getInfoNotaCredito().getCompensaciones().getCompensaciones()) {
                compensaciones = compensaciones.add(compensacion2.getValor());
            }
            importeTotal = this.notaCredito.getInfoNotaCredito().getValorModificacion().add(compensaciones);
        }
        if (!compensaciones.equals(BigDecimal.ZERO.setScale(2))) {
            this.totalesComprobante.add(new TotalesComprobante("VALOR TOTAL", importeTotal, false));
            for (NotaCredito.InfoNotaCredito.compensacion.detalleCompensaciones compensacion2 : this.notaCredito.getInfoNotaCredito().getCompensaciones().getCompensaciones()) {
                if (compensacion2.getValor().equals(BigDecimal.ZERO.setScale(2))) continue;
                String detalleCompensacion = catalog.descripcionCompensacion(compensacion2.getCodigo())
                        .orElse("Compensación " + compensacion2.getCodigo());
                this.totalesComprobante.add(new TotalesComprobante("(-) " + detalleCompensacion, compensacion2.getValor(), true));
            }
            this.totalesComprobante.add(new TotalesComprobante("VALOR A PAGAR", this.notaCredito.getInfoNotaCredito().getValorModificacion(), false));
        } else {
            this.totalesComprobante.add(new TotalesComprobante("VALOR TOTAL", this.notaCredito.getInfoNotaCredito().getValorModificacion(), false));
        }
        return this.totalesComprobante;
    }

    private TotalComprobante getTotalesNC(NotaCredito.InfoNotaCredito infoNc) {
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenciado = new ArrayList<IvaDiferenteCeroReporte>();
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenteCero = new ArrayList<IvaDiferenteCeroReporte>();
        BigDecimal totalIva = new BigDecimal(0.0);
        BigDecimal totalIva0 = new BigDecimal(0.0);
        BigDecimal totalExentoIVA = new BigDecimal(0.0);
        BigDecimal totalICE = new BigDecimal(0.0);
        BigDecimal totalSinImpuesto = new BigDecimal(0.0);
        BigDecimal totalIRBPNR = new BigDecimal(0.0);
        TotalComprobante tc = new TotalComprobante();
        for (TotalConImpuestos.TotalImpuesto ti : infoNc.getTotalConImpuestos().getTotalImpuesto()) {
            Integer cod = new Integer(ti.getCodigo());
            if (TipoImpuestoEnum.IVA.getCode() == cod.intValue() && ti.getValor().doubleValue() > 0.0) {
                IvaDiferenteCeroReporte iva;
                String tarifaEtiqueta = catalog.ivaPorcentajeEtiqueta(ti.getCodigoPorcentaje(), null);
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
        tc.setSubtotal(totalIva0.add(totalIva).add(totalExentoIVA).add(totalSinImpuesto));
        tc.setSubtotalExentoIVA(totalExentoIVA);
        tc.setTotalIRBPNR(totalIRBPNR);
        tc.setSubtotalNoSujetoIva(totalSinImpuesto);
        return tc;
    }

}

