# Validaciones cliente para evitar el error ARCHIVO NO CUMPLE ESTRUCTURA XML en comprobantes electrónicos del SRI

## Resumen ejecutivo

Este reporte resume las validaciones publicadas por el entity["organization","Servicio de Rentas Internas","ecuador tax agency"] para comprobantes electrónicos bajo esquema off-line y las traduce a una lista de controles cliente que conviene ejecutar **antes** de invocar los web services. En la documentación oficial vigente, los rechazos de “estructura XML” aparecen sobre todo como recepción `DEVUELTA` con identificador **35 `DOCUMENTO INVÁLIDO`** y detalle XSD del tipo `cvc-*`; muy cerca de ese grupo están **36 `Versión esquema descontinuada`**, **48 `Esquema XSD no existe`**, **58 `Error en la estructura de clave acceso`** y **67 `Fecha inválida`**. El SRI además documenta que el orden de validación de su plataforma empieza por **tamaño/estructura XML/esquema activo/XML bien formado**, luego valida emisor, unicidad, firma y verificaciones adicionales. citeturn24view1turn8view3turn11view0

La conclusión práctica es sencilla: para reducir casi a cero los rechazos por estructura, tu cliente debe validar **cinco capas** antes de enviar: **selección correcta de esquema y versión**, **well-formed XML + XSD**, **coherencia de `infoTributaria` y `claveAcceso`**, **reglas de negocio mínimas por tipo de comprobante**, y **firma XAdES-BES localmente verificable**. Si haces eso, la mayoría de devoluciones de recepción se convierten en errores detectados localmente y no en fallos SOAP tardíos. citeturn43view1turn14view0turn25view1turn25view4turn25view5

El alcance de este informe cubre **factura, nota de crédito, nota de débito, comprobante de retención y guía de remisión**. Como no especificaste variantes concretas, el checklist está centrado en los **esquemas base** y marca explícitamente dónde debes ramificar si emites variantes especiales como **factura comercial negociable, combustibles, rubros de terceros, factura sustitutiva de guía, RIMPE, grandes contribuyentes, devolución automática de IVA, máquina fiscal, materiales de construcción o transporte comercial**. Esas variantes agregan nodos o reglas obligatorias y no deben tratarse como si fueran el XML base. citeturn37view0turn43view1

## Alcance normativo y fuentes oficiales

La fuente técnica principal hoy es la **Ficha Técnica de Comprobantes Electrónicos Esquema Off-line versión 2.32**, actualizada en octubre/noviembre de 2025, y el portal oficial de **Facturación Electrónica**, que publica la ficha, los paquetes XSD/XML por tipo documental y guías complementarias. El portal también indica las versiones publicadas por tipo de comprobante, y la ficha documenta la secuencia de validación del SRI, los errores devueltos, los ejemplos SOAP y los anexos con formatos XML. citeturn37view0turn43view1

En términos de versiones publicadas por el portal oficial, debes considerar estos conjuntos como “universo soportado” hasta donde el portal los expone públicamente. Cualquier valor de `version` fuera de este conjunto debe tratarse como riesgo alto de error **36** o **48**. citeturn43view1turn8view3

| Tipo documental | Elemento raíz esperado | Versiones publicadas en portal | Observación operativa |
|---|---|---|---|
| Factura | `/factura` | `1.0.0`, `1.1.0`, `2.0.0`, `2.1.0` citeturn43view1turn9view2 | En `2.1.0` la ficha permite de 2 a 6 decimales en `cantidad` y `precioUnitario`. citeturn9view2turn22view2 |
| Nota de crédito | `/notaCredito` | `1.0.0`, `1.1.0` citeturn43view1turn35view1 | Tiene nodos de documento modificado y motivo. citeturn27view0turn39view3 |
| Nota de débito | `/notaDebito` | `1.0.0` citeturn43view1turn35view2 | Tiene `motivos` y `pagos` como parte de la estructura base. citeturn27view1turn27view4 |
| Guía de remisión | `/guiaRemision` | `1.0.0`, `1.1.0` citeturn43view1turn36view0 | Debe validar fechas de transporte y destinatarios. citeturn27view2turn21view5 |
| Comprobante de retención | `/comprobanteRetencion` | `1.0.0`, `2.0.0` citeturn43view1turn35view0turn35view4 | En `2.0.0` se reporta estructura ATS con `docsSustento/docSustento`. citeturn23view1turn27view6 |
| Envío por lote | `/lote` | `1.0.0` citeturn36view2 | Solo aplica si usas envío por lotes; no debes mezclarlo con el envío individual a `validarComprobante`. citeturn24view1turn36view2 |

