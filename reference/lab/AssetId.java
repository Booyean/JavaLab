package lab;

import java.util.Locale;
import java.util.Objects;

public record AssetId(String value) {
    public AssetId {
        Objects.requireNonNull(value, "value");
        value = value.strip().toUpperCase(Locale.ROOT);
        if (!value.matches("[A-Z][A-Z0-9-]*")) {
            throw new IllegalArgumentException("Invalid asset ID: " + value);
        }
    }
}
