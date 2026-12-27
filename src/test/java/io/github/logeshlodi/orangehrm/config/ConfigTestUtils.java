package io.github.logeshlodi.orangehrm.config;

import java.util.Map;
import java.util.Properties;

/** Test helper: builds a {@link Config} from given sources, so unit tests need no real environment. */
public final class ConfigTestUtils {

    private ConfigTestUtils() {
    }

    public static Config of(Properties file, Map<String, String> env, Properties system) {
        return new Config(file, env, system);
    }

    public static String envName(String key) {
        return Config.toEnvName(key);
    }
}
