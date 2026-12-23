package com.lodi.orangehrm.listeners;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import com.lodi.orangehrm.driver.DriverManager;

/**
 * Saves a screenshot to {@code target/screenshots} when a UI test fails, and links it in the
 * TestNG report. CI uploads that folder, so a red run shows you what the browser saw.
 */
public class ScreenshotOnFailureListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(ScreenshotOnFailureListener.class);
    private static final Path FOLDER = Path.of("target", "screenshots");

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
                + "-" + System.currentTimeMillis() + ".png";
        try {
            Path source = ((TakesScreenshot) DriverManager.driver()).getScreenshotAs(OutputType.FILE).toPath();
            Files.createDirectories(FOLDER);
            Path target = FOLDER.resolve(name);
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            Reporter.log("<a href='" + target.toAbsolutePath().toUri() + "'>Screenshot</a>");
            LOG.info("Saved screenshot {}", target);
        } catch (IOException | WebDriverException e) {
            LOG.warn("Could not save a screenshot for {}: {}", result.getName(), e.getMessage());
        }
    }
}
