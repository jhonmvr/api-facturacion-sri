package ec.gob.sri.facturacion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@EnableRetry
@SpringBootApplication(scanBasePackages = {"ec.gob.sri.facturacion", "ec.gob.sri.comprobantes.util.reportes"})
public class SriRestApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SriRestApiApplication.class, args);
    }
}
