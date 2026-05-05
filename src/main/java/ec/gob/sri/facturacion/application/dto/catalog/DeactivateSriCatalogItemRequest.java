package ec.gob.sri.facturacion.application.dto.catalog;

import ec.gob.sri.facturacion.domain.catalog.SriCatalogKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DeactivateSriCatalogItemRequest(
        @NotNull SriCatalogKind catalogKind,
        @NotBlank String itemCode
) {
}
