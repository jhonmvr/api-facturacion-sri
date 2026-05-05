package ec.gob.sri.facturacion.api.controller.catalog;

import java.util.Arrays;
import java.util.List;

import ec.gob.sri.facturacion.application.dto.catalog.DeactivateSriCatalogItemRequest;
import ec.gob.sri.facturacion.application.dto.catalog.SriCatalogItemResponse;
import ec.gob.sri.facturacion.application.dto.catalog.UpsertSriCatalogItemRequest;
import ec.gob.sri.facturacion.application.service.catalog.SriCatalogService;
import ec.gob.sri.facturacion.domain.catalog.SriCatalogKind;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.catalog.SriCatalogItemEntity;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/catalogs/sri")
public class SriCatalogController {

    private final SriCatalogService sriCatalogService;

    public SriCatalogController(SriCatalogService sriCatalogService) {
        this.sriCatalogService = sriCatalogService;
    }

    @GetMapping("/kinds")
    public List<String> kinds() {
        return Arrays.stream(SriCatalogKind.values()).map(Enum::name).sorted().toList();
    }

    @GetMapping
    public List<SriCatalogItemResponse> list(@RequestParam SriCatalogKind kind) {
        return sriCatalogService.listActive(kind).stream().map(this::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SriCatalogItemResponse upsert(@RequestBody @Valid UpsertSriCatalogItemRequest request) {
        SriCatalogItemEntity saved = sriCatalogService.upsert(
                request.catalogKind(),
                request.itemCode(),
                request.label(),
                request.sortOrder(),
                request.validFrom(),
                request.validTo()
        );
        return toResponse(saved);
    }

    @PatchMapping("/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@RequestBody @Valid DeactivateSriCatalogItemRequest request) {
        sriCatalogService.deactivate(request.catalogKind(), request.itemCode());
    }

    private SriCatalogItemResponse toResponse(SriCatalogItemEntity e) {
        return new SriCatalogItemResponse(
                e.getId(),
                e.getCatalogKind(),
                e.getItemCode(),
                e.getLabel(),
                e.getSortOrder(),
                e.getValidFrom(),
                e.getValidTo(),
                Boolean.TRUE.equals(e.getActive())
        );
    }
}
