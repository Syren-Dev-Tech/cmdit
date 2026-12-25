package tech.syren_dev.lib.cmdit.binding;

/**
 * Placeholder mapping entry. Example token: "$1".
 */
public record PlaceholderBinding(String token, PlaceholderValueType type, String value, int argIndex, String fallback) {
    public static PlaceholderBinding literal(String token, String value) {
        return new PlaceholderBinding(token, PlaceholderValueType.LITERAL, value, -1, "");
    }

    public static PlaceholderBinding context(String token, String key, String fallback) {
        return new PlaceholderBinding(token, PlaceholderValueType.CONTEXT, key, -1, fallback == null ? "" : fallback);
    }

    public static PlaceholderBinding arg(String token, int index, String fallback) {
        return new PlaceholderBinding(token, PlaceholderValueType.ARG, "", index, fallback == null ? "" : fallback);
    }
}
