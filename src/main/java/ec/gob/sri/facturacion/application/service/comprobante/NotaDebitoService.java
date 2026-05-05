package ec.gob.sri.facturacion.application.service.comprobante;

import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.request.NotaDebitoRequest;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import org.springframework.stereotype.Service;

@Service
public class NotaDebitoService {
    private final ComprobanteService comprobanteService;

    public NotaDebitoService(ComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    public CreateComprobanteResponse crear(NotaDebitoRequest request) {
        return comprobanteService.crear(TipoComprobante.NOTA_DEBITO, request);
    }
}
