package ec.gob.sri.facturacion.application.service.comprobante;

import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.request.FacturaRequest;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import org.springframework.stereotype.Service;

@Service
public class FacturaService {
    private final ComprobanteService comprobanteService;

    public FacturaService(ComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    public CreateComprobanteResponse crear(FacturaRequest request) {
        return comprobanteService.crear(TipoComprobante.FACTURA, request);
    }
}
