package ec.gob.sri.facturacion.application.service;

import ec.gob.sri.facturacion.application.dto.SriOperacionResponse;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperacionSriService {
    private final ComprobanteService comprobanteService;
    private final OperacionSriAsyncService operacionSriAsyncService;

    public OperacionSriService(ComprobanteService comprobanteService,
                               OperacionSriAsyncService operacionSriAsyncService) {
        this.comprobanteService = comprobanteService;
        this.operacionSriAsyncService = operacionSriAsyncService;
    }

    @Transactional
    public SriOperacionResponse solicitarEnvio(String claveAcceso) {
        ComprobanteEntity comprobante = comprobanteService.obtenerPorClave(claveAcceso);
        if (comprobante.getEstado() == EstadoComprobante.ENVIANDO) {
            return new SriOperacionResponse(claveAcceso, comprobante.getEstado(), "El envio ya se encuentra en proceso.");
        }
        if (comprobante.getEstado() == EstadoComprobante.RECIBIDA || comprobante.getEstado() == EstadoComprobante.AUTORIZADO) {
            return new SriOperacionResponse(claveAcceso, comprobante.getEstado(), "Comprobante ya procesado en recepcion.");
        }
        comprobanteService.actualizarEstado(comprobante, EstadoComprobante.ENVIANDO, "Envio a SRI encolado.");
        operacionSriAsyncService.enviarAsync(claveAcceso);
        return new SriOperacionResponse(claveAcceso, EstadoComprobante.ENVIANDO, "Envio en proceso.");
    }

    @Transactional
    public SriOperacionResponse solicitarAutorizacion(String claveAcceso) {
        ComprobanteEntity comprobante = comprobanteService.obtenerPorClave(claveAcceso);
        if (comprobante.getEstado() == EstadoComprobante.AUTORIZANDO) {
            return new SriOperacionResponse(claveAcceso, comprobante.getEstado(), "La autorizacion ya se encuentra en proceso.");
        }
        if (comprobante.getEstado() == EstadoComprobante.AUTORIZADO) {
            return new SriOperacionResponse(claveAcceso, comprobante.getEstado(), "Comprobante ya autorizado.");
        }
        if (comprobante.getEstado() != EstadoComprobante.RECIBIDA && comprobante.getEstado() != EstadoComprobante.EN_PROCESO) {
            throw new BusinessException("Solo se puede autorizar un comprobante RECIBIDA o EN_PROCESO.");
        }
        comprobanteService.actualizarEstado(comprobante, EstadoComprobante.AUTORIZANDO, "Autorizacion a SRI encolada.");
        operacionSriAsyncService.autorizarAsync(claveAcceso);
        return new SriOperacionResponse(claveAcceso, EstadoComprobante.AUTORIZANDO, "Autorizacion en proceso.");
    }
}
