package ec.gob.sri.facturacion.application.service.comprobante;

import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.request.GuiaRemisionRequest;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import org.springframework.stereotype.Service;

@Service
public class GuiaRemisionService {
    private final ComprobanteService comprobanteService;

    public GuiaRemisionService(ComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    public CreateComprobanteResponse crear(GuiaRemisionRequest request) {
        return comprobanteService.crear(TipoComprobante.GUIA_REMISION, request);
    }
}
