package ec.gob.sri.facturacion.infrastructure.persistence.repository.catalog;

import java.time.LocalDate;
import java.util.List;

import ec.gob.sri.facturacion.domain.catalog.TaxCatalogType;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.catalog.TaxCatalogValueEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxCatalogValueRepository extends JpaRepository<TaxCatalogValueEntity, Long> {
    List<TaxCatalogValueEntity> findByCatalogTypeAndMainCodeAndAuxCodeAndActiveTrueAndValidFromLessThanEqual(
            TaxCatalogType catalogType,
            String mainCode,
            String auxCode,
            LocalDate emissionDate
    );

    List<TaxCatalogValueEntity> findByCatalogTypeAndActiveTrue(TaxCatalogType catalogType);
}
