package ec.gob.sri.facturacion.application.dto.catalog;

import java.math.BigDecimal;
import java.time.LocalDate;

import ec.gob.sri.facturacion.domain.catalog.TaxCatalogType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpsertTaxCatalogValueRequest(
        @NotNull TaxCatalogType catalogType,
        @NotBlank String mainCode,
        @NotBlank String auxCode,
        @NotNull BigDecimal rate,
        @NotNull LocalDate validFrom,
        LocalDate validTo,
        String description
) {
}
