package ec.gob.sri.facturacion.application.service.comprobante;

import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.request.LiquidacionCompraRequest;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import org.springframework.stereotype.Service;

@Service
public class LiquidacionCompraService {
    private final ComprobanteService comprobanteService;

    public LiquidacionCompraService(ComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    public CreateComprobanteResponse crear(LiquidacionCompraRequest request) {
        return comprobanteService.crear(TipoComprobante.LIQUIDACION_COMPRA, request);
    }
}
