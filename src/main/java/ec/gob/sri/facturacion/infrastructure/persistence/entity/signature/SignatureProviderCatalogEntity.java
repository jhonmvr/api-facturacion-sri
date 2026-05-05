package ec.gob.sri.facturacion.infrastructure.persistence.entity.signature;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "signature_provider_catalog")
public class SignatureProviderCatalogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_code", nullable = false, unique = true)
    private String providerCode;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "provider_type", nullable = false)
    private String providerType;

    @Column(nullable = false)
    private Boolean enabled;

    @Column(name = "config_json")
    private String configJson;

    public String getProviderCode() {
        return providerCode;
    }

    public String getProviderType() {
        return providerType;
    }

    public Boolean getEnabled() {
        return enabled;
    }
}
