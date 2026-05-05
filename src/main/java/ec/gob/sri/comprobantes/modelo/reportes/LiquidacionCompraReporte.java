package ec.gob.sri.comprobantes.modelo.reportes;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import ec.gob.sri.comprobantes.modelo.liquidacion.LiquidacionCompra;
import ec.gob.sri.comprobantes.util.TipoImpuestoEnum;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.comprobantes.util.TipoImpuestoIvaEnum;

public class LiquidacionCompraReporte {
    private final LiquidacionCompra liquidacionCompra;
    private final SriCatalogService catalog;
    private List<DetallesAdicionalesReporte> detallesAdiciones;
    private List<InformacionAdicional> infoAdicional;
    private List<FormasPago> formasPago;
    private List<TotalesComprobante> totalesComprobante;

    public LiquidacionCompraReporte(LiquidacionCompra liquidacionCompra, SriCatalogService catalog) {
        this.liquidacionCompra = liquidacionCompra;
        this.catalog = catalog;
    }

    public LiquidacionCompra getLiquidacionCompra() {
        return liquidacionCompra;
    }

    /**
     * Agregación de {@code totalConImpuestos} de la cabecera (IVA, ICE, IRBPNR, etc.), misma lógica que los totales del listado.
     */
    public TotalComprobante totalesImpuestosCabecera() {
        return getTotales(liquidacionCompra.getInfoLiquidacionCompra());
    }

