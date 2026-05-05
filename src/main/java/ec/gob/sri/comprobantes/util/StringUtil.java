package ec.gob.sri.comprobantes.util;

/**
 * Subconjunto usado por reportes RIDE en el API (el util completo del escritorio incluía Swing).
 */
public final class StringUtil {

    private StringUtil() {
    }

    public static String obtenerDocumentoModificado(String codDoc) {
        if ("01".equals(codDoc)) {
            return "FACTURA";
        }
        if ("04".equals(codDoc)) {
            return "NOTA DE CR\u00c9DITO";
        }
        if ("05".equals(codDoc)) {
            return "NOTA DE D\u00c9BITO";
        }
        if ("06".equals(codDoc)) {
            return "GU\u00cdA REMISI\u00d3N";
        }
        if ("07".equals(codDoc)) {
            return "COMPROBANTE DE RETENCI\u00d3N";
        }
        return null;
    }
}