Un punto importante para identificación: el portal oficial advierte que los **RUC de sociedades privadas, públicas y personas naturales extranjeras sin cédula no tienen una validación algorítmica específica dispuesta por el SRI**. En otras palabras, para esos casos no conviene inventar un verificador cliente; conviene validar **longitud/tipo/carácter** y, cuando necesites alta confianza, contrastar con los servicios o catastros oficiales del SRI. citeturn43view0turn43view3turn11view0

## Checklist priorizado de validaciones cliente

La tabla siguiente está ordenada desde lo más crítico para evitar una devolución temprana por “estructura XML” hasta reglas de negocio y firma que, aunque no siempre disparan el mismo texto de error, sí terminan en rechazo del ciclo recepción/autorización. Las rutas son referenciales en estilo XPath para que puedas traducirlas a cualquier lenguaje. citeturn11view0turn24view1

| Regla | Descripción | Ruta XSD / ejemplo | Severidad |
|---|---|---|---|
| Selección del esquema activo | Fija **tipo documental + versión** antes de serializar. No permitas `version` fuera del set oficial publicado por el portal, porque el SRI devuelve 36 `Versión esquema descontinuada` o 48 `Esquema XSD no existe`. citeturn43view1turn8view3 | `/<raiz>/@version` | Bloqueante |
| Raíz exacta y atributos fijos | La raíz debe ser exactamente `factura`, `notaCredito`, `notaDebito`, `guiaRemision` o `comprobanteRetencion`, con `id="comprobante"` y la `version` correcta. Los ejemplos base del SRI muestran raíces **sin namespace por defecto** y sin `xsi:schemaLocation`; los namespaces explícitos aparecen en la firma y en SOAP. citeturn9view2turn35view1turn35view2turn36view0turn35view4turn9view4 | Ej.: `<factura id="comprobante" version="2.1.0">` | Bloqueante |
| XML bien formado en UTF-8 | Serializa en `UTF-8`, con XML 1.0, sin caracteres inválidos ni entidades mal escapadas. El glosario de la ficha advierte expresamente que `&` debe emitirse como `&amp;`, caso contrario el comprobante será rechazado por mal estructurado. citeturn25view1turn40view0 | `<?xml version="1.0" encoding="UTF-8"?>` | Bloqueante |
| Orden exacto de elementos | Valida la **secuencia** de nodos contra el XSD, no solo la presencia. El ejemplo oficial de error 35 muestra un caso de orden incorrecto: apareció `totalSinImpuestos` donde se esperaba `fechaEmisionDocSustento`. citeturn24view1turn39view2 | Ej.: `docSustento/fechaEmisionDocSustento` antes de totales | Bloqueante |
| `infoTributaria` completo | Exige siempre `ambiente`, `tipoEmision`, `razonSocial`, `ruc`, `claveAcceso`, `codDoc`, `estab`, `ptoEmi`, `secuencial`, `dirMatriz`; `nombreComercial` solo cuando corresponda. Esta estructura común se repite en los formatos oficiales. citeturn35view0turn35view1turn36view0turn35view4 | `/*/infoTributaria/*` | Bloqueante |
| `codDoc` coherente con el tipo | `01` factura, `04` nota de crédito, `05` nota de débito, `06` guía de remisión, `07` comprobante de retención. No permitas que el `codDoc` contradiga la raíz o el tipo interno de tu modelo. citeturn8view1 | `/infoTributaria/codDoc` | Bloqueante |
| `ambiente` y `tipoEmision` válidos | `ambiente` debe ser `1` pruebas o `2` producción. En esquema off-line el `tipoEmision` oficial documentado es **solo `1` emisión normal**. citeturn13view0turn14view0 | `/infoTributaria/ambiente`, `/infoTributaria/tipoEmision` | Bloqueante |
| Serie y secuencial con padding | `estab` y `ptoEmi` deben ser numéricos de **3 dígitos**; `secuencial`, numérico de **9 dígitos**. En clave de acceso también deben ir con longitud completa; si no completas los 9 dígitos del secuencial, la clave queda mal conformada. citeturn14view0turn22view3 | `/infoTributaria/estab`, `/ptoEmi`, `/secuencial` | Bloqueante |
| Unicidad de numeración | Controla internamente la unicidad de `codDoc + estab + ptoEmi + secuencial`. El reglamento establece serie de 15 dígitos y el SRI devuelve 45 `Secuencial registrado` cuando ya existe; además el manual del facturador recuerda que la secuencialidad y no duplicidad son responsabilidad del emisor. citeturn44view0turn8view3turn38search2turn40view0 | Clave compuesta interna | Bloqueante |
| Reglas de serie y punto de emisión | El reglamento dispone que cada establecimiento puede tener uno o más puntos de emisión y que a cada punto se le asigna un secuencial que inicia en `001`. Úsalo como regla de inicialización y control de rollover. citeturn44view0 | `001-001-000000001` | Alta |
| `claveAcceso` de 49 dígitos | Genera y valida cliente: fecha `ddmmaaaa`, tipo de comprobante, RUC, ambiente, serie, secuencial, código numérico, tipo de emisión y dígito verificador módulo 11. El SRI valida unicidad y buena formación de la clave. citeturn14view0turn11view0 | `/infoTributaria/claveAcceso` | Bloqueante |
| `claveAcceso` coherente con el XML | Recalcula cliente que la clave codifique exactamente los datos visibles del comprobante. El SRI devuelve 58 `Error en la estructura de clave acceso` cuando sus componentes difieren del comprobante. citeturn11view0 | Fecha, `codDoc`, RUC, ambiente, serie, secuencial, tipoEmision | Bloqueante |
| Reenvío con la misma numeración | Si el comprobante sale rechazado por inconsistencia corregible, el SRI indica reenviarlo con la **misma clave de acceso y el mismo secuencial**. Excepción: código 70, donde no debes reenviar ni regenerar otra clave hasta obtener respuesta. citeturn13view5turn11view0 | Política de reintento | Alta |
| Nodos obligatorios por tipo | Factura requiere `infoFactura` y `detalles`; nota de crédito, `infoNotaCredito` + `detalles`; nota de débito, `infoNotaDebito` + `motivos`; guía, `infoGuiaRemision` + `destinatarios`; retención v1.0.0, `infoCompRetencion` + `impuestos`; retención v2.0.0, `infoCompRetencion` + `docsSustento`. citeturn22view3turn27view0turn27view1turn27view2turn35view0turn27view6 | Según raíz | Bloqueante |
| Documento modificado o sustento | En nota de crédito y nota de débito debes validar `codDocModificado`, `numDocModificado`, `fechaEmisionDocSustento`; en retención ATS debes validar `codSustento`, `codDocSustento`, `numDocSustento`, `fechaEmisionDocSustento`. citeturn39view0turn39view1turn39view2turn22view4 | `/infoNotaCredito/*`, `/infoNotaDebito/*`, `/docsSustento/docSustento/*` | Bloqueante |
| Fechas del documento | En los XML base del comprobante, las fechas de emisión y sustento se documentan como `dd/mm/aaaa`; en retención ATS, `periodoFiscal` es `mm/aaaa`. La respuesta de autorización del SRI usa un timestamp ISO con zona horaria. citeturn22view3turn21view1turn22view4turn21view0 | `fechaEmision`, `fechaEmisionDocSustento`, `periodoFiscal`, `fechaAutorizacion` | Bloqueante |
| Fecha de transporte en guía | La guía debe validar que `fechaIniTransporte` no sea menor a la fecha de emisión; el SRI documenta el error 82 para ese caso. citeturn27view2turn21view5turn11view0 | `/infoGuiaRemision/fechaIniTransporte` | Alta |
| Tipos de identificación | Implementa los códigos oficiales: `04` RUC, `05` cédula, `06` pasaporte, `07` consumidor final, `08` identificación del exterior. Para consumidor final, la identificación es `9999999999999`. En notas de crédito, débito y retenciones, el receptor/sujeto retenido debe identificarse obligatoriamente con su tipo real; no aplica `07`. citeturn13view0turn13view2turn13view3 | `tipoIdentificacion*` | Bloqueante |
| Formato de identificación | Cédula: 10 dígitos y verificador correcto; el propio SRI usa la advertencia 62 para cédulas con dígito verificador incorrecto. RUC emisor: 13 dígitos. Para RUC de sociedades/públicas/extranjeras sin cédula, el portal dice que no existe algoritmo oficial general, así que debes validar estructura básica y, si hace falta, contrastar contra catastro/servicios del SRI. citeturn9view1turn43view0turn11view0 | `identificacionComprador`, `identificacionSujetoRetenido`, `ruc` | Alta |
| Formato numérico y decimales | Usa representación decimal XML con **punto**, no coma. Los ejemplos oficiales muestran `50.00`, `12.00`, `218.09`. La ficha además documenta que en 1.0.0 se usan dos decimales y en 1.1.0 seis decimales; factura 2.1.0 permite de 2 a 6 decimales en `cantidad` y `precioUnitario`. citeturn22view2turn20view6turn40view0turn9view2 | `cantidad`, `precioUnitario`, `tarifa`, `valor`, `baseImponible` | Bloqueante |
| Coherencia aritmética | Recalcula sumas de detalle, descuentos, bases, impuestos, retenciones y totales. El SRI devuelve 52 `Error en diferencias` cuando detecta inconsistencias de cálculo. citeturn9view0turn40view0 | Totales del documento | Bloqueante |
| Catálogos tributarios fechados | Para `codigo`, `codigoPorcentaje`, `codigoRetencion`, `porcentajeRetener` y `tarifa`, valida contra los **catálogos oficiales vigentes por fecha de emisión**. La ficha 2.32 muestra que las tablas 17, 18 y 20 han sido actualizadas en múltiples versiones; además en 2026 el SRI publicó nuevos porcentajes de retención de renta aplicables desde el 1 de marzo. No hardcodes una sola tabla inmutable. citeturn37view0turn42search2turn42search0turn32search5 | `impuestos/impuesto/*`, `retenciones/retencion/*`, `docsSustento/docSustento/impuestosDocSustento/*` | Bloqueante |
| IVA según vigencia real | La página informativa vigente del SRI indica IVA general **0% y 13%**, y **5%** para materiales de construcción, además de tarifas temporales o sectoriales en ciertos períodos. Para XML eso obliga a una validación **date-effective** de `tarifa` y `codigoPorcentaje`, no solo “valor permitido”. citeturn33view0 | `tarifa`, `codigoPorcentaje` | Alta |
| Firma obligatoria XAdES-BES | Todo comprobante debe estar firmado bajo **XAdES-BES**, esquema **1.3.2**, codificación UTF-8 y firma **enveloped**. No envíes XML sin firma, porque el parámetro de recepción es el archivo XML firmado por el contribuyente. citeturn25view1turn24view1 | Nodo `ds:Signature` | Bloqueante |
| Estructura mínima de firma | Reproduce la estructura operativa del anexo oficial: `xmlns:ds="http://www.w3.org/2000/09/xmldsig#"` y `xmlns:etsi="http://uri.etsi.org/01903/v1.3.2#"`, con `KeyInfo` conteniendo al menos el certificado en base64. La ficha explica que la firma protege el comprobante, `SignedProperties` y el certificado incluido en `KeyInfo`. citeturn9view4turn25view4turn28search5 | `/*/ds:Signature` | Bloqueante |
| Algoritmos de firma publicados | El ejemplo vigente del SRI sigue mostrando `CanonicalizationMethod = c14n 20010315`, `SignatureMethod = rsa-sha1` y `DigestMethod = sha1`. Si tu biblioteca usa otros URIs por defecto, debes probarlos explícitamente en certificación y no asumir compatibilidad automática. citeturn9view4turn28search0turn28search5 | `SignedInfo/CanonicalizationMethod`, `SignatureMethod`, `DigestMethod` | Alta |
| Verificación local de la firma | Antes del SOAP, verifica localmente: que esté firmado el **nodo comprobante**, que la firma corresponda al contenido, que la fecha de firma no sea futura, que el certificado no esté revocado/expirado y que el certificado contenga el RUC esperado. La ficha técnica lo recomienda expresamente en sus preguntas frecuentes. citeturn25view5turn40view0 | Validación criptográfica local | Bloqueante |
| Texto libre sin caracteres conflictivos | Si tienes campos de texto libre muy abiertos (`descripcion`, `razonSocial*`, `campoAdicional`, etc.), limpia caracteres extraños y escapa XML. La ficha indica que varias “firmas inválidas” se originan en caracteres extraños en campos de descripción o texto. citeturn40view0 | Campos alfanuméricos | Alta |
| Envío individual vs lote | Si llamas `validarComprobante`, envía el **XML firmado individual**; si trabajas por lote, usa el root `<lote version="1.0.0">` con `<comprobante><![CDATA[COMPROBANTE]]>`. No mezcles ambos formatos. citeturn10view0turn36view2 | `validarComprobante(byte[] xml)` vs `<lote>` | Bloqueante |
| Estado y autorización del emisor | Antes del primer envío en producción, valida que el emisor esté autorizado, que el RUC esté activo y que el establecimiento/punto usado esté habilitado. El SRI publica validación de emisor y en su orden de validación incluye RUC activo, establecimiento activo y autorización activa para emitir. citeturn43view2turn43view3turn11view0 | Pre-check externo | Alta |

