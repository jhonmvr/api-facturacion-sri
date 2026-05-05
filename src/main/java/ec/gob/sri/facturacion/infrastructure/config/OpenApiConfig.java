package ec.gob.sri.facturacion.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    private static final String RUC_SECURITY_SCHEME = "X-RUC";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes(
                        RUC_SECURITY_SCHEME,
                        new SecurityScheme()
                                .name("X-RUC")
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .description("RUC emisor de 13 digitos con credencial activa")
                ))
                .addSecurityItem(new SecurityRequirement().addList(RUC_SECURITY_SCHEME));
    }
}
