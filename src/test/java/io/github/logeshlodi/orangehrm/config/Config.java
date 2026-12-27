package io.github.logeshlodi.orangehrm.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * One place to read settings from.
 *
 * <p>Lookup order, first match wins:
 * <ol>
 *   <li>a JVM system property, e.g. {@code -Dbrowser=firefox}</li>
 *   <li>an environment variable, e.g. {@code ORANGEHRM_BROWSER=firefox}</li>
 *   <li>{@code config.properties} on the test classpath (the defaults)</li>
 * </ol>
 *
 * <p>Why: the old project hard-coded a {@code D:\} driver path and the password in a file at the
 * project root. Layered config lets CI, a teammate or a different environment change a value
 * without editing a file, and lets a real password come from a secret store instead of Git.
 */
public final class Config {

    private static final String DEFAULTS_FILE = "config.properties";
    private static final String ENV_PREFIX = "ORANGEHRM_";

    private static final Config INSTANCE = new Config(loadDefaults(), System.getenv(), System.getProperties());

    private final Properties defaults;
    private final Map<String, String> env;
    private final Properties systemProperties;

    Config(Properties defaults, Map<String, String> env, Properties systemProperties) {
        this.defaults = defaults;
        this.env = env;
        this.systemProperties = systemProperties;
    }

    /** The shared, read-only configuration of this run. */
    public static Config get() {
        return INSTANCE;
    }

    public Optional<String> find(String key) {
        String fromSystem = systemProperties.getProperty(key);
        if (isSet(fromSystem)) {
            return Optional.of(fromSystem.trim());
        }
        String fromEnv = env.get(toEnvName(key));
        if (isSet(fromEnv)) {
            return Optional.of(fromEnv.trim());
        }
        String fromFile = defaults.getProperty(key);
        return isSet(fromFile) ? Optional.of(fromFile.trim()) : Optional.empty();
    }

    public String require(String key) {
        return find(key).orElseThrow(() -> new IllegalStateException(
                "Missing setting '" + key + "'. Set -D" + key + "=..., " + toEnvName(key)
                        + "=... or add it to " + DEFAULTS_FILE));
    }

    public boolean flag(String key) {
        return find(key).map(Boolean::parseBoolean).orElse(false);
    }

    public Duration seconds(String key) {
        return Duration.ofSeconds(Long.parseLong(require(key)));
    }

    // Typed accessors keep the setting names in one file.
    public String baseUrl() {
        return require("url");
    }

    public String username() {
        return require("username");
    }

    public String password() {
        return require("password");
    }

    public String browser() {
        return require("browser");
    }

    public boolean headless() {
        return flag("headless");
    }

    /** Extra browser flags, comma separated, e.g. {@code --no-sandbox,--lang=en}. */
    public List<String> browserArgs() {
        return find("browser.args").map(value -> Arrays.stream(value.split(","))
                .map(String::trim).filter(arg -> !arg.isEmpty()).toList()).orElse(List.of());
    }

    public Optional<String> gridUrl() {
        return find("grid.url");
    }

    public Duration explicitWait() {
        return seconds("wait.seconds");
    }

    public Duration pageLoadTimeout() {
        return seconds("pageLoad.seconds");
    }

    public int retryCount() {
        return Integer.parseInt(require("retry.count"));
    }

    /** {@code grid.url} becomes {@code ORANGEHRM_GRID_URL}. */
    static String toEnvName(String key) {
        return ENV_PREFIX + key.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(DEFAULTS_FILE)) {
            if (in == null) {
                throw new IllegalStateException(DEFAULTS_FILE + " is not on the test classpath");
            }
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + DEFAULTS_FILE, e);
        }
    }
}