Además del checklist anterior, conviene mapear explícitamente los estados y errores SOAP/WS en tu cliente, para que el usuario vea un diagnóstico útil y no un “XML inválido” genérico. citeturn24view1turn24view2turn8view3turn11view0

| Fase | Estado / código | Significado oficial | Acción cliente recomendada |
|---|---|---|---|
| Recepción | `RECIBIDA` | El comprobante superó recepción; todavía falta revisar autorización. citeturn24view1 | Consultar `autorizacionComprobante` con la clave de acceso. |
| Recepción | `DEVUELTA` + `35` | `DOCUMENTO INVÁLIDO`; normalmente violación XSD/orden/estructura. citeturn24view1 | Mostrar `informacionAdicional` completa y bloquear reenvío hasta corregir. |
| Recepción | `36` | Versión de esquema descontinuada. citeturn8view3 | Cambiar `version` y/o XSD activo. |
| Recepción | `43` | Clave de acceso ya registrada. citeturn8view3 | Consultar si ya fue autorizada; no regenerar si fue el mismo comprobante. |
| Recepción | `45` | Secuencial ya registrado. citeturn8view3turn40view0 | Corregir control de numeración; evitar duplicados por establecimiento/punto/tipo. |
| Autorización | `39` | Firma inválida. citeturn8view3 | Volver a firmar y validar localmente nodo firmado, digest, KeyInfo y RUC del certificado. |
| Autorización | `40` | Error en el certificado / X509. citeturn8view3 | Revisar certificado cargado, formato y cadena. |
| Autorización / emisor | `52` | Error en diferencias. citeturn9view0turn40view0 | Recalcular subtotales, impuestos y totales. |
| Autorización | `58` | Estructura de clave de acceso inconsistente con el comprobante. citeturn11view0 | Recalcular clave desde el XML visible. |
| Recepción | `67` | Fecha inválida. citeturn11view0 | Rechazar localmente formatos distintos de `dd/mm/aaaa` o `mm/aaaa` según nodo. |
| Recepción | `70` | Clave de acceso en procesamiento. citeturn11view0 | **No reenviar** ni regenerar otra clave; esperar respuesta, hasta 24 horas. |
| Recepción | `82` | Fecha de inicio de transporte menor a fecha de emisión de guía. citeturn11view0 | Corregir fechas de guía. |
| Advertencia | `60` | El proceso fue realizado en ambiente de pruebas. citeturn9view1turn24view2 | No es error; muestra banner no tributario. |
| Advertencia | `62` | Identificación incorrecta. citeturn9view1 | Validar cédula / identificación antes de enviar. |
| Advertencia | `68` | Documento sustento no existe como electrónico. citeturn9view1 | Validar existencia/autorización del documento relacionado. |
| Consulta | `99` | Error al consultar datos o fecha fuera de rango / sin datos. citeturn10view2 | Revisar clave consultada, ventana temporal o estado real en SRI. |

