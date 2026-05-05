# Guía de integración con `sri-rest-api`

Este documento describe cómo consumir la API REST desde otra aplicación (backend, escritorio o móvil vía su propio backend): autenticación por RUC, flujo de comprobantes, catálogos, firma y manejo de errores.

## Resumen

- **Protocolo:** HTTP/HTTPS, cuerpos JSON (`Content-Type: application/json`) salvo donde se indique otro tipo.
- **Prefijo de API:** `/v1`.
- **Documentación interactiva (OpenAPI):** con el servicio en marcha, Swagger UI en `http://<host>:<puerto>/swagger-ui.html` y el esquema en `http://<host>:<puerto>/v3/api-docs`.
- **Puerto por defecto:** `8080` (configurable con `SERVER_PORT`).

## Seguridad y contexto de RUC

No se usa OAuth ni API key genérica: el aislamiento por contribuyente se hace con el encabezado **`X-RUC`**.

| Requisito | Detalle |
|-----------|---------|
| Formato | Exactamente **13 dígitos** (sin guiones ni espacios significativos; se recorta espacio en blanco). |
| Credencial | Debe existir una **credencial de firma activa** registrada para ese RUC; si no, la API responde `403`. |
| Comprobantes | En creación y consulta de comprobantes, el RUC del JSON (`ruc` del emisor) **debe coincidir** con `X-RUC`; si no, `400` con mensaje de negocio. |

Rutas bajo `/v1/` **sí** exigen `X-RUC` y credencial activa, **excepto** estas (el filtro no las aplica):

- `POST /v1/signature/credentials/...` (registro de credencial).
- `/actuator/**` (si está expuesto).
- `/swagger-ui/**` y `/v3/api-docs/**`.

Para cualquier otro endpoint bajo `/v1/` (comprobantes, catálogos SRI, catálogo fiscal, etc.), envíe siempre `X-RUC` con el RUC del emisor cuyos datos desea usar.

### Errores propios del filtro de RUC

Cuando falla la validación del encabezado o la credencial, la respuesta es JSON **no** en formato RFC 7807, por ejemplo:

```json
{"title":"Acceso denegado por RUC","detail":"Debe enviar header X-RUC."}
```

Códigos habituales: `400` (header ausente o formato inválido), `403` (sin credencial activa).

## Flujo recomendado para una aplicación cliente

1. **Desplegar** la API con PostgreSQL, Liquibase, almacenamiento XML y (si aplica) S3/MinIO para secretos de firma; variables en `application.yml` y en el [README](../README.md) del módulo.
2. **Registrar la credencial `.p12`/`.pfx`** del RUC emisor (`POST /v1/signature/credentials/p12`). Este paso no requiere `X-RUC`.
3. En todas las llamadas posteriores a `/v1/` (salvo las excluidas), enviar **`X-RUC`** igual al RUC del certificado registrado.
4. **Crear** el comprobante deseado (`POST` correspondiente); la API genera XML, valida y devuelve `claveAcceso` y estado inicial.
5. **Enviar** al SRI (`POST .../enviar`) y, cuando corresponda, **autorizar** (`POST .../autorizar`). Ambas operaciones son **asíncronas** en backend: la respuesta indica encolado / estado actual.
6. **Consultar** estado y metadatos (`GET .../{claveAcceso}`) o listar (`GET /v1/comprobantes`).
7. Opcional: **descargar RIDE en PDF** (`GET .../ride.pdf`).

El ambiente SRI (pruebas/producción) lo define el servidor con `SRI_AMBIENTE` y las URLs SOAP `SRI_RECEPCION_URL` / `SRI_AUTORIZACION_URL`.

## Comprobantes electrónicos

Base: **`/v1/comprobantes`**

Todas requieren `X-RUC` y cuerpo JSON según el DTO de cada tipo (validación Bean Validation en servidor).

| Método | Ruta | Descripción | Código HTTP |
|--------|------|-------------|-------------|
| `POST` | `/facturas` | Crea factura; genera y persiste XML. | `201` |
| `POST` | `/notas-credito` | Crea nota de crédito. | `201` |
| `POST` | `/notas-debito` | Crea nota de débito. | `201` |
| `POST` | `/retenciones` | Crea comprobante de retención. | `201` |
| `POST` | `/guias-remision` | Crea guía de remisión. | `201` |
| `POST` | `/liquidaciones-compra` | Crea liquidación de compra. | `201` |
| `POST` | `/{claveAcceso}/enviar` | Encola envío/recepción al SRI. | `202` |
| `POST` | `/{claveAcceso}/autorizar` | Encola solicitud de autorización (solo si estado es `RECIBIDA` o `EN_PROCESO`). | `202` |
| `GET` | `/{claveAcceso}` | Detalle del comprobante del RUC del contexto. | `200` |
| `GET` | `/{claveAcceso}/ride.pdf` | PDF RIDE (binario `application/pdf`). | `200` |
| `GET` | `/` | Lista comprobantes del RUC; filtros opcionales en query. | `200` |

### Query parameters del listado

- `estado` (opcional): valor del enum `EstadoComprobante` (ver más abajo).
- `tipo` (opcional): valor del enum `TipoComprobante` (`FACTURA`, `LIQUIDACION_COMPRA`, `NOTA_CREDITO`, `NOTA_DEBITO`, `GUIA_REMISION`, `RETENCION`).

