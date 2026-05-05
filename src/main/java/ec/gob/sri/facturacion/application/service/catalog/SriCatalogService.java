package ec.gob.sri.facturacion.application.service.catalog;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.catalog.SriCatalogKind;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.catalog.SriCatalogItemEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.catalog.SriCatalogItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SriCatalogService {

    private final SriCatalogItemRepository repository;

    public SriCatalogService(SriCatalogItemRepository repository) {
        this.repository = repository;
    }

    /**
     * Etiqueta de porcentaje IVA (Tabla 17): si el XML trae tarifa &gt; 0 se usa; si no, la etiqueta debe existir en BD.
     */
    @Transactional(readOnly = true)
    public String ivaPorcentajeEtiqueta(String codigoPorcentaje, BigDecimal tarifaXml) {
        if (tarifaXml != null && tarifaXml.compareTo(BigDecimal.ZERO) > 0) {
            return tarifaXml.setScale(0, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
        }
        if (codigoPorcentaje == null || codigoPorcentaje.isBlank()) {
            return "";
        }
        LocalDate asOf = LocalDate.now();
        String code = codigoPorcentaje.trim();
        SriCatalogItemEntity row = repository
                .findActiveValidItem(SriCatalogKind.IVA_CODIGO_PORCENTAJE, code, asOf)
                .orElseThrow(() -> new BusinessException(
                        "No hay fila activa en sri_catalog_item para IVA_CODIGO_PORCENTAJE codigo="
                                + code
                                + ". Actualice el catálogo (Liquibase/endpoint /v1/catalogs/sri)."));
        String label = row.getLabel();
        if (label == null || label.isBlank()) {
            throw new BusinessException("Etiqueta IVA vacía en catálogo para codigoPorcentaje=" + code);
        }
        return label.trim();
    }

    @Transactional(readOnly = true)
    public Optional<String> descripcionFormaPago(String codigoFormaPago) {
        if (codigoFormaPago == null || codigoFormaPago.isBlank()) {
            return Optional.empty();
        }
        return repository
                .findActiveValidItem(SriCatalogKind.FORMA_PAGO, codigoFormaPago.trim(), LocalDate.now())
                .map(SriCatalogItemEntity::getLabel);
    }

    @Transactional(readOnly = true)
    public Optional<String> descripcionCompensacion(int codigoCompensacion) {
        return repository
                .findActiveValidItem(SriCatalogKind.COMPENSACION, String.valueOf(codigoCompensacion), LocalDate.now())
                .map(SriCatalogItemEntity::getLabel);
    }

    @Transactional(readOnly = true)
    public List<SriCatalogItemEntity> listActive(SriCatalogKind kind) {
        return repository.findActiveValidOn(kind, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Optional<SriCatalogItemEntity> findByKindAndCode(SriCatalogKind kind, String itemCode) {
        if (itemCode == null) {
            return Optional.empty();
        }
        return repository.findActiveValidItem(kind, itemCode.trim(), LocalDate.now());
    }

    /**
     * Código de impuesto XML (Tabla 16): solo código numérico oficial (sin alias); exige fila activa en
     * {@link SriCatalogKind#CODIGO_IMPUESTO}.
     */
    @Transactional(readOnly = true)
    public String requireCodigoImpuestoParaXml(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("El codigo de impuesto es obligatorio.");
        }
        String code = raw.trim();
        if (!code.matches("\\d{1,2}")) {
            throw new BusinessException(
                    "codigo de impuesto debe ser numerico (Tabla 16 SRI), sin alias. Valor recibido: " + raw);
        }
        assertCatalogado(SriCatalogKind.CODIGO_IMPUESTO, code, "codigo de impuesto");
        return code;
    }

    /**
     * Forma de pago XML (Tabla 24): solo código de dos dígitos oficial (sin alias); exige fila activa en
     * {@link SriCatalogKind#FORMA_PAGO}.
     */
    @Transactional(readOnly = true)
    public String requireFormaPagoParaXml(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("La forma de pago es obligatoria.");
        }
        String code = raw.trim();
        if (!code.matches("\\d{2}")) {
            throw new BusinessException(
                    "formaPago debe ser un codigo de dos digitos (Tabla 24 SRI), sin alias. Valor recibido: " + raw);
        }
        assertCatalogado(SriCatalogKind.FORMA_PAGO, code, "formaPago");
        return code;
    }

    /**
     * Tipo de identificación (Tabla 6): código de dos dígitos enviado por el cliente; exige fila activa en
     * {@link SriCatalogKind#TIPO_IDENTIFICACION}.
     */
    @Transactional(readOnly = true)
    public String requireTipoIdentificacionCodigo(String tipoCodigo) {
        if (tipoCodigo == null || tipoCodigo.isBlank()) {
            throw new BusinessException("tipoIdentificacionReceptor es obligatorio.");
        }
        String tipo = tipoCodigo.trim();
        if (!tipo.matches("\\d{2}")) {
            throw new BusinessException(
                    "tipoIdentificacionReceptor debe ser un codigo de dos digitos (Tabla 6 SRI). Valor recibido: "
                            + tipoCodigo);
        }
        assertCatalogado(SriCatalogKind.TIPO_IDENTIFICACION, tipo, "tipoIdentificacionReceptor");
        return tipo;
    }

    /**
     * Si viene informado, el código porcentaje IVA debe existir en {@link SriCatalogKind#IVA_CODIGO_PORCENTAJE}.
     */
    @Transactional(readOnly = true)
    public void requireIvaCodigoPorcentajeSiInformado(String codigoPorcentaje) {
        if (codigoPorcentaje == null || codigoPorcentaje.isBlank()) {
            return;
        }
        assertCatalogado(SriCatalogKind.IVA_CODIGO_PORCENTAJE, codigoPorcentaje.trim(), "codigoPorcentaje IVA");
    }

    private void assertCatalogado(SriCatalogKind kind, String itemCode, String campo) {
        findByKindAndCode(kind, itemCode).orElseThrow(() -> new BusinessException(
                campo + " no catalogado o inactivo en sri_catalog_item (" + kind + "): " + itemCode));
    }

    @Transactional
    public SriCatalogItemEntity upsert(SriCatalogKind kind,
                                       String itemCode,
                                       String label,
                                       Integer sortOrder,
                                       LocalDate validFrom,
                                       LocalDate validTo) {
        if (itemCode == null || itemCode.isBlank()) {
            throw new BusinessException("itemCode es obligatorio.");
        }
        if (label == null || label.isBlank()) {
            throw new BusinessException("label es obligatorio.");
        }
        if (validTo != null && validFrom != null && validTo.isBefore(validFrom)) {
            throw new BusinessException("validTo no puede ser menor a validFrom.");
        }
        SriCatalogItemEntity entity = repository
                .findByCatalogKindAndItemCode(kind, itemCode.trim())
                .orElseGet(SriCatalogItemEntity::new);
        entity.setCatalogKind(kind);
        entity.setItemCode(itemCode.trim());
        entity.setLabel(label.trim());
        entity.setSortOrder(sortOrder);
        entity.setValidFrom(validFrom);
        entity.setValidTo(validTo);
        entity.setActive(true);
        return repository.save(entity);
    }

    @Transactional
    public void deactivate(SriCatalogKind kind, String itemCode) {
        if (itemCode == null || itemCode.isBlank()) {
            throw new BusinessException("itemCode es obligatorio.");
        }
        SriCatalogItemEntity entity = repository
                .findByCatalogKindAndItemCode(kind, itemCode.trim())
                .orElseThrow(() -> new BusinessException("No existe ítem " + kind + " / " + itemCode));
        entity.setActive(false);
        repository.save(entity);
    }
}