## Ejemplos de XML inválido y válido

**Ejemplo de raíz incompleta o atributo obligatorio omitido**

```xml
<!-- Inválido -->
<?xml version="1.0" encoding="UTF-8"?>
<factura version="2.1.0">
  <infoTributaria>...</infoTributaria>
</factura>
```

```xml
<!-- Válido -->
<?xml version="1.0" encoding="UTF-8"?>
<factura id="comprobante" version="2.1.0">
  <infoTributaria>...</infoTributaria>
</factura>
```

Los formatos oficiales muestran que la raíz base lleva `id="comprobante"` y `version="..."`; omitir `id` o usar una raíz distinta de la publicada es una causa típica de rechazo estructural. citeturn9view2turn35view1turn35view2turn36view0turn35view4

**Ejemplo de orden de nodos incorrecto en documento de sustento**

```xml
<!-- Inválido -->
<docSustento>
  <codSustento>10</codSustento>
  <codDocSustento>01</codDocSustento>
  <numDocSustento>001001000000123</numDocSustento>
  <totalSinImpuestos>100.00</totalSinImpuestos>
  <fechaEmisionDocSustento>15/03/2026</fechaEmisionDocSustento>
</docSustento>
```

```xml
<!-- Válido -->
<docSustento>
  <codSustento>10</codSustento>
  <codDocSustento>01</codDocSustento>
  <numDocSustento>001001000000123</numDocSustento>
  <fechaEmisionDocSustento>15/03/2026</fechaEmisionDocSustento>
  <totalSinImpuestos>100.00</totalSinImpuestos>
</docSustento>
```