Ejemplo: `GET /v1/comprobantes?estado=AUTORIZADO&tipo=FACTURA`

### Respuestas JSON principales

**Creación** (`CreateComprobanteResponse`):

- `id`, `tipo`, `claveAcceso`, `estado`

**Consulta / ítem de listado** (`ComprobanteResponse`):

- `id`, `tipo`, `claveAcceso`, `estado`, `ambiente`, `ruc`, `serie`, `secuencial`, `fechaEmision`

**Operación SRI** (`SriOperacionResponse`):

- `claveAcceso`, `estadoActual`, `mensaje`

### Estados del comprobante (`EstadoComprobante`)

Valores posibles (útil para UI y polling): `CREADO`, `FIRMADO`, `ENVIANDO`, `RECIBIDA`, `DEVUELTA`, `AUTORIZANDO`, `AUTORIZADO`, `NO_AUTORIZADO`, `EN_PROCESO`, `ERROR`.

Reglas destacables para autorización: solo se acepta `autorizar` si el estado es `RECIBIDA` o `EN_PROCESO`; en otros casos puede devolverse error de negocio (`400`).

### Normalización y catálogos en el XML

Los generadores y la capa de validación normalizan códigos de negocio del XML (formas de pago, impuestos, identificación, código porcentaje IVA, etc.) frente a catálogos persistidos (`sri_catalog_item` y catálogo fiscal). Si necesita flexibilidad en despliegue, revise también los endpoints de catálogo de esta API.

## Firma electrónica

### Registrar credencial P12

- **`POST /v1/signature/credentials/p12`**
- **No** enviar `X-RUC` (ruta excluida del filtro; el RUC va en el cuerpo).

Cuerpo (`RegisterSignatureCredentialRequest`):

| Campo | Obligatorio | Descripción |
|-------|-------------|-------------|
| `ruc` | Sí | 13 dígitos. |
| `razonSocial` | Sí | Razón social asociada. |
| `providerCode` | Sí | Código de proveedor (p. ej. `P12_GENERIC`; ver README para lista). |
| `signatureProfile` | Sí | `XADES_BES` o `XMLDSIG_ENVELOPED`. |
| `certificateAlias` | No | Alias en el keystore; puede ir vacío según caso. |
| `password` | Sí | Contraseña del archivo P12. |
| `p12Base64` | Sí | Contenido del `.p12`/`.pfx` codificado en Base64. |

Respuesta (`RegisterSignatureCredentialResponse`): `credentialId`, `ruc`, `providerCode`, `certificateAlias`, `certFingerprintSha256`, `certNotAfter`.

**Nota operativa:** en el entregable actual la firma backend plenamente cableada para uso general es **`P12_GENERIC`**; otros proveedores PKCS#11 o remoto pueden requerir configuración adicional en el servidor.

## Catálogo SRI (fichas auxiliares / RIDE)

Base: **`/v1/catalogs/sri`**

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/kinds` | Lista los nombres de tipo de catálogo disponibles. |
| `GET` | `/` | Lista ítems activos; query **`kind`** obligatorio (`SriCatalogKind`). |
| `POST` | `/` | Alta/actualización (`UpsertSriCatalogItemRequest`). |
| `PATCH` | `/deactivate` | Baja lógica (`DeactivateSriCatalogItemRequest`). |

Valores de `SriCatalogKind`: `FORMA_PAGO`, `IVA_CODIGO_PORCENTAJE`, `COMPENSACION`, `TIPO_COMPROBANTE`, `TIPO_EMISION`, `TIPO_AMBIENTE`, `TIPO_IDENTIFICACION`, `CODIGO_IMPUESTO`.

Requiere **`X-RUC`** (credencial activa para ese RUC).

## Catálogo fiscal (IVA / retención)

Base: **`/v1/catalogs/tax`**

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/` | Lista por tipo; query **`type`** = `IVA` o `RETENCION`. |
| `POST` | `/` | Alta/actualización (`UpsertTaxCatalogValueRequest`: `catalogType`, `mainCode`, `auxCode`, `rate`, `validFrom`, `validTo` opcional, `description` opcional). |

Requiere **`X-RUC`**.

## Errores (resto de la API)

Para la mayoría de excepciones de aplicación, Spring devuelve **RFC 7807** (`application/problem+json`) con `ProblemDetail`: título, detalle y código HTTP (`404` recurso no encontrado, `400` validación o negocio, `500` error interno genérico).

Ejemplo de validación: título `Error de validacion` y `detail` con lista de campos.

## Integración práctica (checklist cliente)

- Cliente HTTP con soporte de encabezados personalizados.
- Persistir localmente `claveAcceso` devuelta en creación; es la clave de correlación con el SRI y con esta API.
- Tras `enviar` / `autorizar`, implementar **reintentos con backoff** al consultar estado (operaciones asíncronas).
- Para PDF RIDE, tratar la respuesta como **binario** (`Accept` acorde; respuesta `application/pdf`).
- Codificar el P12 en Base64 de forma segura (memoria, no loguear el payload completo).

## Referencias en el repositorio

- Arranque local, Docker y variables de entorno: [README.md](../README.md).
- Contratos y ejemplos en anotaciones OpenAPI de `ComprobantesController` (factura, liquidación de compra).
- Filtro de acceso: `ec.gob.sri.facturacion.api.security.RucAccessFilter`.
