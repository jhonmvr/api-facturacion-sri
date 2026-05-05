package ec.gob.sri.facturacion.application.service.catalog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import ec.gob.sri.facturacion.application.exception.BusinessException;
import ec.gob.sri.facturacion.domain.catalog.TaxCatalogType;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.catalog.TaxCatalogValueEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.catalog.TaxCatalogValueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaxCatalogService {
    private final TaxCatalogValueRepository repository;

    public TaxCatalogService(TaxCatalogValueRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public boolean isRateAllowed(TaxCatalogType type,
                                 String mainCode,
                                 String auxCode,
                                 BigDecimal rate,
                                 LocalDate emissionDate) {
        List<TaxCatalogValueEntity> candidates = repository
                .findByCatalogTypeAndMainCodeAndAuxCodeAndActiveTrueAndValidFromLessThanEqual(type, mainCode, auxCode, emissionDate);
        for (TaxCatalogValueEntity item : candidates) {
            if (item.getValidTo() != null && emissionDate.isAfter(item.getValidTo())) {
                continue;
            }
            if (item.getRate() != null && item.getRate().compareTo(rate) == 0) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public TaxCatalogValueEntity upsert(TaxCatalogType type,
                                        String mainCode,
                                        String auxCode,
                                        BigDecimal rate,
                                        LocalDate validFrom,
                                        LocalDate validTo,
                                        String description) {
        if (validTo != null && validTo.isBefore(validFrom)) {
            throw new BusinessException("validTo no puede ser menor a validFrom.");
        }
        TaxCatalogValueEntity entity = new TaxCatalogValueEntity();
        entity.setCatalogType(type);
        entity.setMainCode(mainCode);
        entity.setAuxCode(auxCode);
        entity.setRate(rate);
        entity.setValidFrom(validFrom);
        entity.setValidTo(validTo);
        entity.setDescription(description);
        entity.setActive(true);
        return repository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<TaxCatalogValueEntity> listByType(TaxCatalogType type) {
        return repository.findByCatalogTypeAndActiveTrue(type);
    }
}
