package ec.gob.sri.facturacion.api.controller;

import java.util.List;
import java.util.Optional;

import ec.gob.sri.facturacion.application.dto.ComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.CreateComprobanteResponse;
import ec.gob.sri.facturacion.application.dto.SriOperacionResponse;
import ec.gob.sri.facturacion.application.dto.request.FacturaRequest;
import ec.gob.sri.facturacion.application.dto.request.LiquidacionCompraRequest;
import ec.gob.sri.facturacion.application.dto.request.GuiaRemisionRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaCreditoRequest;
import ec.gob.sri.facturacion.application.dto.request.NotaDebitoRequest;
import ec.gob.sri.facturacion.application.dto.request.RetencionRequest;
import ec.gob.sri.facturacion.application.service.ComprobanteService;
import ec.gob.sri.facturacion.application.service.OperacionSriService;
import ec.gob.sri.facturacion.application.service.ride.RidePdfService;
import ec.gob.sri.facturacion.application.service.comprobante.FacturaService;
import ec.gob.sri.facturacion.application.service.comprobante.LiquidacionCompraService;
import ec.gob.sri.facturacion.application.service.comprobante.GuiaRemisionService;
import ec.gob.sri.facturacion.application.service.comprobante.NotaCreditoService;
import ec.gob.sri.facturacion.application.service.comprobante.NotaDebitoService;
import ec.gob.sri.facturacion.application.service.comprobante.RetencionService;
import ec.gob.sri.facturacion.domain.EstadoComprobante;
import ec.gob.sri.facturacion.domain.TipoComprobante;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Alta de comprobantes y operaciones SRI. La normalización de códigos de negocio en el XML (impuesto Tabla 16,
 * forma de pago Tabla 24, tipo de identificación Tabla 6, código porcentaje IVA Tabla 17) la aplican los
 * {@link ec.gob.sri.facturacion.application.service.generator.ComprobanteXmlGenerator generadores} y
 * {@link ec.gob.sri.facturacion.application.validation.comprobante.ComprobantePayloadValidationService validación}
 * contra {@link ec.gob.sri.facturacion.application.service.catalog.SriCatalogService} / tabla {@code sri_catalog_item}.
 */
@RestController
@RequestMapping("/v1/comprobantes")
public class ComprobantesController {
    private final FacturaService facturaService;
    private final NotaCreditoService notaCreditoService;
    private final NotaDebitoService notaDebitoService;
    private final RetencionService retencionService;
    private final GuiaRemisionService guiaRemisionService;
    private final LiquidacionCompraService liquidacionCompraService;
    private final ComprobanteService comprobanteService;
    private final OperacionSriService operacionSriService;
    private final RidePdfService ridePdfService;

    public ComprobantesController(FacturaService facturaService,
                                  NotaCreditoService notaCreditoService,
                                  NotaDebitoService notaDebitoService,
                                  RetencionService retencionService,
                                  GuiaRemisionService guiaRemisionService,
                                  LiquidacionCompraService liquidacionCompraService,
                                  ComprobanteService comprobanteService,
                                  OperacionSriService operacionSriService,
                                  RidePdfService ridePdfService) {
        this.facturaService = facturaService;
        this.notaCreditoService = notaCreditoService;
        this.notaDebitoService = notaDebitoService;
        this.retencionService = retencionService;
        this.guiaRemisionService = guiaRemisionService;
        this.liquidacionCompraService = liquidacionCompraService;
        this.comprobanteService = comprobanteService;
        this.operacionSriService = operacionSriService;
        this.ridePdfService = ridePdfService;
    }


