# API REST SRI Spring Boot

Proyecto base para emision y trazabilidad de comprobantes electronicos SRI:
- Factura
- Nota de Credito
- Nota de Debito
- Retencion
- Guia de Remision

## Stack
- Java 21
- Spring Boot 3
- PostgreSQL
- Liquibase
- OpenAPI (Swagger UI)
- Testcontainers

## Ejecutar local
```bash
mvn spring-boot:run
```

Variables recomendadas:
- `DB_URL`
- `DB_USER`
- `DB_PASS`
- `DB_SCHEMA` (por defecto `public`)
- `SIGNATURE_MASTER_KEY` (clave maestra para cifrar passwords de credenciales)
- `SIGNATURE_DEFAULT_PROVIDER` (por defecto `P12_GENERIC`)
- `S3_ENABLED`, `S3_BUCKET`, `S3_REGION`, `S3_ENDPOINT`, `S3_ACCESS_KEY`, `S3_SECRET_KEY`

## Error comun en PostgreSQL: `permission denied for schema public`
Si aparece ese error, el usuario de base de datos no tiene permisos sobre el esquema usado por Liquibase.

Opciones:
1. Usar un esquema propio y asignarlo en `DB_SCHEMA`.
2. Conceder permisos al usuario sobre el esquema actual.

Ejemplo SQL (ejecutar con un usuario administrador):
```sql
CREATE SCHEMA IF NOT EXISTS sri AUTHORIZATION sri;
GRANT USAGE, CREATE ON SCHEMA sri TO sri;
ALTER ROLE sri IN DATABASE sri_api SET search_path TO sri;
```

Luego iniciar la app con:
```bash
DB_SCHEMA=sri mvn spring-boot:run
```

Swagger:
- `http://localhost:8080/swagger-ui.html`

## Ejecutar con Docker
```bash
docker compose up --build
```

## Endpoints principales
- `POST /v1/comprobantes/facturas`
- `POST /v1/comprobantes/notas-credito`
- `POST /v1/comprobantes/notas-debito`
- `POST /v1/comprobantes/retenciones`
- `POST /v1/comprobantes/guias-remision`
- `POST /v1/comprobantes/{claveAcceso}/enviar`
- `POST /v1/comprobantes/{claveAcceso}/autorizar`
- `GET /v1/comprobantes/{claveAcceso}`
- `GET /v1/comprobantes?estado=CREADO&tipo=FACTURA`

## Firma electronica por RUC
La firma se resuelve por credencial activa asociada al RUC emisor.

Registrar credencial `.p12/.pfx`:
- `POST /v1/signature/credentials/p12`

Payload ejemplo:
```json
{
  "ruc": "1790012345001",
  "razonSocial": "MI EMPRESA S.A.",
  "providerCode": "P12_GENERIC",
  "signatureProfile": "XADES_BES",
  "certificateAlias": "",
  "password": "clave_del_p12",
  "p12Base64": "MIIK..."
}
```

Proveedores soportados por catalogo:
- `P12_GENERIC`
- `SECURITY_DATA_PKCS11`
- `BCE_PKCS11`
- `UANATACA_PKCS11`
- `ECLIPSOFT_PKCS11`
- `DATIL_PKCS11`
- `REMOTE_PROVIDER`

Notas:
- En este entregable, la firma operativa backend esta habilitada para `P12_GENERIC`.
- Los proveedores PKCS#11 y remoto quedan con adaptadores listos para integrar librerias/API del proveedor.
