package ec.gob.sri.facturacion.application.service.ride;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import ec.gob.sri.comprobantes.modelo.factura.Factura;
import ec.gob.sri.comprobantes.modelo.liquidacion.LiquidacionCompra;
import ec.gob.sri.comprobantes.modelo.guia.GuiaRemision;
import ec.gob.sri.comprobantes.modelo.notacredito.NotaCredito;
import ec.gob.sri.comprobantes.modelo.notadebito.NotaDebito;
import ec.gob.sri.comprobantes.modelo.rentencion.ComprobanteRetencion;
import ec.gob.sri.comprobantes.modelo.reportes.ComprobanteRetencionReporte;
import ec.gob.sri.comprobantes.modelo.reportes.FacturaReporte;
import ec.gob.sri.comprobantes.modelo.reportes.LiquidacionCompraReporte;
import ec.gob.sri.comprobantes.modelo.reportes.GuiaRemisionReporte;
import ec.gob.sri.comprobantes.modelo.reportes.NotaCreditoReporte;
import ec.gob.sri.comprobantes.modelo.reportes.NotaDebitoReporte;
import ec.gob.sri.comprobantes.util.reportes.ReporteUtil;
import ec.gob.sri.comprobantes.util.xml.XML2Java;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteXmlEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.SriAutorizacionEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.SriAutorizacionRepository;
import ec.gob.sri.facturacion.infrastructure.ride.RideFechaAutorizacionParser;
import ec.gob.sri.facturacion.infrastructure.ride.RideReportWorkspace;
import net.sf.jasperreports.engine.JasperPrint;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RidePdfService {

    private static final DateTimeFormatter FECHA_FALLBACK =
            DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault());

    private final ComprobanteService comprobanteService;
    private final SriAutorizacionRepository autorizacionRepository;
    private final RideReportWorkspace rideReportWorkspace;
    private final ReporteUtil reporteUtil;
    private final SriCatalogService sriCatalogService;

    public RidePdfService(ComprobanteService comprobanteService,
                          SriAutorizacionRepository autorizacionRepository,
                          RideReportWorkspace rideReportWorkspace,
                          ReporteUtil reporteUtil,
                          SriCatalogService sriCatalogService) {
        this.comprobanteService = comprobanteService;
        this.autorizacionRepository = autorizacionRepository;
        this.rideReportWorkspace = rideReportWorkspace;
        this.reporteUtil = reporteUtil;
        this.sriCatalogService = sriCatalogService;
    }

    @Transactional(readOnly = true)
    public byte[] generarPdf(String claveAcceso) {
        rideReportWorkspace.getWorkspaceDirectory();
        ComprobanteEntity comprobante = comprobanteService.obtenerPorClave(claveAcceso);
        if (comprobante.getEstado() != EstadoComprobante.AUTORIZADO) {
            throw new BusinessException("Solo se puede generar el RIDE en PDF para comprobantes en estado AUTORIZADO.");
        }
        ComprobanteXmlEntity xmlEntity = comprobanteService.obtenerXml(comprobante);
        String xmlAutorizado = xmlEntity.getXmlAutorizado();
        if (xmlAutorizado == null || xmlAutorizado.isBlank()) {
            throw new BusinessException("No existe XML autorizado persistido para este comprobante.");
        }
        String xml = xmlAutorizado.trim();
        SriAutorizacionEntity ultima = autorizacionRepository
                .findTopByComprobanteOrderByFechaEventoDesc(comprobante)
                .orElseThrow(() -> new BusinessException("No hay registro de autorizacion SRI para este comprobante."));
        String numAut = ultima.getNumeroAutorizacion();
        if (numAut == null || numAut.isBlank()) {
            throw new BusinessException("No se encontro numero de autorizacion en el ultimo evento SRI.");
        }
        String fechaAut = RideFechaAutorizacionParser.extraerDesdeRespuestaSoap(ultima.getRespuestaSoap())
                .orElseGet(() -> FECHA_FALLBACK.format(ultima.getFechaEvento()));

        try {
            JasperPrint print = switch (comprobante.getTipo()) {
                case FACTURA -> {
                    Factura f = XML2Java.unmarshalFacturaXml(xml);
                    yield reporteUtil.llenarFactura("factura.jasper", new FacturaReporte(f, sriCatalogService), numAut, fechaAut);
                }
                case NOTA_CREDITO -> {
                    NotaCredito nc = XML2Java.unmarshalNotaCreditoXml(xml);
                    yield reporteUtil.llenarNotaCredito("notaCreditoFinal.jasper", new NotaCreditoReporte(nc, sriCatalogService), numAut, fechaAut);
                }
                case NOTA_DEBITO -> {
                    NotaDebito nd = XML2Java.unmarshalNotaDebitoXml(xml);
                    yield reporteUtil.llenarNotaDebito("notaDebitoFinal.jasper", new NotaDebitoReporte(nd, sriCatalogService), numAut, fechaAut);
                }
                case RETENCION -> {
                    ComprobanteRetencion cr = XML2Java.unmarshalComprobanteRetencionXml(xml);
                    yield reporteUtil.llenarRetencion("comprobanteRetencion.jasper", new ComprobanteRetencionReporte(cr), numAut, fechaAut);
                }
                case GUIA_REMISION -> {
                    GuiaRemision gr = XML2Java.unmarshalGuiaRemisionXml(xml);
                    yield reporteUtil.llenarGuiaRemision("guiaRemisionFinal.jasper", new GuiaRemisionReporte(gr), numAut, fechaAut, gr);
                }
                case LIQUIDACION_COMPRA -> {
                    LiquidacionCompra lc = XML2Java.unmarshalLiquidacionCompraXml(xml);
                    yield reporteUtil.llenarLiquidacionCompra(
                            "liquidacionCompra.jasper", new LiquidacionCompraReporte(lc, sriCatalogService), numAut, fechaAut);
                }
            };
            return ReporteUtil.toPdfBytes(print);
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("No fue posible generar el PDF del RIDE: " + ex.getMessage());
        }
    }
}
