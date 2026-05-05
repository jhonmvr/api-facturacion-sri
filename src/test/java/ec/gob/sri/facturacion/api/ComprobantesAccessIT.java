package ec.gob.sri.facturacion.api;

import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.application.service.OperacionSriService;
import ec.gob.sri.facturacion.application.service.ride.RidePdfService;
import ec.gob.sri.facturacion.application.service.comprobante.FacturaService;
import ec.gob.sri.facturacion.application.service.comprobante.GuiaRemisionService;
import ec.gob.sri.facturacion.application.service.comprobante.LiquidacionCompraService;
import ec.gob.sri.facturacion.application.service.comprobante.NotaCreditoService;
import ec.gob.sri.facturacion.application.service.comprobante.NotaDebitoService;
import ec.gob.sri.facturacion.application.service.comprobante.RetencionService;
import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import ec.gob.sri.facturacion.infrastructure.persistence.entity.signature.SignatureCredentialEntity;
import ec.gob.sri.facturacion.infrastructure.persistence.repository.signature.SignatureCredentialRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ec.gob.sri.facturacion.api.controller.ComprobantesController.class)
class ComprobantesAccessIT {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FacturaService facturaService;
    @MockBean
    private NotaCreditoService notaCreditoService;
    @MockBean
    private NotaDebitoService notaDebitoService;
    @MockBean
    private RetencionService retencionService;
    @MockBean
    private GuiaRemisionService guiaRemisionService;
    @MockBean
    private LiquidacionCompraService liquidacionCompraService;
    @MockBean
    private ComprobanteService comprobanteService;
    @MockBean
    private OperacionSriService operacionSriService;
    @MockBean
    private RidePdfService ridePdfService;
    @MockBean
    private SignatureCredentialRepository signatureCredentialRepository;

    @Test
    void crearFactura_sinHeaderXRuc_rechaza() throws Exception {
        mockMvc.perform(post("/v1/comprobantes/facturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facturaJson()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearFactura_conXRucSinCredencial_rechaza() throws Exception {
        Mockito.when(signatureCredentialRepository.findFirstByRucAndActiveTrueOrderByIdDesc("1790012345001"))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/v1/comprobantes/facturas")
                        .header("X-RUC", "1790012345001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facturaJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearFactura_conXRucYCredencial_activa() throws Exception {
        SignatureCredentialEntity credential = new SignatureCredentialEntity();
        credential.setRuc("1790012345001");
        credential.setActive(true);

        Mockito.when(signatureCredentialRepository.findFirstByRucAndActiveTrueOrderByIdDesc("1790012345001"))
                .thenReturn(Optional.of(credential));
        Mockito.when(facturaService.crear(Mockito.any()))
                .thenReturn(new CreateComprobanteResponse(1L, TipoComprobante.FACTURA, "CLAVE", EstadoComprobante.CREADO));

        mockMvc.perform(post("/v1/comprobantes/facturas")
                        .header("X-RUC", "1790012345001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facturaJson()))
                .andExpect(status().isCreated());
    }

    @Test
    void crearLiquidacionCompra_conXRucYCredencial_activa() throws Exception {
        SignatureCredentialEntity credential = new SignatureCredentialEntity();
        credential.setRuc("1790012345001");
        credential.setActive(true);

        Mockito.when(signatureCredentialRepository.findFirstByRucAndActiveTrueOrderByIdDesc("1790012345001"))
                .thenReturn(Optional.of(credential));
        Mockito.when(liquidacionCompraService.crear(Mockito.any()))
                .thenReturn(new CreateComprobanteResponse(1L, TipoComprobante.LIQUIDACION_COMPRA, "CLAVE", EstadoComprobante.CREADO));

        mockMvc.perform(post("/v1/comprobantes/liquidaciones-compra")
                        .header("X-RUC", "1790012345001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(liquidacionCompraJson()))
                .andExpect(status().isCreated());
    }

    private String facturaJson() throws Exception {
        String json = "{"
                + "\"ruc\":\"1790012345001\","
                + "\"serie\":\"001001\","
                + "\"secuencial\":\"000000001\","
                + "\"codigoNumerico\":\"12345678\","
                + "\"fechaEmision\":\"2026-04-15\","
                + "\"razonSocialEmisor\":\"EMISOR\","
                + "\"nombreComercial\":\"COM\","
                + "\"direccionMatriz\":\"MATRIZ\","
                + "\"direccionEstablecimiento\":\"ESTAB\","
                + "\"identificacionReceptor\":\"0912345678\","
                + "\"tipoIdentificacionReceptor\":\"05\","
                + "\"razonSocialReceptor\":\"CLIENTE\","
                + "\"direccionReceptor\":\"DIR\","
                + "\"totalSinImpuestos\":10.00,"
                + "\"totalDescuento\":0.00,"
                + "\"propina\":0.00,"
                + "\"importeTotal\":11.30,"
                + "\"detalles\":[{\"codigoPrincipal\":\"A1\",\"descripcion\":\"DET\",\"cantidad\":1.0,\"precioUnitario\":10.0,\"descuento\":0.0,\"precioTotalSinImpuesto\":10.0,"
                + "\"impuestos\":[{\"codigo\":\"2\",\"codigoPorcentaje\":\"2\",\"baseImponible\":10.0,\"tarifa\":13.0,\"valor\":1.3}]}],"
                + "\"pagos\":[{\"formaPago\":\"01\",\"total\":11.3}],"
                + "\"adicionales\":[]"
                + "}";
        return objectMapper.readTree(json).toString();
    }

    private String liquidacionCompraJson() throws Exception {
        String json = "{"
                + "\"ruc\":\"1790012345001\","
                + "\"serie\":\"001001\","
                + "\"secuencial\":\"000000001\","
                + "\"codigoNumerico\":\"12345678\","
                + "\"fechaEmision\":\"2026-04-15\","
                + "\"razonSocialEmisor\":\"EMISOR\","
                + "\"nombreComercial\":\"COM\","
                + "\"direccionMatriz\":\"MATRIZ\","
                + "\"direccionEstablecimiento\":\"ESTAB\","
                + "\"identificacionReceptor\":\"0912345678\","
                + "\"tipoIdentificacionReceptor\":\"05\","
                + "\"razonSocialReceptor\":\"PROVEEDOR\","
                + "\"direccionReceptor\":\"DIR\","
                + "\"totalSinImpuestos\":10.00,"
                + "\"totalDescuento\":0.00,"
                + "\"importeTotal\":11.30,"
                + "\"detalles\":[{\"codigoPrincipal\":\"A1\",\"descripcion\":\"DET\",\"cantidad\":1.0,\"precioUnitario\":10.0,\"descuento\":0.0,\"precioTotalSinImpuesto\":10.0,"
                + "\"impuestos\":[{\"codigo\":\"2\",\"codigoPorcentaje\":\"2\",\"baseImponible\":10.0,\"tarifa\":13.0,\"valor\":1.3}]}],"
                + "\"pagos\":[{\"formaPago\":\"01\",\"total\":11.3}],"
                + "\"adicionales\":[]"
                + "}";
        return objectMapper.readTree(json).toString();
    }
}
