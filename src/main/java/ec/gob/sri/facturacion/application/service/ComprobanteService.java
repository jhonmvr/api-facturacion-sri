package ec.gob.sri.facturacion.application.service;

import java.util.List;
import java.util.Optional;

import ec.gob.sri.facturacion.application.dto.ComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.request.ComprobantePayload;
import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.application.exception.NotFoundException;
import ec.gob.sri.facturacion.api.security.RucRequestContextHolder;
import ec.gob.sri.facturacion.application.service.generator.ComprobanteGeneratorRegistry;
import ec.gob.sri.facturacion.application.service.generator.ComprobanteXmlGenerator;
import ec.gob.sri.facturacion.application.validation.comprobante.ComprobantePayloadValidationService;
import ec.gob.sri.facturacion.application.validation.comprobante.ComprobanteXmlValidationService;
import ec.gob.sri.facturacion.domain.AmbienteSri;
import ec.gob.sri.facturacion.domain.ClaveAccesoGenerator;
import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.config.SriProperties;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.ComprobanteXmlEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.EventoComprobanteEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.ComprobanteRepository;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.ComprobanteXmlRepository;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.EventoComprobanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComprobanteService {
    private final ComprobanteRepository comprobanteRepository;
    private final ComprobanteXmlRepository comprobanteXmlRepository;
    private final EventoComprobanteRepository eventoRepository;
    private final ClaveAccesoGenerator claveAccesoGenerator;
    private final ComprobanteGeneratorRegistry generatorRegistry;
    private final SriProperties sriProperties;
    private final ComprobantePayloadValidationService payloadValidationService;
    private final ComprobanteXmlValidationService xmlValidationService;

    public ComprobanteService(ComprobanteRepository comprobanteRepository,
                              ComprobanteXmlRepository comprobanteXmlRepository,
                              EventoComprobanteRepository eventoRepository,
                              ClaveAccesoGenerator claveAccesoGenerator,
                              ComprobanteGeneratorRegistry generatorRegistry,
                              SriProperties sriProperties,
                              ComprobantePayloadValidationService payloadValidationService,
                              ComprobanteXmlValidationService xmlValidationService) {
        this.comprobanteRepository = comprobanteRepository;
        this.comprobanteXmlRepository = comprobanteXmlRepository;
        this.eventoRepository = eventoRepository;
        this.claveAccesoGenerator = claveAccesoGenerator;
        this.generatorRegistry = generatorRegistry;
        this.sriProperties = sriProperties;
        this.payloadValidationService = payloadValidationService;
        this.xmlValidationService = xmlValidationService;
    }

    @Transactional
    public <T extends ComprobantePayload> CreateComprobanteResponse crear(TipoComprobante tipo, T request) {
        String rucContexto = requireRucContext();
        if (!rucContexto.equals(request.ruc())) {
            throw new BusinessException("El RUC del header X-RUC debe coincidir con el RUC emisor del comprobante.");
        }
        ComprobanteXmlGenerator<T> generator = generatorRegistry.resolve(tipo, request);
        payloadValidationService.validar(tipo, request);
        generator.validar(request);
        AmbienteSri ambiente = AmbienteSri.valueOf(sriProperties.ambiente().toUpperCase());
        String claveAcceso = claveAccesoGenerator.generar(
                request.fechaEmision(),
                tipo,
                request.ruc(),
                ambiente,
                request.serie(),
                request.secuencial(),
                request.codigoNumerico(),
                "1"
        );
        if (comprobanteRepository.findByClaveAcceso(claveAcceso).isPresent()) {
            throw new BusinessException("Ya existe un comprobante con la clave de acceso generada.");
        }

        ComprobanteEntity entity = new ComprobanteEntity();
        entity.setTipo(tipo);
        entity.setClaveAcceso(claveAcceso);
        entity.setSecuencial(request.secuencial());
        entity.setAmbiente(ambiente.name());
        entity.setEstado(EstadoComprobante.CREADO);
        entity.setCodigoNumerico(request.codigoNumerico());
        entity.setSerie(request.serie());
        entity.setRuc(request.ruc());
        entity.setFechaEmision(request.fechaEmision());
        ComprobanteEntity saved = comprobanteRepository.save(entity);

        ComprobanteXmlEntity xmlEntity = new ComprobanteXmlEntity();
        xmlEntity.setComprobante(saved);
        String xmlGenerado = generator.generarXml(request, claveAcceso, ambiente);
        xmlValidationService.validar(xmlGenerado, tipo, claveAcceso, ambiente, request.ruc());
        xmlEntity.setXmlGenerado(xmlGenerado);
        comprobanteXmlRepository.save(xmlEntity);
        registrarEvento(saved, "CREADO", "Comprobante generado y persistido.");

        return new CreateComprobanteResponse(saved.getId(), saved.getTipo(), saved.getClaveAcceso(), saved.getEstado());
    }

    @Transactional(readOnly = true)
    public ComprobanteEntity obtenerPorClave(String claveAcceso) {
        String rucContexto = requireRucContext();
        return comprobanteRepository.findByClaveAccesoAndRuc(claveAcceso, rucContexto)
                .orElseThrow(() -> new NotFoundException("No existe comprobante con clave de acceso " + claveAcceso));
    }

    @Transactional(readOnly = true)
    public ComprobanteEntity obtenerPorClaveSistema(String claveAcceso) {
        return comprobanteRepository.findByClaveAcceso(claveAcceso)
                .orElseThrow(() -> new NotFoundException("No existe comprobante con clave de acceso " + claveAcceso));
    }

    @Transactional(readOnly = true)
    public ComprobanteResponse consultar(String claveAcceso) {
        return toResponse(obtenerPorClave(claveAcceso));
    }

    @Transactional(readOnly = true)
    public List<ComprobanteResponse> listar(Optional<EstadoComprobante> estado, Optional<TipoComprobante> tipo) {
        String rucContexto = requireRucContext();
        List<ComprobanteEntity> entities;
        if (estado.isPresent() && tipo.isPresent()) {
            entities = comprobanteRepository.findByRucAndEstadoAndTipo(rucContexto, estado.get(), tipo.get());
        } else {
            entities = comprobanteRepository.findByRuc(rucContexto);
        }
        return entities.stream().map(this::toResponse).toList();
    }

    @Transactional
    public void actualizarEstado(ComprobanteEntity comprobante, EstadoComprobante estado, String detalle) {
        comprobante.setEstado(estado);
        comprobanteRepository.save(comprobante);
        registrarEvento(comprobante, estado.name(), detalle);
    }

    @Transactional
    public ComprobanteXmlEntity obtenerXml(ComprobanteEntity comprobante) {
        return comprobanteXmlRepository.findByComprobante(comprobante)
                .orElseThrow(() -> new NotFoundException("No existe XML para la clave de acceso."));
    }

    @Transactional
    public void actualizarFirma(ComprobanteXmlEntity xmlEntity, String xmlFirmado, String hash) {
        xmlEntity.setXmlFirmado(xmlFirmado);
        xmlEntity.setHashSha256(hash);
        comprobanteXmlRepository.save(xmlEntity);
    }

    @Transactional
    public void actualizarXmlAutorizado(ComprobanteXmlEntity xmlEntity, String xmlAutorizado) {
        xmlEntity.setXmlAutorizado(xmlAutorizado);
        comprobanteXmlRepository.save(xmlEntity);
    }

    @Transactional
    public void registrarEventoTecnico(ComprobanteEntity comprobante, String tipoEvento, String detalle) {
        registrarEvento(comprobante, tipoEvento, detalle);
    }

    private void registrarEvento(ComprobanteEntity comprobante, String tipoEvento, String detalle) {
        eventoRepository.save(EventoComprobanteEntity.of(comprobante, tipoEvento, detalle));
    }

    private ComprobanteResponse toResponse(ComprobanteEntity entity) {
        return new ComprobanteResponse(
                entity.getId(),
                entity.getTipo(),
                entity.getClaveAcceso(),
                entity.getEstado(),
                entity.getAmbiente(),
                entity.getRuc(),
                entity.getSerie(),
                entity.getSecuencial(),
                entity.getFechaEmision()
        );
    }

    private String requireRucContext() {
        String ruc = RucRequestContextHolder.getCurrentRuc();
        if (ruc == null || ruc.isBlank()) {
            throw new BusinessException("No se encontro contexto de RUC en la solicitud.");
        }
        return ruc;
    }
}
