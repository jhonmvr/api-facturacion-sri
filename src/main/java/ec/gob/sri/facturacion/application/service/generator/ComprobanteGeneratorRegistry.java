package ec.gob.sri.facturacion.application.service.generator;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ec.gob.sri.facturacion.application.dto.request.ComprobantePayload;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import org.springframework.stereotype.Component;

@Component
public class ComprobanteGeneratorRegistry {
    private final Map<TipoComprobante, ComprobanteXmlGenerator<?>> generators = new EnumMap<>(TipoComprobante.class);

    public ComprobanteGeneratorRegistry(List<ComprobanteXmlGenerator<?>> registered) {
        for (ComprobanteXmlGenerator<?> generator : registered) {
            generators.put(generator.tipo(), generator);
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends ComprobantePayload> ComprobanteXmlGenerator<T> resolve(TipoComprobante tipo, T payload) {
        ComprobanteXmlGenerator<?> generator = generators.get(tipo);
        if (generator == null) {
            throw new BusinessException("No existe generador XML para el tipo " + tipo);
        }
        if (!generator.payloadType().isInstance(payload)) {
            throw new BusinessException("El payload no corresponde al tipo de comprobante " + tipo);
        }
        return (ComprobanteXmlGenerator<T>) generator;
    }
}
