package ec.gob.sri.facturacion.api.security;

import java.io.IOException;
import java.util.Set;

import ec.gob.sri.facturacion.infrastructure.persistence.repository.signature.SignatureCredentialRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RucAccessFilter extends OncePerRequestFilter {
    private static final Set<String> EXCLUDED_PREFIXES = Set.of(
            "/v1/signature/credentials",
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs"
    );
    private static final String HEADER_RUC = "X-RUC";

    private final SignatureCredentialRepository credentialRepository;

    public RucAccessFilter(SignatureCredentialRepository credentialRepository) {
        this.credentialRepository = credentialRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (!path.startsWith("/v1/")) {
            return true;
        }
        return EXCLUDED_PREFIXES.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String ruc = request.getHeader(HEADER_RUC);
        if (ruc == null || ruc.isBlank()) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe enviar header X-RUC.");
            return;
        }
        String normalized = ruc.trim();
        if (!normalized.matches("\\d{13}")) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Header X-RUC invalido. Debe contener 13 digitos.");
            return;
        }
        boolean hasActiveCredential = credentialRepository.findFirstByRucAndActiveTrueOrderByIdDesc(normalized).isPresent();
        if (!hasActiveCredential) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN, "El RUC no tiene credencial de firma activa.");
            return;
        }
        try {
            RucRequestContextHolder.setCurrentRuc(normalized);
            filterChain.doFilter(request, response);
        } finally {
            RucRequestContextHolder.clear();
        }
    }

    private void writeError(HttpServletResponse response, int status, String detail) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"title\":\"Acceso denegado por RUC\",\"detail\":\"" + detail + "\"}");
    }
}