La ficha técnica trae exactamente un ejemplo de error 35 donde `totalSinImpuestos` aparece cuando el XSD esperaba `fechaEmisionDocSustento`. Ese patrón es el síntoma más clásico de “el XML tiene los nodos, pero en el orden equivocado”. citeturn24view1turn39view2

**Ejemplo de padding incorrecto en establecimiento, punto de emisión y secuencial**

```xml
<!-- Inválido -->
<infoTributaria>
  <estab>1</estab>
  <ptoEmi>1</ptoEmi>
  <secuencial>123</secuencial>
</infoTributaria>
```

```xml
<!-- Válido -->
<infoTributaria>
  <estab>001</estab>
  <ptoEmi>001</ptoEmi>
  <secuencial>000000123</secuencial>
</infoTributaria>
```

El SRI documenta `estab` y `ptoEmi` con 3 dígitos y `secuencial` con 9, y advierte que si el secuencial no completa su longitud, la clave de acceso queda mal conformada. El reglamento además vincula esa serie a la numeración `001-001-000000123`. citeturn22view3turn14view0turn44view0

**Ejemplo de caracteres XML y representación decimal**

```xml
<!-- Inválido -->
<razonSocialComprador>PAZ & MIÑO</razonSocialComprador>
<tarifa>12,00</tarifa>
```

