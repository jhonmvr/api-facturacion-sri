# Checklist certificacion SRI

## Pre-requisitos
- [ ] Credencial de firma activa registrada en `/v1/signature/credentials/p12`
- [ ] Endpoints operan con header `X-RUC` obligatorio
- [ ] XSD oficiales cargados en `src/main/resources/sri/xsd`
- [ ] `VALIDATION_COMPROBANTE_STRICT_XSD=true` en ambiente de certificacion
- [ ] `SRI_AMBIENTE=PRUEBAS`

## Validacion funcional
- [ ] Crear factura valida con `X-RUC` del emisor
- [ ] Verificar validacion local payload/XML antes de persistir
- [ ] Enviar comprobante y recibir `RECIBIDA` o `DEVUELTA` con detalle persistido
- [ ] Autorizar comprobante y persistir respuesta SOAP y estado final
- [ ] Reintentos de autorizacion manejan `EN PROCESO`

## Trazabilidad
- [ ] `sri_recepcion` guarda estado, codigo, mensajes, solicitud_soap, respuesta_soap
- [ ] `sri_autorizacion` guarda estado, codigo, mensajes, solicitud_soap, respuesta_soap
- [ ] Eventos tecnicos de firma/provider registrados

## Catalogos vigentes
- [ ] Catalogos IVA cargados en `/v1/catalogs/tax`
- [ ] Catalogos de retencion cargados en `/v1/catalogs/tax`
- [ ] Validaciones por vigencia (fecha emision) probadas

## Paso a produccion
- [ ] Cambiar `SRI_AMBIENTE=PRODUCCION`
- [ ] Validar endpoint WS de produccion
- [ ] Habilitar monitoreo de errores `DEVUELTA` por codigo
- [ ] Ejecutar smoke test de emision y autorizacion
