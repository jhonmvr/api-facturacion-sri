package ec.gob.sri.facturacion.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "validation.comprobante")
public class ComprobanteValidationProperties {
    private boolean strictXsd;
    private boolean strictCatalogs;
    private String xsdBasePath = "classpath:sri/xsd";

    public boolean isStrictXsd() {
        return strictXsd;
    }

    public void setStrictXsd(boolean strictXsd) {
        this.strictXsd = strictXsd;
    }

    public String getXsdBasePath() {
        return xsdBasePath;
    }

    public void setXsdBasePath(String xsdBasePath) {
        if (xsdBasePath == null || xsdBasePath.isBlank()) {
            this.xsdBasePath = "classpath:sri/xsd";
            return;
        }
        this.xsdBasePath = xsdBasePath;
    }

    public boolean isStrictCatalogs() {
        return strictCatalogs;
    }

    public void setStrictCatalogs(boolean strictCatalogs) {
        this.strictCatalogs = strictCatalogs;
    }
}
