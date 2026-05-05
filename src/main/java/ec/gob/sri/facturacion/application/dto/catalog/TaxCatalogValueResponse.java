package ec.gob.sri.facturacion.application.dto.catalog;

import java.math.BigDecimal;
import java.time.LocalDate;

import ec.gob.sri.facturacion.domain.catalog.TaxCatalogType;

public record TaxCatalogValueResponse(
        Long id,
        TaxCatalogType catalogType,
        String mainCode,
        String auxCode,
        BigDecimal rate,
        LocalDate validFrom,
        LocalDate validTo,
        String description
) {
}
