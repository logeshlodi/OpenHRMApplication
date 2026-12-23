package com.lodi.orangehrm.driver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Factory pattern: callers ask for "a browser" and get one, local or on a Selenium Grid.
 *
 * <p>Compared with the old {@code CommonFunctions.launchBrowser()}:
 * <ul>
 *   <li>No {@code System.setProperty("webdriver.chrome.driver", ...)}: Selenium Manager finds or
 *       downloads the driver that matches the installed browser.</li>
 *   <li>Headless and window size come from options, so the same test runs on a laptop and in CI.</li>
 *   <li>Setting {@code grid.url} sends the same options to a Grid instead of a local browser.</li>
 * </ul>
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create(BrowserType browser, boolean headless, Optional<String> gridUrl) {
        Capabilities options = options(browser, headless);
        if (gridUrl.isPresent()) {
            return new RemoteWebDriver(toUrl(gridUrl.get()), options);
        }
        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case EDGE -> new EdgeDriver(withOwnProfile((EdgeOptions) options));
        };
    }

    /**
     * Edge on Linux shares one default profile folder, so a second Edge started in parallel exits
     * at once ("Chrome instance exited"). A fresh temporary profile per browser avoids that.
     */
    private static EdgeOptions withOwnProfile(EdgeOptions options) {
        try {
            Path profile = Files.createTempDirectory("edge-profile-");
            profile.toFile().deleteOnExit();
            options.addArguments("--user-data-dir=" + profile);
            return options;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create a temporary Edge profile", e);
        }
    }

    /** Package-private so a unit test can check the options without starting a browser. */
    static Capabilities options(BrowserType browser, boolean headless) {
        return switch (browser) {
            case CHROME -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--window-size=1920,1080", "--disable-search-engine-choice-screen");
                if (headless) {
                    options.addArguments("--headless=new");
                }
                yield options;
            }
            case FIREFOX -> {
                FirefoxOptions options = new FirefoxOptions();
                options.addArguments("--width=1920", "--height=1080");
                if (headless) {
                    options.addArguments("-headless");
                }
                yield options;
            }
            case EDGE -> {
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--window-size=1920,1080");
                if (headless) {
                    options.addArguments("--headless=new");
                }
                yield options;
            }
        };
    }

    private static URL toUrl(String gridUrl) {
        try {
            return new URI(gridUrl).toURL();
        } catch (URISyntaxException | MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("grid.url is not a valid URL: " + gridUrl, e);
        }
    }
}
