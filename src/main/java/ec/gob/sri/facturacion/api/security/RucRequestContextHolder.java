package ec.gob.sri.facturacion.api.security;

public final class RucRequestContextHolder {
    private static final ThreadLocal<String> CURRENT_RUC = new ThreadLocal<>();

    private RucRequestContextHolder() {
    }

    public static void setCurrentRuc(String ruc) {
        CURRENT_RUC.set(ruc);
    }

    public static String getCurrentRuc() {
        return CURRENT_RUC.get();
    }

    public static void clear() {
        CURRENT_RUC.remove();
    }
}