```xml
<!-- Válido -->
<razonSocialComprador>PAZ &amp; MIÑO</razonSocialComprador>
<tarifa>12.00</tarifa>
```

La ficha advierte expresamente que `&` debe escaparse como `&amp;`. Para importes y tasas, los ejemplos oficiales usan punto decimal (`12.00`, `50.00`, `218.09`), y la validación XSD falla fácilmente cuando se serializa con puntuación local. citeturn40view0turn22view2turn20view6

## Flujo recomendado de validación

El propio SRI publica este orden macro de validación en su backend: **validación XML** → **validación del emisor** → **validación de unicidad** → **validación de firma** → **verificaciones adicionales** → **validación de diferencias**. La recomendación de arquitectura cliente es reproducir ese orden, pero empujando la mayor cantidad posible de fallos a la fase local para que el SOAP solo procese XML ya limpio. citeturn11view0turn25view5

```mermaid
flowchart TD
    A[Seleccionar tipo, versión y variante] --> B[Construir modelo del comprobante]
    B --> C[Validar reglas de negocio mínimas]
    C --> D[Serializar XML 1.0 en UTF-8]
    D --> E[Validar well-formed XML]
    E --> F[Validar contra XSD exacto]
    F --> G[Validar infoTributaria y claveAcceso]
    G --> H[Validar numeración y unicidad local]
    H --> I[Recalcular impuestos y totales]
    I --> J[Firmar XAdES-BES enveloped]
    J --> K[Verificar localmente firma, certificado y RUC]
    K --> L[Invocar validarComprobante]
    L --> M{Estado recepción}
    M -- DEVUELTA --> N[Interpretar identificador e informacionAdicional]
    N --> O[Corregir y reenviar misma clave/secuencial]
    M -- RECIBIDA --> P[Invocar autorizacionComprobante]
    P --> Q{Estado autorización}
    Q -- AUTORIZADO --> R[Persistir XML autorizado y RIDE]
    Q -- RECHAZADO --> S[Corregir según mensajes]
    M -- 70 en proceso --> T[No reenviar; esperar resultado]
```

Ese flujo es una adaptación directa del orden oficial del SRI, del contrato `validarComprobante(byte[] xml)` para recepción y de `autorizacionComprobante(claveAccesoComprobante)` para autorización. También respeta la nota oficial de **reenviar con la misma clave y secuencial** cuando el error es corregible, excepto cuando la clave está aún en procesamiento. citeturn10view0turn10view1turn24view1turn11view0turn13view5

```mermaid
sequenceDiagram
    participant Cliente
    participant Recepcion as WS Recepción SRI
    participant Autorizacion as WS Autorización SRI

    Cliente->>Recepcion: validarComprobante(xml firmado)
    Recepcion-->>Cliente: RECIBIDA o DEVUELTA + mensajes

    alt RECIBIDA
        Cliente->>Autorizacion: autorizacionComprobante(claveAcceso)
        Autorizacion-->>Cliente: AUTORIZADO o RECHAZADO + mensajes
    else DEVUELTA
        Cliente->>Cliente: Parsear identificador / informacionAdicional
        Cliente->>Cliente: Corregir XML / firma / catálogos
    end
```

