package ec.gob.sri.facturacion.application.dto.catalog;

import java.time.LocalDate;

import ec.gob.sri.facturacion.domain.catalog.SriCatalogKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpsertSriCatalogItemRequest(
        @NotNull SriCatalogKind catalogKind,
        @NotBlank String itemCode,
        @NotBlank String label,
        Integer sortOrder,
        LocalDate validFrom,
        LocalDate validTo
) {
}
