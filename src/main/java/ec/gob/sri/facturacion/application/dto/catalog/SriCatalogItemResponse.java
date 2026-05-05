package ec.gob.sri.facturacion.application.dto.catalog;

import java.time.LocalDate;

import ec.gob.sri.facturacion.domain.catalog.SriCatalogKind;

public record SriCatalogItemResponse(
        Long id,
        SriCatalogKind catalogKind,
        String itemCode,
        String label,
        Integer sortOrder,
        LocalDate validFrom,
        LocalDate validTo,
        boolean active
) {
}