    public List<DetallesAdicionalesReporte> getDetallesAdiciones() {
        detallesAdiciones = new ArrayList<>();
        for (LiquidacionCompra.Detalles.Detalle det : liquidacionCompra.getDetalles().getDetalle()) {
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
            if (det.getDetallesAdicionales() != null && det.getDetallesAdicionales().getDetAdicional() != null
                    && !det.getDetallesAdicionales().getDetAdicional().isEmpty()) {
                for (LiquidacionCompra.Detalles.Detalle.DetallesAdicionales.DetAdicional detAdicional
                        : det.getDetallesAdicionales().getDetAdicional()) {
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
            detAd.setInfoAdicional(getInfoAdicional());
            if (getFormasPago() != null) {
                detAd.setFormasPago(getFormasPago());
            }
            detAd.setTotalesComprobante(getTotalesComprobante());
            detallesAdiciones.add(detAd);
        }
        return detallesAdiciones;
    }

    public List<InformacionAdicional> getInfoAdicional() {
        if (liquidacionCompra.getInfoAdicional() != null) {
            infoAdicional = new ArrayList<>();
            if (liquidacionCompra.getInfoAdicional().getCampoAdicional() != null
                    && !liquidacionCompra.getInfoAdicional().getCampoAdicional().isEmpty()) {
                for (LiquidacionCompra.InfoAdicional.CampoAdicional ca
                        : liquidacionCompra.getInfoAdicional().getCampoAdicional()) {
                    infoAdicional.add(new InformacionAdicional(ca.getValue(), ca.getNombre()));
                }
            }
        }
        return infoAdicional;
    }

    public List<FormasPago> getFormasPago() {
        LiquidacionCompra.InfoLiquidacionCompra info = liquidacionCompra.getInfoLiquidacionCompra();
        if (info.getPagos() != null) {
            formasPago = new ArrayList<>();
            if (info.getPagos().getPago() != null && !info.getPagos().getPago().isEmpty()) {
                for (LiquidacionCompra.InfoLiquidacionCompra.Pagos.DetallePago pa : info.getPagos().getPago()) {
                    formasPago.add(new FormasPago(obtenerDetalleFormaPago(pa.getFormaPago()), pa.getTotal().setScale(2).toString()));
                }
            }
        }
        return formasPago;
    }

    private String obtenerDetalleFormaPago(String codigo) {
        return catalog.descripcionFormaPago(codigo).orElse(codigo != null ? codigo : "");
    }

    public List<TotalesComprobante> getTotalesComprobante() {
        totalesComprobante = new ArrayList<>();
        LiquidacionCompra.InfoLiquidacionCompra info = liquidacionCompra.getInfoLiquidacionCompra();
        TotalComprobante tc = getTotales(info);
        for (IvaDiferenteCeroReporte iva : tc.getIvaDistintoCero()) {
            if (iva.getSubtotal().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            totalesComprobante.add(new TotalesComprobante("SUBTOTAL " + iva.getTarifa() + "%", iva.getSubtotal(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDiferenciado()) {
            if (iva.getSubtotal().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            totalesComprobante.add(new TotalesComprobante("SUBTOTAL TARIFA ESPECIAL " + iva.getTarifa() + "%", iva.getSubtotal(), false));
        }
        if (tc.getSubtotal0().compareTo(BigDecimal.ZERO) > 0) {
            totalesComprobante.add(new TotalesComprobante("SUBTOTAL IVA 0%", tc.getSubtotal0(), false));
        }
        if (tc.getSubtotalNoSujetoIva().compareTo(BigDecimal.ZERO) > 0) {
            totalesComprobante.add(new TotalesComprobante("SUBTOTAL NO OBJETO IVA", tc.getSubtotalNoSujetoIva(), false));
        }
        if (tc.getSubtotalExentoIVA().compareTo(BigDecimal.ZERO) > 0) {
            totalesComprobante.add(new TotalesComprobante("SUBTOTAL EXENTO IVA", tc.getSubtotalExentoIVA(), false));
        }
        totalesComprobante.add(new TotalesComprobante("SUBTOTAL SIN IMPUESTOS", info.getTotalSinImpuestos(), false));
        if (info.getTotalDescuento().compareTo(BigDecimal.ZERO) > 0) {
            totalesComprobante.add(new TotalesComprobante("DESCUENTO", info.getTotalDescuento(), false));
        }
        if (tc.getTotalIce().compareTo(BigDecimal.ZERO) > 0) {
            totalesComprobante.add(new TotalesComprobante("ICE", tc.getTotalIce(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDistintoCero()) {
            if (iva.getValor().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            totalesComprobante.add(new TotalesComprobante("IVA " + iva.getTarifa() + "%", iva.getValor(), false));
        }
        for (IvaDiferenteCeroReporte iva : tc.getIvaDiferenciado()) {
            if (iva.getValor().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            totalesComprobante.add(new TotalesComprobante("IVA " + iva.getTarifa() + "%", iva.getValor(), false));
        }
        if (tc.getTotalIRBPNR().compareTo(BigDecimal.ZERO) > 0) {
            totalesComprobante.add(new TotalesComprobante("IRBPNR", tc.getTotalIRBPNR(), false));
        }
        totalesComprobante.add(new TotalesComprobante("VALOR TOTAL", info.getImporteTotal(), false));
        return totalesComprobante;
    }

    private TotalComprobante getTotales(LiquidacionCompra.InfoLiquidacionCompra info) {
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenteCero = new ArrayList<>();
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenciado = new ArrayList<>();
        BigDecimal totalIva = BigDecimal.ZERO;
        BigDecimal totalIva0 = BigDecimal.ZERO;
        BigDecimal totalExentoIVA = BigDecimal.ZERO;
        BigDecimal totalICE = BigDecimal.ZERO;
        BigDecimal totalIRBPNR = BigDecimal.ZERO;
        BigDecimal totalSinImpuesto = BigDecimal.ZERO;
        TotalComprobante tc = new TotalComprobante();
        for (LiquidacionCompra.InfoLiquidacionCompra.TotalConImpuestos.TotalImpuesto ti
                : info.getTotalConImpuestos().getTotalImpuesto()) {
            int cod = Integer.parseInt(ti.getCodigo());
            if (TipoImpuestoEnum.IVA.getCode() == cod && ti.getValor().doubleValue() > 0.0) {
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
            if (TipoImpuestoEnum.IVA.getCode() == cod && TipoImpuestoIvaEnum.IVA_VENTA_0.getCode().equals(ti.getCodigoPorcentaje())) {
                totalIva0 = totalIva0.add(ti.getBaseImponible());
            }
            if (TipoImpuestoEnum.IVA.getCode() == cod && TipoImpuestoIvaEnum.IVA_NO_OBJETO.getCode().equals(ti.getCodigoPorcentaje())) {
                totalSinImpuesto = totalSinImpuesto.add(ti.getBaseImponible());
            }
            if (TipoImpuestoEnum.IVA.getCode() == cod && TipoImpuestoIvaEnum.IVA_EXCENTO.getCode().equals(ti.getCodigoPorcentaje())) {
                totalExentoIVA = totalExentoIVA.add(ti.getBaseImponible());
            }
            if (TipoImpuestoEnum.ICE.getCode() == cod) {
                totalICE = totalICE.add(ti.getValor());
            }
            if (TipoImpuestoEnum.IRBPNR.getCode() == cod) {
                totalIRBPNR = totalIRBPNR.add(ti.getValor());
            }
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

    public Date deStringADate(String fecha) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        try {
            return formato.parse(fecha);
        } catch (ParseException ex) {
            return null;
        }
    }
}
