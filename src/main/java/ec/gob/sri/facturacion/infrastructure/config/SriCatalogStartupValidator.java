package ec.gob.sri.facturacion.infrastructure.config;

import java.util.List;

import ec.gob.sri.facturacion.domain.catalog.SriCatalogKind;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.catalog.SriCatalogItemRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Falla el arranque si faltan semillas mínimas de catálogo SRI (RIDE y validaciones auxiliares).
 */
@Component
@Order(0)
public class SriCatalogStartupValidator implements ApplicationRunner {

    private static final List<String> FORMAS_PAGO = List.of(
            "01", "02", "03", "04", "05", "06", "07", "08", "09", "10",
            "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21");
    private static final List<String> IVA_PCT = List.of("0", "2", "3", "4", "5", "6", "7", "8", "10");
    private static final List<String> COMPENSACION = List.of("1", "2", "3", "4", "5", "7", "8");
    private static final List<String> TIPO_COMP = List.of("01", "03", "04", "05", "06", "07");
    private static final List<String> TIPO_EMISION = List.of("1", "2");
    private static final List<String> TIPO_AMB = List.of("1", "2");
    private static final List<String> TIPO_ID = List.of("04", "05", "06", "07", "08");
    private static final List<String> COD_IMP = List.of("2", "3", "5");

    private final SriCatalogItemRepository repository;

    public SriCatalogStartupValidator(SriCatalogItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        requireCodes(SriCatalogKind.FORMA_PAGO, FORMAS_PAGO);
        requireCodes(SriCatalogKind.IVA_CODIGO_PORCENTAJE, IVA_PCT);
        requireCodes(SriCatalogKind.COMPENSACION, COMPENSACION);
        requireCodes(SriCatalogKind.TIPO_COMPROBANTE, TIPO_COMP);
        requireCodes(SriCatalogKind.TIPO_EMISION, TIPO_EMISION);
        requireCodes(SriCatalogKind.TIPO_AMBIENTE, TIPO_AMB);
        requireCodes(SriCatalogKind.TIPO_IDENTIFICACION, TIPO_ID);
        requireCodes(SriCatalogKind.CODIGO_IMPUESTO, COD_IMP);
    }

    private void requireCodes(SriCatalogKind kind, List<String> codes) {
        for (String code : codes) {
            repository.findByCatalogKindAndItemCode(kind, code).filter(e -> Boolean.TRUE.equals(e.getActive()))
                    .orElseThrow(() -> new IllegalStateException(
                            "Catálogo SRI incompleto: falta fila activa para " + kind + " item_code=" + code
                                    + ". Ejecute migraciones Liquibase o cargue datos en sri_catalog_item."));
        }
    }
}
