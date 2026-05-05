package ec.gob.sri.facturacion.api.controller.catalog;

import java.util.List;

import ec.gob.sri.facturacion.application.dto.catalog.TaxCatalogValueResponse;
import ec.gob.sri.facturacion.application.dto.catalog.UpsertTaxCatalogValueRequest;
import ec.gob.sri.facturacion.application.service.catalog.TaxCatalogService;
import ec.gob.sri.facturacion.domain.catalog.TaxCatalogType;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.catalog.TaxCatalogValueEntity;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/catalogs/tax")
public class TaxCatalogController {
    private final TaxCatalogService taxCatalogService;

    public TaxCatalogController(TaxCatalogService taxCatalogService) {
        this.taxCatalogService = taxCatalogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaxCatalogValueResponse upsert(@RequestBody @Valid UpsertTaxCatalogValueRequest request) {
        TaxCatalogValueEntity saved = taxCatalogService.upsert(
                request.catalogType(),
                request.mainCode(),
                request.auxCode(),
                request.rate(),
                request.validFrom(),
                request.validTo(),
                request.description()
        );
        return toResponse(saved);
    }

    @GetMapping
    public List<TaxCatalogValueResponse> list(@RequestParam TaxCatalogType type) {
        return taxCatalogService.listByType(type).stream().map(this::toResponse).toList();
    }

    private TaxCatalogValueResponse toResponse(TaxCatalogValueEntity entity) {
        return new TaxCatalogValueResponse(
                entity.getId(),
                entity.getCatalogType(),
                entity.getMainCode(),
                entity.getAuxCode(),
                entity.getRate(),
                entity.getValidFrom(),
                entity.getValidTo(),
                entity.getDescription()
        );
    }
}
