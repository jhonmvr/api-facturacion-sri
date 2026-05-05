package ec.gob.sri.facturacion.infrastructure.persistence.repository.signature;

import java.util.Optional;

import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureProviderCatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignatureProviderCatalogRepository extends JpaRepository<SignatureProviderCatalogEntity, Long> {
    Optional<SignatureProviderCatalogEntity> findByProviderCodeAndEnabledTrue(String providerCode);
}
