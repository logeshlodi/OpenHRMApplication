package io.github.logeshlodi.orangehrm.listeners;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import io.github.logeshlodi.orangehrm.driver.DriverManager;

/**
 * Saves a screenshot and the page HTML to {@code target/screenshots} when a UI test fails, links
 * the screenshot in the TestNG report, and logs the page address and the start of its text. CI
 * uploads that folder, so a red run shows you what the browser saw.
 */
public class ScreenshotOnFailureListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(ScreenshotOnFailureListener.class);
    private static final Path FOLDER = Path.of("target", "screenshots");
    private static final int MAX_TEXT = 1500;

    @Override
    public void onTestFailure(ITestResult result) {
        save(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // A retried failure is reported as "skipped", so keep that picture too.
        if (result.wasRetried()) {
            save(result);
        }
    }

    private void save(ITestResult result) {
        if (!DriverManager.hasDriver()) {
            return;
        }
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName()
                + "-" + System.currentTimeMillis();
        WebDriver driver = DriverManager.driver();
        try {
            Files.createDirectories(FOLDER);
            Path source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Path picture = FOLDER.resolve(name + ".png");
            Files.copy(source, picture, StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(FOLDER.resolve(name + ".html"), driver.getPageSource());
            Reporter.log("<a href='" + picture.toAbsolutePath().toUri() + "'>Screenshot</a>");
            String text = driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ");
            LOG.warn("{} failed on {} showing: {}", result.getName(), driver.getCurrentUrl(),
                    text.length() > MAX_TEXT ? text.substring(0, MAX_TEXT) + "..." : text);
            LOG.info("Saved {}.png and {}.html", FOLDER.resolve(name), FOLDER.resolve(name));
        } catch (IOException | WebDriverException e) {
            LOG.warn("Could not save a screenshot for {}: {}", result.getName(), e.getMessage());
        }
    }
}
