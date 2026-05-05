package ec.gob.sri.facturacion.infrastructure.signature;

public interface FirmaService {
    FirmaResultado firmar(FirmaRequest request);

    record FirmaRequest(
            String xml,
            String claveAcceso,
            String ruc,
            String razonSocial
    ) {
    }

    record FirmaResultado(
            String xmlFirmado,
            String hashSha256,
            String providerCode,
            String certificateFingerprint,
            SignatureProfile signatureProfile
    ) {
    }
}
