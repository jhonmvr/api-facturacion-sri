package ec.gob.sri.facturacion.integration;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Requiere credenciales reales, certificado cargado y conectividad al ambiente PRUEBAS del SRI.")
class SriPruebasCertificationIT {

    @Test
    void ejecutarFlujoRecepcionYAutorizacionContraSriPruebas() {
        // Este caso se deja como placeholder de certificacion:
        // 1) registrar credencial de firma para el RUC de pruebas
        // 2) crear factura
        // 3) enviar al SRI
        // 4) autorizar y validar estado AUTORIZADO / EN_PROCESO / NO_AUTORIZADO
    }
}
