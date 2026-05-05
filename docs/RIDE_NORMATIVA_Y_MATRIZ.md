# RIDE (PDF): normativa SRI y matriz de trazabilidad

Este documento resume la jerarquía de fuentes oficiales y una matriz breve **bloque del RIDE → origen de dato → implementación**, para validar que el representación impresa sea coherente con el XML autorizado (criterio FAQ Facturador SRI: misma información que el XML).

## 1. Jerarquía de fuentes (orden de prevalencia lógica)

| Prioridad | Fuente | URL |
|-----------|--------|-----|
| 1 | Portal facturación electrónica (base legal, enlaces a ley y reglamento) | https://www.sri.gob.ec/facturacion-electronica |
| 2 | Resolución NAC-DGERCGC18-00000233 y reformas (emisión, validez del esquema) | Enlazada desde la misma sección “Base legal” del portal |
| 3 | FAQ Facturador SRI (igualdad XML ↔ RIDE) | https://facturadorsri.sri.gob.ec/portal-facturadorsri-internet/publico/faq.html |
| 4 | Ficha técnica comprobantes electrónicos esquema offline (modelo RIDE, tablas, numerales 9.19–9.21, Anexos) | https://www.sri.gob.ec/facturacion-electronica → “Información técnica y guías” (PDF vigente publicado por el SRI) |
| 5 | XSD/XML oficiales (obligatoriedad de tags; XML autorizado = fuente de verdad numérica) | Misma página de información técnica |

Copia local de la ficha en el repo (solo conveniencia offline): `sri-rest-api/src/main/resources/sri/` (PDF según versión empaquetada).

## 2. Código alineado a “XML primero, catálogo para etiquetas”

- **Montos y bases:** siempre desde el objeto JAXB del XML (`Factura`, `NotaCredito`, `NotaDebito`, etc.).
- **Etiquetas de IVA (Tabla 17):** `SriCatalogService.ivaPorcentajeEtiqueta(codigoPorcentaje, tarifaXml)` — si el XML trae `tarifa` > 0, se usa esa tarifa para el texto; si no, la etiqueta se resuelve desde la tabla `sri_catalog_item` (`IVA_CODIGO_PORCENTAJE`). Si falta la fila activa, el servicio lanza `BusinessException` (evita RIDE silenciosamente incorrecto).
- **Formas de pago (Tabla 24), compensaciones y demás tablas sembradas:** filas en `sri_catalog_item` consultadas vía `SriCatalogService`; administración vía API `GET/POST/PATCH /v1/catalogs/sri` (ver controlador en el módulo).

## 3. Matriz Anexo 2 / Tabla 21 (resumen por bloque)

| Bloque RIDE (Anexo 2 / totales) | Obligatoriedad (ficha) | Origen de dato | Implementación principal |
|---------------------------------|------------------------|----------------|----------------------------|
| Datos tributarios (RUC, clave, ambiente, tipo emisión) | Obligatorio en comprobante | XML `infoTributaria` + parámetros Jasper | `ReporteUtil.obtenerParametrosInfoTriobutaria` |
| Autorización SRI | Obligatorio en RIDE de documento autorizado | Evento SRI / parámetros `NUM_AUT`, `FECHA_AUT` | `RidePdfService` + `ReporteUtil` |
| Fecha y hora de autorización (texto en RIDE) | Anexo 2: mismo dato que el SOAP, presentación legible | `fechaAutorizacion` en respuesta SOAP (suele venir en ISO-8601 con offset) | `RideFechaAutorizacionParser` → `FECHA_AUT` como **`dd/MM/yyyy HH:mm:ss`** según la fecha/hora indicada en el mensaje (no se muestra el ISO crudo) |
| Emisor (razón social, dir. matriz, etc.) | Obligatorio | XML | `factura.jrxml` / parámetros |
| Logo emisor | Opcional (Tabla 11) | Parámetro `LOGO` | Classpath `/ride/images/logo.jpeg` o `RideImageStreams.defaultLogoOrMarcaAgua()` (`ReporteUtil`) |
| Comprador | Obligatorio | XML `infoFactura` / análogos | JRXML + `obtenerInfoFactura` / NC / ND |
| Detalle de ítems | Obligatorio | XML `detalles` | `FacturaReporte.getDetallesAdiciones` |
| Subtotales / IVA / ICE / IRBPNR | Solo filas con valor (nota Tabla 21 / Anexo 2) | XML `totalConImpuestos` / `impuestos` | `FacturaReporte`, `NotaCreditoReporte`, `NotaDebitoReporte`, `ReporteUtil.getTotales` |
| Formas de pago | Si existen en XML | XML `pagos` | `SriCatalogService` + `FacturaReporte` / análogos |
| Compensaciones | Si existen | XML `compensaciones` | `SriCatalogService` + reportes |
| Código de barras (clave) | Opcional 9.20; 9.21 recomienda GS1-128 | Parámetro `CLAVE_ACC` | Plantillas principales: `jr:Code128` (clave numérica 49 dígitos; simbología compatible con lectura GS1-128) |

## 4. Código de barras (clave de acceso)

- **Estado:** `jr:Code128` con `moduleWidth` fijo sobre `$P{CLAVE_ACC}` en factura, NC, ND, guía y retención (Barcode4J en Jasper 6).
- **Normativa:** 9.20 opcional; 9.21 recomienda GS1-128 — Code128 es la base típica de GS1-128; si el SRI exige payload con AI/FNC1 explícitos, valorar `jr:EAN128` y plantilla de mensaje según guía GS1.

## 5. Revisión visual (manual)

1. Generar PDF RIDE desde la API (`RidePdfService`) para factura, NC, ND, retención y guía.
2. Abrir el PDF oficial de la **Ficha técnica** vigente en el visor del SRI en páginas del **Anexo 2** (y **Anexo 7** si el XML incluye subsidio).
3. Comparar bloques: encabezado, totales, tablas de impuestos, pagos, información adicional, pie.
4. Registrar discrepancias en una tabla (bloque, captura/página ficha, archivo `.jrxml` o `.java`, acción).

Este paso no se automatiza en CI porque el modelo gráfico de referencia está en páginas mayormente imagen dentro del PDF institucional.

## 6. Mantenimiento del catálogo SRI

Al publicar el SRI una nueva versión de la ficha (tablas 17, 24, textos de compensaciones, tipos de documento, etc.), actualizar las filas en `sri_catalog_item` (migración Liquibase y/o endpoint `POST /v1/catalogs/sri` y baja lógica `PATCH /v1/catalogs/sri/deactivate`). El arranque valida presencia mínima de semillas por `kind`; la fuente normativa final sigue siendo el PDF/XSD del portal.
