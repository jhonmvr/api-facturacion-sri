package ec.gob.sri.facturacion.infrastructure.ride;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import ec.gob.sri.comprobantes.util.reportes.ReporteUtil;
import jakarta.annotation.PostConstruct;
import net.sf.jasperreports.engine.JasperCompileManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

/**
 * Copia plantillas JRXML desde el classpath a un directorio temporal y genera los .jasper
 * para que los subinformes y rutas relativas funcionen igual que en el escritorio.
 */
@Component
public class RideReportWorkspace {
    private static final Logger log = LoggerFactory.getLogger(RideReportWorkspace.class);

    private final PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    private Path workspaceDirectory;

    @PostConstruct
    public void init() throws IOException {
        Path root = Files.createTempDirectory("sri-ride-reports");
        Resource[] resources = resolver.getResources("classpath:/ride/reportes/*");
        for (Resource resource : resources) {
            if (!resource.isReadable()) {
                continue;
            }
            String filename = resource.getFilename();
            if (filename == null || filename.isEmpty()) {
                continue;
            }
            Path target = root.resolve(filename);
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        for (Path jrxml : Files.newDirectoryStream(root, "*.jrxml")) {
            Path jasper = jrxml.resolveSibling(jrxml.getFileName().toString().replace(".jrxml", ".jasper"));
            try {
                JasperCompileManager.compileReportToFile(jrxml.toString(), jasper.toString());
            } catch (Exception ex) {
                throw new IOException("No se pudo compilar JRXML: " + jrxml, ex);
            }
        }
        ReporteUtil.setReportsRoot(root);
        this.workspaceDirectory = root;
        log.info("RIDE Jasper workspace listo en {}", root);
    }

    public Path getWorkspaceDirectory() {
        return workspaceDirectory;
    }
}
