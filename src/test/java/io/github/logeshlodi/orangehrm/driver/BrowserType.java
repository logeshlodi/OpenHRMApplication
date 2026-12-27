package io.github.logeshlodi.orangehrm.driver;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** The browsers this framework knows how to start. */
public enum BrowserType {
    CHROME, FIREFOX, EDGE;

    public static BrowserType from(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            String known = Arrays.stream(values()).map(b -> b.name().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Unknown browser '" + name + "'. Use one of: " + known, e);
        }
    }
}
