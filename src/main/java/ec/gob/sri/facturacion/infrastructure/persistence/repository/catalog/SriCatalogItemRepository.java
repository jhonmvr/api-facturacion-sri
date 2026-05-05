package ec.gob.sri.facturacion.infrastructure.persistence.repository.catalog;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ec.gob.sri.facturacion.domain.catalog.SriCatalogKind;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.catalog.SriCatalogItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SriCatalogItemRepository extends JpaRepository<SriCatalogItemEntity, Long> {

    Optional<SriCatalogItemEntity> findByCatalogKindAndItemCode(SriCatalogKind catalogKind, String itemCode);

    @Query("""
            SELECT e FROM SriCatalogItemEntity e
            WHERE e.catalogKind = :kind
            AND e.active = true
            AND (e.validFrom IS NULL OR e.validFrom <= :asOf)
            AND (e.validTo IS NULL OR e.validTo >= :asOf)
            ORDER BY COALESCE(e.sortOrder, 2147483647), e.itemCode
            """)
    List<SriCatalogItemEntity> findActiveValidOn(@Param("kind") SriCatalogKind kind, @Param("asOf") LocalDate asOf);

    @Query("""
            SELECT e FROM SriCatalogItemEntity e
            WHERE e.catalogKind = :kind
            AND e.itemCode = :code
            AND e.active = true
            AND (e.validFrom IS NULL OR e.validFrom <= :asOf)
            AND (e.validTo IS NULL OR e.validTo >= :asOf)
            """)
    Optional<SriCatalogItemEntity> findActiveValidItem(
            @Param("kind") SriCatalogKind kind,
            @Param("code") String itemCode,
            @Param("asOf") LocalDate asOf);
}