A nivel de implementación, el orden más robusto es: **catálogos vigentes por fecha** → **modelo e identificación** → **XSD** → **cálculos** → **claveAcceso** → **firma** → **verificación local de firma** → **SOAP**. Si inviertes eso y firmas antes de congelar el XML, terminas provocando 39 `Firma inválida`; si serializas antes de validar catálogos/fechas/decimales, terminas provocando 35, 52, 58 o 67. citeturn25view4turn9view0turn11view0turn40view0

## Mapa de entidades y campos clave

La siguiente tabla resume los nodos y campos que más conviene modelar explícitamente en tu dominio interno, porque son los que más participan en errores de estructura, coherencia de clave o reglas de negocio. citeturn22view3turn35view1turn35view2turn36view0turn35view4

| Nodo / campo | Significado | Formato / valores | Dónde aplica |
|---|---|---|---|
| `/<raiz>` | Tipo documental | `factura`, `notaCredito`, `notaDebito`, `guiaRemision`, `comprobanteRetencion` con `id="comprobante"` y `version` oficial. citeturn9view2turn35view1turn35view2turn36view0turn35view4 | Todos |
| `infoTributaria/ambiente` | Ambiente de ejecución | `1` pruebas, `2` producción. citeturn13view0 | Todos |
| `infoTributaria/tipoEmision` | Tipo de emisión | En esquema off-line, `1` emisión normal. citeturn14view0 | Todos |
| `infoTributaria/codDoc` | Código del comprobante | `01`, `04`, `05`, `06`, `07`. citeturn8view1 | Todos |
| `infoTributaria/estab` | Establecimiento | Numérico de 3 dígitos; parte de la serie. citeturn22view3turn44view0 | Todos |
| `infoTributaria/ptoEmi` | Punto de emisión | Numérico de 3 dígitos; parte de la serie. citeturn22view3turn44view0 | Todos |
| `infoTributaria/secuencial` | Número secuencial | Numérico de 9 dígitos; parte de la serie y de la clave. citeturn22view3turn14view0 | Todos |
| `infoTributaria/claveAcceso` | Identificador único / número de autorización off-line | Numérico de 49 dígitos con módulo 11. citeturn14view0turn13view4 | Todos |
| `infoFactura/tipoIdentificacionComprador` y homólogos | Tipo de identificación del receptor | `04`, `05`, `06`, `07`, `08`. citeturn13view0turn22view3 | Factura, NC, ND, guía, retención |
| `infoFactura/identificacionComprador` y homólogos | Identificación del receptor | RUC/cédula/pasaporte/exterior; en consumidor final, `9999999999999`. citeturn13view2turn22view3 | Factura y homólogos |
| `infoNotaCredito/codDocModificado` | Tipo de documento modificado | Se referencia al catálogo de comprobantes. citeturn39view0 | Nota de crédito |
| `infoNotaCredito/numDocModificado` | Número del documento modificado | Debe cumplir el patrón del esquema oficial para documento relacionado. citeturn39view1 | Nota de crédito |
| `infoNotaCredito/fechaEmisionDocSustento` | Fecha del comprobante base | `dd/mm/aaaa`. citeturn39view2 | Nota de crédito |
| `infoNotaCredito/valorModificacion` | Valor de la modificación | Numérico. citeturn39view3 | Nota de crédito |
| `infoNotaDebito/motivos/motivo` | Razón y valor del débito | `razon` + `valor`, más `pagos`. citeturn27view1turn39view5 | Nota de débito |
| `infoGuiaRemision/*` | Datos logísticos del traslado | `dirPartida`, transportista, `fechaIniTransporte`, `fechaFinTransporte`, `placa`. citeturn35view3turn27view2 | Guía de remisión |
| `destinatarios/destinatario/*` | Datos del destinatario | Identificación, razón social, dirección, docs de sustento según caso. citeturn27view5turn36view0 | Guía de remisión |
| `infoCompRetencion/periodoFiscal` | Período retenido | `mm/aaaa`. citeturn27view3turn22view4 | Retención 2.0.0 ATS |
| `docsSustento/docSustento/*` | Documento de sustento de la retención | `codSustento`, `codDocSustento`, `numDocSustento`, `fechaEmisionDocSustento`, impuestos, pagos. citeturn22view4turn27view6 | Retención 2.0.0 ATS |
| `ds:Signature` | Firma electrónica embebida | XAdES-BES 1.3.2, enveloped, con `ds` y `etsi`, `KeyInfo` con certificado. citeturn25view1turn25view4turn9view4 | Todos |

