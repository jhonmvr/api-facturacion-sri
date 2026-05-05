package ec.gob.sri.facturacion.application.service.comprobante;

import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.request.NotaCreditoRequest;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import org.springframework.stereotype.Service;

@Service
public class NotaCreditoService {
    private final ComprobanteService comprobanteService;

    public NotaCreditoService(ComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    public CreateComprobanteResponse crear(NotaCreditoRequest request) {
        return comprobanteService.crear(TipoComprobante.NOTA_CREDITO, request);
    }
}
