package ec.gob.sri.facturacion.domain.xml;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class XmlBuilderSupport {
    private XmlBuilderSupport() {
    }

    public static String tag(String name, String value) {
        return "<" + name + ">" + escape(value) + "</" + name + ">";
    }

    public static String optionalTag(String name, String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return tag(name, value);
    }

    public static String money(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