Dos observaciones útiles para modelado. Primero, el **XML base del comprobante no necesita tratarse como documento con namespace por defecto**; en los ejemplos publicados el namespace explícito aparece en la firma y en SOAP, no en la raíz del comprobante. Segundo, algunos campos de documentos relacionados en los PDFs se leen con guiones por OCR aunque la tabla hable de “numérico”; por eso, para esos nodos conviene tomar el **regex exacto del XSD específico de tu tipo/versión** y no solo la tabla textual del PDF. citeturn35view1turn35view2turn36view0turn35view4

## Enlaces y artefactos oficiales

Los recursos siguientes son los que conviene fijar como “fuente de verdad” en tu proyecto. En la interfaz, cada cita actúa como vínculo al recurso oficial correspondiente. citeturn43view1turn37view0

| Recurso oficial | Qué contiene | Uso recomendado |
|---|---|---|
| Portal **Facturación Electrónica** citeturn43view1 | Punto de entrada a ficha técnica, paquetes XSD/XML por tipo, guías y validaciones de información. | Tomarlo como índice maestro de artefactos oficiales. |
| **Ficha Técnica de Comprobantes Electrónicos Esquema Off-line v2.32** citeturn37view0 | Reglas de estructura, catálogos referenciales, errores, SOAP samples, anexos y preguntas técnicas frecuentes. | Fuente principal para checklist y mensajes. |
| **XSD/XML Factura** citeturn43view1 | Paquete oficial para factura versiones 1.0.0, 1.1.0, 2.0.0 y 2.1.0. | Validación local por tipo/versión. |
| **XSD/XML Nota de Crédito** citeturn43view1 | Paquete oficial para nota de crédito 1.0.0 y 1.1.0. | Validación local y pruebas de NC. |
| **XSD/XML Nota de Débito** citeturn43view1 | Paquete oficial para nota de débito 1.0.0. | Validación local y pruebas de ND. |
| **XSD/XML Guía de Remisión** citeturn43view1 | Paquete oficial para guía 1.0.0 y 1.1.0. | Validación local y escenarios de transporte. |
| **XSD/XML Comprobante de Retención** citeturn43view1 | Paquete oficial para retención 1.0.0 y 2.0.0. | Validación local de retención base y ATS. |
| **RecepciónComprobantesOffline WSDL** pruebas/producción citeturn9view5turn16search0 | Endpoint y namespace de recepción. | Generar cliente SOAP y probar `validarComprobante`. |
| **AutorizacionComprobantesOffline WSDL** pruebas/producción citeturn9view5turn16search1 | Endpoint y namespace de autorización. | Consultar `autorizacionComprobante`. |
| Ejemplos SOAP de **recepción** y **autorización** citeturn24view1turn24view2 | Request/response oficiales, estados y mensajes. | Crear fixtures de pruebas y mapping de errores. |
| Servicios de **consulta de estado** y **validez de emisor** citeturn43view3turn43view2 | Validación pública del estado del comprobante y del emisor. | Pre-check operativo en producción y soporte. |
| Página oficial de **IVA** vigente citeturn33view0 | Tarifas informativas vigentes y reglas de aplicación temporal/sectorial. | Alimentar catálogo date-effective de IVA. |
| Boletín oficial de **nuevos porcentajes de retención** de marzo 2026 citeturn42search2 | Cambio reciente de porcentajes de retención de renta. | Evitar hardcode histórico de porcentajes. |
| Recursos oficiales de **retenciones IVA / renta** citeturn42search0turn32search5 | Catálogos y cuadros oficiales publicados por el SRI. | Cargar catálogos externos por vigencia. |
| Catastros / validación de identificación del emisor y receptor citeturn11view0turn43view3 | Contraste de existencia/autorización cuando el algoritmo local no basta. | Verificación complementaria de RUC/estado. |

Lo que **sí** dejaría parametrizado y no hardcodeado en una librería cerrada es esto: **catálogos tributarios con vigencia**, **versiones XSD por tipo**, **variantes por anexo**, **mensajes/códigos SRI**, y **reglas de numeración por establecimiento y punto**. Lo que **no** quedó numéricamente especificado en los extractos oficiales recuperados aquí —por ejemplo, el límite exacto de tamaño del archivo o el regex exacto de algunos nodos heredados de documentos relacionados— debe obtenerse del **XSD oficial concreto** que vayas a compilar en tu pipeline de validación. citeturn11view0turn37view0turn43view1