/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.sf.jasperreports.engine.JRDataSource
 *  net.sf.jasperreports.engine.JRException
 *  net.sf.jasperreports.engine.JasperFillManager
 *  net.sf.jasperreports.engine.JasperPrint
 *  net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
 *  net.sf.jasperreports.view.JRSaveContributor
 *  net.sf.jasperreports.view.save.JRPdfSaveContributor
 */
package ec.gob.sri.comprobantes.util.reportes;

import ec.gob.sri.comprobantes.modelo.InfoTributaria;
import ec.gob.sri.comprobantes.modelo.factura.Factura;
import ec.gob.sri.comprobantes.modelo.factura.Impuesto;
import ec.gob.sri.comprobantes.modelo.liquidacion.LiquidacionCompra;
import ec.gob.sri.comprobantes.modelo.guia.GuiaRemision;
import ec.gob.sri.comprobantes.modelo.notacredito.NotaCredito;
import ec.gob.sri.comprobantes.modelo.notacredito.TotalConImpuestos;
import ec.gob.sri.comprobantes.modelo.notadebito.NotaDebito;
import ec.gob.sri.comprobantes.modelo.rentencion.ComprobanteRetencion;
import ec.gob.sri.comprobantes.modelo.reportes.ComprobanteRetencionReporte;
import ec.gob.sri.comprobantes.modelo.reportes.DetallesAdicionalesReporte;
import ec.gob.sri.comprobantes.modelo.reportes.FacturaReporte;
import ec.gob.sri.comprobantes.modelo.reportes.LiquidacionCompraReporte;
import ec.gob.sri.comprobantes.modelo.reportes.GuiaRemisionReporte;
import ec.gob.sri.comprobantes.modelo.reportes.InformacionAdicional;
import ec.gob.sri.comprobantes.modelo.reportes.IvaDiferenteCeroReporte;
import ec.gob.sri.comprobantes.modelo.reportes.NotaCreditoReporte;
import ec.gob.sri.comprobantes.modelo.reportes.NotaDebitoReporte;
import ec.gob.sri.comprobantes.modelo.reportes.TotalComprobante;
import ec.gob.sri.comprobantes.util.StringUtil;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.comprobantes.util.TipoAmbienteEnum;
import ec.gob.sri.comprobantes.util.TipoEmisionEnum;
import ec.gob.sri.comprobantes.util.TipoImpuestoEnum;
import ec.gob.sri.comprobantes.util.TipoImpuestoIvaEnum;
import ec.gob.sri.facturacion.infrastructure.ride.RideImageStreams;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.stereotype.Component;

@Component
public class ReporteUtil {

    private final SriCatalogService sriCatalogService;

    public ReporteUtil(SriCatalogService sriCatalogService) {
        this.sriCatalogService = sriCatalogService;
    }
    private static final String DIR_SUCURSAL = "DIR_SUCURSAL";
    private static final String CONT_ESPECIAL = "CONT_ESPECIAL";
    private static final String LLEVA_CONTABILIDAD = "LLEVA_CONTABILIDAD";
    String tarifaIva;

    private static volatile Path reportsRoot = Paths.get(System.getProperty("java.io.tmpdir")).resolve("ride-unset");

    /**
     * Directorio absoluto con .jasper y subinformes (preparado por {@code RideReportWorkspace}).
     */
    public static void setReportsRoot(Path root) {
        reportsRoot = root;
    }

    private static String subreportDirectoryParameter() {
        return reportsRoot.toAbsolutePath().toString().replace('\\', '/') + "/";
    }

    private InputStream openCompiledReport(String jasperFileName) throws IOException {
        return Files.newInputStream(reportsRoot.resolve(jasperFileName));
    }

