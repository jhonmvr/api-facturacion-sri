package ec.gob.sri.facturacion.application.service;

import java.util.concurrent.CompletableFuture;

import ec.gob.sri.facturacion.application.exception.EnProcesoException;
import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteXmlEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.SriAutorizacionEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.SriRecepcionEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.SriAutorizacionRepository;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.SriRecepcionRepository;
import ec.gob.sri.facturacion.infrastructure.signature.FirmaService;
import ec.gob.sri.facturacion.infrastructure.sri.SriAutorizacionClient;
import ec.gob.sri.facturacion.infrastructure.sri.SriRecepcionClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OperacionSriAsyncService {
    private final ComprobanteService comprobanteService;
    private final FirmaService firmaService;
    private final SriRecepcionClient sriRecepcionClient;
    private final SriAutorizacionClient sriAutorizacionClient;
    private final SriRecepcionRepository recepcionRepository;
    private final SriAutorizacionRepository autorizacionRepository;

    public OperacionSriAsyncService(ComprobanteService comprobanteService,
                                    FirmaService firmaService,
                                    SriRecepcionClient sriRecepcionClient,
                                    SriAutorizacionClient sriAutorizacionClient,
                                    SriRecepcionRepository recepcionRepository,
                                    SriAutorizacionRepository autorizacionRepository) {
        this.comprobanteService = comprobanteService;
        this.firmaService = firmaService;
        this.sriRecepcionClient = sriRecepcionClient;
        this.sriAutorizacionClient = sriAutorizacionClient;
        this.recepcionRepository = recepcionRepository;
        this.autorizacionRepository = autorizacionRepository;
    }

    @Async("sriTaskExecutor")
    public CompletableFuture<Void> enviarAsync(String claveAcceso) {
        ComprobanteEntity comprobante = comprobanteService.obtenerPorClaveSistema(claveAcceso);
        try {
            ComprobanteXmlEntity xmlEntity = comprobanteService.obtenerXml(comprobante);
            FirmaService.FirmaResultado firmaResultado = firmaService.firmar(new FirmaService.FirmaRequest(
                    xmlEntity.getXmlGenerado(),
                    claveAcceso,
                    comprobante.getRuc(),
                    null
            ));
            comprobanteService.actualizarFirma(xmlEntity, firmaResultado.xmlFirmado(), firmaResultado.hashSha256());
            comprobanteService.registrarEventoTecnico(
                    comprobante,
                    "FIRMA_PROVIDER",
                    "provider=" + firmaResultado.providerCode() + ", profile=" + firmaResultado.signatureProfile() + ", certFingerprint=" + firmaResultado.certificateFingerprint()
            );
            comprobanteService.actualizarEstado(comprobante, EstadoComprobante.FIRMADO, "XML firmado.");
            SriRecepcionClient.RecepcionResultado result = sriRecepcionClient.enviar(firmaResultado.xmlFirmado(), claveAcceso);
            recepcionRepository.save(SriRecepcionEntity.of(
                    comprobante,
                    result.estado(),
                    result.codigo(),
                    result.mensaje(),
                    result.solicitudSoap(),
                    result.respuestaSoap()
            ));
            if ("RECIBIDA".equalsIgnoreCase(result.estado())) {
                comprobanteService.actualizarEstado(comprobante, EstadoComprobante.RECIBIDA, "Recepcion SRI: RECIBIDA");
            } else {
                comprobanteService.actualizarEstado(
                        comprobante,
                        EstadoComprobante.DEVUELTA,
                        "Recepcion SRI: DEVUELTA. codigo=" + result.codigo() + " mensaje=" + result.mensaje()
                );
            }
        } catch (Exception ex) {
            comprobanteService.actualizarEstado(comprobante, EstadoComprobante.ERROR, "Error durante envio: " + ex.getMessage());
        }
        return CompletableFuture.completedFuture(null);
    }

    @Async("sriTaskExecutor")
    public CompletableFuture<Void> autorizarAsync(String claveAcceso) {
        ComprobanteEntity comprobante = comprobanteService.obtenerPorClaveSistema(claveAcceso);
        try {
            ComprobanteXmlEntity xmlEntity = comprobanteService.obtenerXml(comprobante);
            SriAutorizacionClient.AutorizacionResultado result = sriAutorizacionClient.autorizar(claveAcceso);
            autorizacionRepository.save(SriAutorizacionEntity.of(
                    comprobante,
                    result.estado(),
                    result.codigo(),
                    result.numeroAutorizacion(),
                    result.mensaje(),
                    result.solicitudSoap(),
                    result.respuestaSoap()
            ));
            if ("AUTORIZADO".equalsIgnoreCase(result.estado())) {
                comprobanteService.actualizarEstado(comprobante, EstadoComprobante.AUTORIZADO, "Comprobante autorizado por SRI.");
                comprobanteService.actualizarXmlAutorizado(xmlEntity, result.xmlAutorizado());
            } else if ("EN PROCESO".equalsIgnoreCase(result.estado())) {
                comprobanteService.actualizarEstado(comprobante, EstadoComprobante.EN_PROCESO, "SRI mantiene el comprobante en proceso.");
            } else {
                comprobanteService.actualizarEstado(
                        comprobante,
                        EstadoComprobante.NO_AUTORIZADO,
                        "Comprobante no autorizado por SRI. codigo=" + result.codigo() + " mensaje=" + result.mensaje()
                );
            }
        } catch (EnProcesoException ex) {
            comprobanteService.actualizarEstado(comprobante, EstadoComprobante.EN_PROCESO, "SRI mantiene el comprobante en proceso.");
            autorizacionRepository.save(SriAutorizacionEntity.of(comprobante, "EN PROCESO", "0", null, ex.getMessage(), null, null));
        } catch (Exception ex) {
            comprobanteService.actualizarEstado(comprobante, EstadoComprobante.ERROR, "Error durante autorizacion: " + ex.getMessage());
        }
        return CompletableFuture.completedFuture(null);
    }
}