    /*
    {
      "ruc": "1721395125001",
      "serie": "001001",
      "secuencial": "000000019",
      "codigoNumerico": "91365079",
      "fechaEmision": "2026-04-17",
      "razonSocialEmisor": "JHON ROMERO NAVARRETE",
      "nombreComercial": "JHON ROMERO NAVARRETE",
      "direccionMatriz": "PUNA E5 270",
      "direccionEstablecimiento": "PUNA E5 270",
      "identificacionReceptor": "1721340337",
      "tipoIdentificacionReceptor": "05",
      "razonSocialReceptor": "NATHALI ROMERO",
      "direccionReceptor": "KENEDY",
      "guiaRemision": "",
      "totalSinImpuestos": 20,
      "totalDescuento": 0,
      "propina": 0,
      "importeTotal": 20,
      "detalles": [
        {
          "codigoPrincipal": "001",
          "codigoAuxiliar": "001",
          "descripcion": "PAN",
          "cantidad": 20,
          "precioUnitario": 1,
          "descuento": 0,
          "precioTotalSinImpuesto": 20,
          "impuestos": [
            {
              "codigo": "2",
              "codigoPorcentaje": "0",
              "baseImponible": 20,
              "tarifa": 0,
              "valor": 0
            }
          ]
        }
      ],
      "pagos": [
        {
          "formaPago": "01",
          "total": 20,
          "plazo": 0,
          "unidadTiempo": "string"
        }
      ],
      "adicionales": [
        {
          "nombre": "string",
          "valor": "string"
        }
      ]
    }
    */
    @Operation(
            summary = "Crear factura",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Factura ejemplo",
                                    value = """
                                            {
                                              "ruc": "1721395125001",
                                              "serie": "001001",
                                              "secuencial": "000000019",
                                              "codigoNumerico": "91365079",
                                              "fechaEmision": "2026-04-17",
                                              "razonSocialEmisor": "JHON ROMERO NAVARRETE",
                                              "nombreComercial": "JHON ROMERO NAVARRETE",
                                              "direccionMatriz": "PUNA E5 270",
                                              "direccionEstablecimiento": "PUNA E5 270",
                                              "identificacionReceptor": "1721340337",
                                              "tipoIdentificacionReceptor": "05",
                                              "razonSocialReceptor": "NATHALI ROMERO",
                                              "direccionReceptor": "KENEDY",
                                              "guiaRemision": "",
                                              "totalSinImpuestos": 20,
                                              "totalDescuento": 0,
                                              "propina": 0,
                                              "importeTotal": 20,
                                              "detalles": [
                                                {
                                                  "codigoPrincipal": "001",
                                                  "codigoAuxiliar": "001",
                                                  "descripcion": "PAN",
                                                  "cantidad": 20,
                                                  "precioUnitario": 1,
                                                  "descuento": 0,
                                                  "precioTotalSinImpuesto": 20,
                                                  "impuestos": [
                                                    {
                                                      "codigo": "2",
                                                      "codigoPorcentaje": "0",
                                                      "baseImponible": 20,
                                                      "tarifa": 0,
                                                      "valor": 0
                                                    }
                                                  ]
                                                }
                                              ],
                                              "pagos": [
                                                {
                                                  "formaPago": "01",
                                                  "total": 20,
                                                  "plazo": 0,
                                                  "unidadTiempo": "string"
                                                }
                                              ],
                                              "adicionales": [
                                                {
                                                  "nombre": "string",
                                                  "valor": "string"
                                                }
                                              ]
                                            }
                                            """
                            )
                    )
            )
    )
    @PostMapping("/facturas")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateComprobanteResponse crearFactura(@RequestBody @Valid FacturaRequest request) {
        return facturaService.crear(request);
    }

    @PostMapping("/notas-credito")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateComprobanteResponse crearNotaCredito(@RequestBody @Valid NotaCreditoRequest request) {
        return notaCreditoService.crear(request);
    }

    @PostMapping("/notas-debito")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateComprobanteResponse crearNotaDebito(@RequestBody @Valid NotaDebitoRequest request) {
        return notaDebitoService.crear(request);
    }

    @PostMapping("/retenciones")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateComprobanteResponse crearRetencion(@RequestBody @Valid RetencionRequest request) {
        return retencionService.crear(request);
    }

    @PostMapping("/guias-remision")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateComprobanteResponse crearGuiaRemision(@RequestBody @Valid GuiaRemisionRequest request) {
        return guiaRemisionService.crear(request);
    }

    @Operation(
            summary = "Crear liquidación de compra",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Liquidación ejemplo",
                                    value = """
                                            {
                                              "ruc": "1790012345001",
                                              "serie": "001001",
                                              "secuencial": "000000001",
                                              "codigoNumerico": "12345678",
                                              "fechaEmision": "2026-04-15",
                                              "razonSocialEmisor": "EMISOR SA",
                                              "nombreComercial": "EMISOR",
                                              "direccionMatriz": "MATRIZ",
                                              "direccionEstablecimiento": "ESTAB",
                                              "identificacionReceptor": "0912345678",
                                              "tipoIdentificacionReceptor": "05",
                                              "razonSocialReceptor": "PROVEEDOR SA",
                                              "direccionReceptor": "DIR PROVEEDOR",
                                              "totalSinImpuestos": 10.00,
                                              "totalDescuento": 0.00,
                                              "importeTotal": 11.30,
                                              "detalles": [
                                                {
                                                  "codigoPrincipal": "A1",
                                                  "descripcion": "DET",
                                                  "cantidad": 1.0,
                                                  "precioUnitario": 10.0,
                                                  "descuento": 0.0,
                                                  "precioTotalSinImpuesto": 10.0,
                                                  "impuestos": [
                                                    {
                                                      "codigo": "2",
                                                      "codigoPorcentaje": "2",
                                                      "baseImponible": 10.0,
                                                      "tarifa": 13.0,
                                                      "valor": 1.3
                                                    }
                                                  ]
                                                }
                                              ],
                                              "pagos": [{ "formaPago": "01", "total": 11.3 }],
                                              "adicionales": []
                                            }
                                            """
                            )
                    )
            )
    )
    @PostMapping("/liquidaciones-compra")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateComprobanteResponse crearLiquidacionCompra(@RequestBody @Valid LiquidacionCompraRequest request) {
        return liquidacionCompraService.crear(request);
    }

    @PostMapping("/{claveAcceso}/enviar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SriOperacionResponse enviar(@PathVariable String claveAcceso) {
        return operacionSriService.solicitarEnvio(claveAcceso);
    }

    @PostMapping("/{claveAcceso}/autorizar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SriOperacionResponse autorizar(@PathVariable String claveAcceso) {
        return operacionSriService.solicitarAutorizacion(claveAcceso);
    }

    @GetMapping("/{claveAcceso}")
    public ComprobanteResponse obtener(@PathVariable String claveAcceso) {
        return comprobanteService.consultar(claveAcceso);
    }

    @GetMapping(value = "/{claveAcceso}/ride.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarRidePdf(@PathVariable String claveAcceso) {
        byte[] pdf = ridePdfService.generarPdf(claveAcceso);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename("ride-" + claveAcceso + ".pdf").build());
        headers.setContentLength(pdf.length);
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping
    public List<ComprobanteResponse> listar(@RequestParam Optional<EstadoComprobante> estado,
                                            @RequestParam Optional<TipoComprobante> tipo) {
        return comprobanteService.listar(estado, tipo);
    }
}