    public static byte[] toPdfBytes(JasperPrint print) throws JRException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JasperExportManager.exportReportToPdfStream(print, out);
        return out.toByteArray();
    }

    public JasperPrint llenarFactura(String jasperFileName, FacturaReporte fact, String numAut, String fechaAut)
            throws JRException, IOException {
        try (InputStream is = openCompiledReport(jasperFileName)) {
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(fact.getDetallesAdiciones());
            return JasperFillManager.fillReport(is,
                    obtenerMapaParametrosReportes(
                            obtenerParametrosInfoTriobutaria(fact.getFactura().getInfoTributaria(), numAut, fechaAut),
                            obtenerInfoFactura(fact.getFactura().getInfoFactura(), fact)),
                    dataSource);
        }
    }

    public JasperPrint llenarLiquidacionCompra(String jasperFileName, LiquidacionCompraReporte rep, String numAut, String fechaAut)
            throws JRException, IOException {
        try (InputStream is = openCompiledReport(jasperFileName)) {
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rep.getDetallesAdiciones());
            return JasperFillManager.fillReport(is,
                    obtenerMapaParametrosReportes(
                            obtenerParametrosInfoTriobutaria(rep.getLiquidacionCompra().getInfoTributaria(), numAut, fechaAut),
                            obtenerInfoLiquidacionCompra(rep)),
                    dataSource);
        }
    }

    public JasperPrint llenarNotaDebito(String jasperFileName, NotaDebitoReporte rep, String numAut, String fechaAut)
            throws JRException, IOException {
        try (InputStream is = openCompiledReport(jasperFileName)) {
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rep.getDetallesAdiciones());
            return JasperFillManager.fillReport(is,
                    obtenerMapaParametrosReportes(
                            obtenerParametrosInfoTriobutaria(rep.getNotaDebito().getInfoTributaria(), numAut, fechaAut),
                            obtenerInfoND(rep.getNotaDebito().getInfoNotaDebito())),
                    dataSource);
        }
    }

    public JasperPrint llenarNotaCredito(String jasperFileName, NotaCreditoReporte rep, String numAut, String fechaAut)
            throws JRException, IOException {
        try (InputStream is = openCompiledReport(jasperFileName)) {
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rep.getDetallesAdiciones());
            return JasperFillManager.fillReport(is,
                    obtenerMapaParametrosReportes(
                            obtenerParametrosInfoTriobutaria(rep.getNotaCredito().getInfoTributaria(), numAut, fechaAut),
                            obtenerInfoNC(rep.getNotaCredito().getInfoNotaCredito(), rep)),
                    dataSource);
        }
    }

    public JasperPrint llenarGuiaRemision(String jasperFileName, GuiaRemisionReporte rep, String numAut, String fechaAut, GuiaRemision guiaRemision)
            throws JRException, IOException {
        try (InputStream is = openCompiledReport(jasperFileName)) {
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rep.getGuiaRemisionList());
            return JasperFillManager.fillReport(is,
                    obtenerMapaParametrosReportes(
                            obtenerParametrosInfoTriobutaria(rep.getGuiaRemision().getInfoTributaria(), numAut, fechaAut),
                            obtenerInfoGR(rep.getGuiaRemision().getInfoGuiaRemision(), guiaRemision)),
                    dataSource);
        }
    }

    public JasperPrint llenarRetencion(String jasperFileName, ComprobanteRetencionReporte rep, String numAut, String fechaAut)
            throws JRException, IOException {
        try (InputStream is = openCompiledReport(jasperFileName)) {
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rep.getDetallesAdiciones());
            return JasperFillManager.fillReport(is,
                    obtenerMapaParametrosReportes(
                            obtenerParametrosInfoTriobutaria(rep.getComprobanteRetencion().getInfoTributaria(), numAut, fechaAut),
                            obtenerInfoCompRetencion(rep.getComprobanteRetencion().getInfoCompRetencion())),
                    dataSource);
        }
    }

    private Map<String, Object> obtenerMapaParametrosReportes(Map<String, Object> mapa1, Map<String, Object> mapa2) {
        mapa1.putAll(mapa2);
        return mapa1;
    }

    private Map<String, Object> obtenerParametrosInfoTriobutaria(InfoTributaria infoTributaria, String numAut, String fechaAut) {
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put("RUC", infoTributaria.getRuc());
        param.put("CLAVE_ACC", infoTributaria.getClaveAcceso());
        param.put("RAZON_SOCIAL", infoTributaria.getRazonSocial());
        param.put("DIR_MATRIZ", infoTributaria.getDirMatriz());
        InputStream logoStream = classpathRideImage("/ride/images/logo.jpeg");
        if (logoStream == null) {
            logoStream = RideImageStreams.defaultLogoOrMarcaAgua();
        }
        param.put("LOGO", logoStream);
        String sub = subreportDirectoryParameter();
        param.put("SUBREPORT_DIR", sub);
        param.put("SUBREPORT_PAGOS", sub);
        param.put("SUBREPORT_TOTALES", sub);
        param.put("TIPO_EMISION", this.obtenerTipoEmision(infoTributaria));
        param.put("NUM_AUT", numAut);
        param.put("FECHA_AUT", fechaAut);
        param.put("MARCA_AGUA", this.obtenerMarcaAgua(infoTributaria.getAmbiente()));
        param.put("NUM_FACT", infoTributaria.getEstab() + "-" + infoTributaria.getPtoEmi() + "-" + infoTributaria.getSecuencial());
        param.put("AMBIENTE", this.obtenerAmbiente(infoTributaria));
        param.put("NOM_COMERCIAL", infoTributaria.getNombreComercial());
        param.put("REGIMEN_RIMPE", infoTributaria.getContribuyenteRimpe());
        param.put("AGENTE_RETENCION", infoTributaria.getAgenteRetencion());
        return param;
    }

    private String obtenerAmbiente(InfoTributaria infoTributaria) {
        if (infoTributaria.getAmbiente().equals("2")) {
            return TipoAmbienteEnum.PRODUCCION.toString();
        }
        return TipoAmbienteEnum.PRUEBAS.toString();
    }

    private String obtenerTipoEmision(InfoTributaria infoTributaria) {
        if (infoTributaria.getTipoEmision().equals("2")) {
            return TipoEmisionEnum.PREAUTORIZADA.getCode();
        }
        if (infoTributaria.getTipoEmision().equals("1")) {
            return TipoEmisionEnum.NORMAL.getCode();
        }
        return null;
    }

    private static InputStream classpathRideImage(String classpathLocation) {
        InputStream in = ReporteUtil.class.getResourceAsStream(classpathLocation);
        if (in == null) {
            return null;
        }
        return new BufferedInputStream(in);
    }

    private InputStream obtenerMarcaAgua(String ambiente) {
        try {
            InputStream in;
            if (ambiente.equals(TipoAmbienteEnum.PRODUCCION.getCode())) {
                in = classpathRideImage("/ride/images/produccion.jpeg");
            } else {
                in = classpathRideImage("/ride/images/pruebas.jpeg");
            }
            if (in != null) {
                return in;
            }
        } catch (Exception fe) {
            Logger.getLogger(ReporteUtil.class.getName()).log(Level.SEVERE, null, fe);
        }
        return RideImageStreams.defaultLogoOrMarcaAgua();
    }

    private BigDecimal obtenerTotalSinSubsidio(FacturaReporte fact) {
        BigDecimal totalSinSubsidio = BigDecimal.ZERO;
        BigDecimal ivaDistintoCero = BigDecimal.ZERO;
        double ibpnr = 0.0;
        List<Factura.Detalles.Detalle> detalles = fact.getFactura().getDetalles().getDetalle();
        for (int i = 0; i < detalles.size(); ++i) {
            BigDecimal sinSubsidio = BigDecimal.ZERO.setScale(2, RoundingMode.UP);
            if (detalles.get(i).getPrecioSinSubsidio() != null) {
                sinSubsidio = BigDecimal.valueOf(Double.valueOf(detalles.get(i).getPrecioSinSubsidio().toString()));
            }
            BigDecimal cantidad = BigDecimal.valueOf(Double.valueOf(detalles.get(i).getCantidad().toString()));
            if (Double.valueOf(sinSubsidio.toString()) <= 0.0) {
                sinSubsidio = BigDecimal.valueOf(Double.valueOf(detalles.get(i).getPrecioUnitario().toString()));
            }
            List<Impuesto> impuesto = detalles.get(i).getImpuestos().getImpuesto();
            double tarfia = 0.0;
            for (int c = 0; c < impuesto.size(); ++c) {
                if (impuesto.get(c).getCodigo().equals(String.valueOf(TipoImpuestoEnum.IVA.getCode())) && !impuesto.get(c).getTarifa().equals(BigDecimal.ZERO) && (tarfia = Double.valueOf(impuesto.get(c).getTarifa().toString()).doubleValue()) > 0.0) {
                    tarfia = tarfia / 100.0 + 1.0;
                    ivaDistintoCero = ivaDistintoCero.add(sinSubsidio.multiply(cantidad)).multiply(BigDecimal.valueOf(tarfia));
                }
                if (!impuesto.get(c).getCodigo().equals(String.valueOf(TipoImpuestoEnum.IRBPNR.getCode())) || impuesto.get(c).getTarifa().equals(BigDecimal.ZERO)) continue;
                ibpnr += Double.valueOf(impuesto.get(c).getValor().toString()).doubleValue();
            }
        }
        totalSinSubsidio = totalSinSubsidio.add(ivaDistintoCero);
        BigDecimal totalSinDescuentos = fact.getFactura().getInfoFactura().getTotalDescuento();
        BigDecimal valorPropina = fact.getFactura().getInfoFactura().getPropina();
        BigDecimal totalSubsidio = BigDecimal.ZERO;
        if (Double.valueOf(totalSinSubsidio.toString()) > 0.0) {
            totalSinSubsidio = totalSinSubsidio.add(totalSinDescuentos.negate()).setScale(2, RoundingMode.HALF_UP);
            totalSinSubsidio = totalSinSubsidio.add(BigDecimal.valueOf(ibpnr));
            totalSinSubsidio = totalSinSubsidio.add(valorPropina);
        }
        return totalSinSubsidio.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal obtenerTotalSinDescuento(FacturaReporte fact) {
        BigDecimal totalConSubsidio = BigDecimal.ZERO;
        BigDecimal ivaDistintoCero = BigDecimal.ZERO;
        BigDecimal iva0 = BigDecimal.ZERO;
        double iva = 0.0;
        List<Factura.Detalles.Detalle> detalles = fact.getFactura().getDetalles().getDetalle();
        for (int i = 0; i < detalles.size(); ++i) {
            BigDecimal sinSubsidio = BigDecimal.valueOf(Double.valueOf(detalles.get(i).getPrecioUnitario().toString()));
            BigDecimal cantidad = BigDecimal.valueOf(Double.valueOf(detalles.get(i).getCantidad().toString()));
            List<Impuesto> impuesto = detalles.get(i).getImpuestos().getImpuesto();
            double iva1 = 0.0;
            for (int c = 0; c < impuesto.size(); ++c) {
                if (!impuesto.get(c).getCodigo().equals(String.valueOf(TipoImpuestoEnum.IVA.getCode())) || impuesto.get(c).getTarifa().equals(BigDecimal.ZERO)) continue;
                iva = Double.valueOf(impuesto.get(c).getTarifa().toString());
                iva1 = Double.valueOf(impuesto.get(c).getTarifa().toString());
            }
            if (iva1 > 0.0) {
                ivaDistintoCero = ivaDistintoCero.add(sinSubsidio.multiply(cantidad));
                continue;
            }
            iva0 = iva0.add(sinSubsidio.multiply(cantidad));
        }
        if (iva > 0.0) {
            iva = iva / 100.0 + 1.0;
            ivaDistintoCero = ivaDistintoCero.multiply(BigDecimal.valueOf(iva));
        }
        totalConSubsidio = totalConSubsidio.add(ivaDistintoCero).add(iva0);
        return totalConSubsidio.setScale(2, RoundingMode.HALF_UP);
    }

    private Map<String, Object> obtenerInfoLiquidacionCompra(LiquidacionCompraReporte rep) {
        LiquidacionCompra lc = rep.getLiquidacionCompra();
        LiquidacionCompra.InfoLiquidacionCompra info = lc.getInfoLiquidacionCompra();
        HashMap<String, Object> param = new HashMap<>();
        param.put(DIR_SUCURSAL, info.getDirEstablecimiento());
        param.put(CONT_ESPECIAL, info.getContribuyenteEspecial());
        param.put(LLEVA_CONTABILIDAD, info.getObligadoContabilidad());
        param.put("RS_COMPRADOR", info.getRazonSocialProveedor());
        param.put("RUC_COMPRADOR", info.getIdentificacionProveedor());
        param.put("DIRECCION_CLIENTE", info.getDireccionProveedor());
        param.put("FECHA_EMISION", info.getFechaEmision());
        param.put("GUIA", "");
        BigDecimal totalSinSubsidio = BigDecimal.ZERO;
        BigDecimal totalSinDescuento = BigDecimal.ZERO;
        BigDecimal totalSubsidio = BigDecimal.ZERO;
        if (liquidacionTienePrecioSinSubsidioEnAlgunDetalle(lc)) {
            totalSinSubsidio = obtenerTotalSinSubsidioLiquidacion(rep);
            totalSinDescuento = obtenerTotalSinDescuentoLiquidacion(rep);
            totalSubsidio = totalSinSubsidio.subtract(totalSinDescuento).setScale(2, RoundingMode.UP);
            TotalComprobante tc = rep.totalesImpuestosCabecera();
            if (tc.getTotalIRBPNR().doubleValue() < 0.0) {
                totalSinSubsidio = totalSinSubsidio.add(tc.getTotalIRBPNR());
            }
        }
        param.put("TOTAL_SIN_SUBSIDIO", totalSinSubsidio.setScale(2, RoundingMode.UP));
        param.put("AHORRO_POR_SUBSIDIO", totalSubsidio.setScale(2, RoundingMode.UP));
        param.put("NEGOCIABLE", Boolean.FALSE);
        return param;
    }

    private boolean liquidacionTienePrecioSinSubsidioEnAlgunDetalle(LiquidacionCompra lc) {
        for (LiquidacionCompra.Detalles.Detalle det : lc.getDetalles().getDetalle()) {
            if (det.getPrecioSinSubsidio() != null) {
                return true;
            }
        }
        return false;
    }

    private BigDecimal obtenerTotalSinSubsidioLiquidacion(LiquidacionCompraReporte rep) {
        BigDecimal totalSinSubsidio = BigDecimal.ZERO;
        BigDecimal ivaDistintoCero = BigDecimal.ZERO;
        double ibpnr = 0.0;
        List<LiquidacionCompra.Detalles.Detalle> detalles = rep.getLiquidacionCompra().getDetalles().getDetalle();
        for (int i = 0; i < detalles.size(); ++i) {
            BigDecimal sinSubsidio = BigDecimal.ZERO.setScale(2, RoundingMode.UP);
            if (detalles.get(i).getPrecioSinSubsidio() != null) {
                sinSubsidio = BigDecimal.valueOf(Double.parseDouble(detalles.get(i).getPrecioSinSubsidio().toString()));
            }
            BigDecimal cantidad = BigDecimal.valueOf(Double.parseDouble(detalles.get(i).getCantidad().toString()));
            if (Double.parseDouble(sinSubsidio.toString()) <= 0.0) {
                sinSubsidio = BigDecimal.valueOf(Double.parseDouble(detalles.get(i).getPrecioUnitario().toString()));
            }
            List<Impuesto> impuesto = detalles.get(i).getImpuestos().getImpuesto();
            double tarfia = 0.0;
            for (int c = 0; c < impuesto.size(); ++c) {
                if (impuesto.get(c).getCodigo().equals(String.valueOf(TipoImpuestoEnum.IVA.getCode()))
                        && !impuesto.get(c).getTarifa().equals(BigDecimal.ZERO)
                        && (tarfia = Double.parseDouble(impuesto.get(c).getTarifa().toString())) > 0.0) {
                    tarfia = tarfia / 100.0 + 1.0;
                    ivaDistintoCero = ivaDistintoCero.add(sinSubsidio.multiply(cantidad)).multiply(BigDecimal.valueOf(tarfia));
                }
                if (!impuesto.get(c).getCodigo().equals(String.valueOf(TipoImpuestoEnum.IRBPNR.getCode()))
                        || impuesto.get(c).getTarifa().equals(BigDecimal.ZERO)) {
                    continue;
                }
                ibpnr += Double.parseDouble(impuesto.get(c).getValor().toString());
            }
        }
        totalSinSubsidio = totalSinSubsidio.add(ivaDistintoCero);
        BigDecimal totalSinDescuentos = rep.getLiquidacionCompra().getInfoLiquidacionCompra().getTotalDescuento();
        if (Double.parseDouble(totalSinSubsidio.toString()) > 0.0) {
            totalSinSubsidio = totalSinSubsidio.add(totalSinDescuentos.negate()).setScale(2, RoundingMode.HALF_UP);
            totalSinSubsidio = totalSinSubsidio.add(BigDecimal.valueOf(ibpnr));
        }
        return totalSinSubsidio.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal obtenerTotalSinDescuentoLiquidacion(LiquidacionCompraReporte rep) {
        BigDecimal totalConSubsidio = BigDecimal.ZERO;
        BigDecimal ivaDistintoCero = BigDecimal.ZERO;
        BigDecimal iva0 = BigDecimal.ZERO;
        double iva = 0.0;
        List<LiquidacionCompra.Detalles.Detalle> detalles = rep.getLiquidacionCompra().getDetalles().getDetalle();
        for (int i = 0; i < detalles.size(); ++i) {
            BigDecimal sinSubsidio = BigDecimal.valueOf(Double.parseDouble(detalles.get(i).getPrecioUnitario().toString()));
            BigDecimal cantidad = BigDecimal.valueOf(Double.parseDouble(detalles.get(i).getCantidad().toString()));
            List<Impuesto> impuesto = detalles.get(i).getImpuestos().getImpuesto();
            double iva1 = 0.0;
            for (int c = 0; c < impuesto.size(); ++c) {
                if (!impuesto.get(c).getCodigo().equals(String.valueOf(TipoImpuestoEnum.IVA.getCode()))
                        || impuesto.get(c).getTarifa().equals(BigDecimal.ZERO)) {
                    continue;
                }
                iva = Double.parseDouble(impuesto.get(c).getTarifa().toString());
                iva1 = Double.parseDouble(impuesto.get(c).getTarifa().toString());
            }
            if (iva1 > 0.0) {
                ivaDistintoCero = ivaDistintoCero.add(sinSubsidio.multiply(cantidad));
                continue;
            }
            iva0 = iva0.add(sinSubsidio.multiply(cantidad));
        }
        if (iva > 0.0) {
            iva = iva / 100.0 + 1.0;
            ivaDistintoCero = ivaDistintoCero.multiply(BigDecimal.valueOf(iva));
        }
        totalConSubsidio = totalConSubsidio.add(ivaDistintoCero).add(iva0);
        return totalConSubsidio.setScale(2, RoundingMode.HALF_UP);
    }

    private Map<String, Object> obtenerInfoFactura(Factura.InfoFactura infoFactura, FacturaReporte fact) {
        BigDecimal TotalSinSubsidio = BigDecimal.ZERO;
        BigDecimal TotalSinDescuento = BigDecimal.ZERO;
        BigDecimal TotalSubsidio = BigDecimal.ZERO;
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put(DIR_SUCURSAL, infoFactura.getDirEstablecimiento());
        param.put(CONT_ESPECIAL, infoFactura.getContribuyenteEspecial());
        param.put(LLEVA_CONTABILIDAD, infoFactura.getObligadoContabilidad());
        param.put("RS_COMPRADOR", infoFactura.getRazonSocialComprador());
        param.put("RUC_COMPRADOR", infoFactura.getIdentificacionComprador());
        param.put("DIRECCION_CLIENTE", infoFactura.getIDireccionComprador());
        param.put("FECHA_EMISION", infoFactura.getFechaEmision());
        param.put("GUIA", infoFactura.getGuiaRemision());
        TotalComprobante tc = this.getTotales(infoFactura);
        if (infoFactura.getTotalSubsidio() != null) {
            TotalSinSubsidio = this.obtenerTotalSinSubsidio(fact);
            TotalSinDescuento = this.obtenerTotalSinDescuento(fact);
            TotalSubsidio = TotalSinSubsidio.subtract(TotalSinDescuento).setScale(2, RoundingMode.UP);
            if (Double.valueOf(tc.getTotalIRBPNR().toString()) < 0.0) {
                TotalSinSubsidio = TotalSinSubsidio.add(tc.getTotalIRBPNR());
            }
            if (infoFactura.getPropina() != null) {
                TotalSinSubsidio = TotalSinSubsidio.add(infoFactura.getPropina());
            }
        }
        param.put("TOTAL_SIN_SUBSIDIO", TotalSinSubsidio.setScale(2, RoundingMode.UP));
        param.put("AHORRO_POR_SUBSIDIO", TotalSubsidio.setScale(2, RoundingMode.UP));
        return param;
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

    private TotalComprobante getTotales(Factura.InfoFactura infoFactura) {
        ArrayList<IvaDiferenteCeroReporte> ivaDiferenteCero = new ArrayList<IvaDiferenteCeroReporte>();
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
                String tarifaEtiqueta = sriCatalogService.ivaPorcentajeEtiqueta(ti.getCodigoPorcentaje(), ti.getTarifa());
                IvaDiferenteCeroReporte iva = new IvaDiferenteCeroReporte(ti.getBaseImponible(), tarifaEtiqueta, ti.getValor());
                ivaDiferenteCero.add(iva);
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
        tc.setSubtotal0(totalIva0);
        tc.setTotalIce(totalICE);
        tc.setSubtotal(totalIva0.add(totalIva));
        tc.setSubtotalExentoIVA(totalExentoIVA);
        tc.setTotalIRBPNR(totalIRBPNR);
        tc.setSubtotalNoSujetoIva(totalSinImpuesto);
        return tc;
    }

    private Map<String, Object> obtenerInfoNC(NotaCredito.InfoNotaCredito infoNC, NotaCreditoReporte nc) {
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put(DIR_SUCURSAL, infoNC.getDirEstablecimiento());
        param.put(CONT_ESPECIAL, infoNC.getContribuyenteEspecial());
        param.put(LLEVA_CONTABILIDAD, infoNC.getObligadoContabilidad());
        param.put("RS_COMPRADOR", infoNC.getRazonSocialComprador());
        param.put("RUC_COMPRADOR", infoNC.getIdentificacionComprador());
        param.put("FECHA_EMISION", infoNC.getFechaEmision());
        param.put("NUM_DOC_MODIFICADO", infoNC.getNumDocModificado());
        param.put("FECHA_EMISION_DOC_SUSTENTO", infoNC.getFechaEmisionDocSustento());
        param.put("DOC_MODIFICADO", StringUtil.obtenerDocumentoModificado(infoNC.getCodDocModificado()));
        param.put("TOTAL_DESCUENTO", this.obtenerTotalDescuento(nc));
        param.put("RAZON_MODIF", infoNC.getMotivo());
        String porcentajeIva = this.ObtieneIvaRideNC(nc.getNotaCredito().getInfoNotaCredito().getTotalConImpuestos());
        param.put("PORCENTAJE_IVA", porcentajeIva);
        return param;
    }

    private String ObtieneIvaRideNC(TotalConImpuestos impuestos) {
        for (TotalConImpuestos.TotalImpuesto impuesto : impuestos.getTotalImpuesto()) {
            Integer cod = new Integer(impuesto.getCodigo());
            if (TipoImpuestoEnum.IVA.getCode() != cod.intValue() || !(impuesto.getValor().doubleValue() > 0.0)) continue;
            String pct = sriCatalogService.ivaPorcentajeEtiqueta(impuesto.getCodigoPorcentaje(), null);
            return pct.isEmpty() ? "" : pct + "%";
        }
        return "";
    }

    private Map<String, Object> obtenerInfoGR(GuiaRemision.InfoGuiaRemision igr, GuiaRemision guiaRemision) {
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put(DIR_SUCURSAL, igr.getDirEstablecimiento());
        param.put(CONT_ESPECIAL, igr.getContribuyenteEspecial());
        param.put(LLEVA_CONTABILIDAD, igr.getObligadoContabilidad());
        param.put("FECHA_INI_TRANSPORTE", igr.getFechaIniTransporte());
        param.put("FECHA_FIN_TRANSPORTE", igr.getFechaFinTransporte());
        param.put("RUC_TRANSPORTISTA", igr.getRucTransportista());
        param.put("RS_TRANSPORTISTA", igr.getRazonSocialTransportista());
        param.put("PLACA", igr.getPlaca());
        param.put("PUNTO_PARTIDA", igr.getDirPartida());
        param.put("INFO_ADICIONAL", this.getInfoAdicional(guiaRemision));
        return param;
    }

    public List<InformacionAdicional> getInfoAdicional(GuiaRemision guiaRemision) {
        ArrayList<InformacionAdicional> infoAdicional = new ArrayList<InformacionAdicional>();
        if (guiaRemision.getInfoAdicional() != null) {
            for (GuiaRemision.InfoAdicional.CampoAdicional ca : guiaRemision.getInfoAdicional().getCampoAdicional()) {
                infoAdicional.add(new InformacionAdicional(ca.getValue(), ca.getNombre()));
            }
        }
        if (infoAdicional != null && !infoAdicional.isEmpty()) {
            return infoAdicional;
        }
        return null;
    }

    private String obtenerTotalDescuento(NotaCreditoReporte nc) {
        BigDecimal descuento = new BigDecimal(0);
        for (DetallesAdicionalesReporte detalle : nc.getDetallesAdiciones()) {
            descuento = descuento.add(new BigDecimal(detalle.getDescuento()));
        }
        return descuento.toString();
    }

    private Map<String, Object> obtenerInfoND(NotaDebito.InfoNotaDebito notaDebito) {
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put(DIR_SUCURSAL, notaDebito.getDirEstablecimiento());
        param.put(CONT_ESPECIAL, notaDebito.getContribuyenteEspecial());
        param.put(LLEVA_CONTABILIDAD, notaDebito.getObligadoContabilidad());
        param.put("RS_COMPRADOR", notaDebito.getRazonSocialComprador());
        param.put("RUC_COMPRADOR", notaDebito.getIdentificacionComprador());
        param.put("FECHA_EMISION", notaDebito.getFechaEmision());
        param.put("NUM_DOC_MODIFICADO", notaDebito.getNumDocModificado());
        param.put("FECHA_EMISION_DOC_SUSTENTO", notaDebito.getFechaEmisionDocSustento());
        param.put("DOC_MODIFICADO", StringUtil.obtenerDocumentoModificado(notaDebito.getCodDocModificado()));
        return param;
    }

    private Map<String, Object> obtenerInfoCompRetencion(ComprobanteRetencion.InfoCompRetencion infoComp) {
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put(DIR_SUCURSAL, infoComp.getDirEstablecimiento());
        param.put("RS_COMPRADOR", infoComp.getRazonSocialSujetoRetenido());
        param.put("RUC_COMPRADOR", infoComp.getIdentificacionSujetoRetenido());
        param.put("FECHA_EMISION", infoComp.getFechaEmision());
        param.put(CONT_ESPECIAL, infoComp.getContribuyenteEspecial());
        param.put(LLEVA_CONTABILIDAD, infoComp.getObligadoContabilidad());
        param.put("EJERCICIO_FISCAL", infoComp.getPeriodoFiscal());
        return param;
    }

}

