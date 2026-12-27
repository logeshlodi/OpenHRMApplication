package io.github.logeshlodi.orangehrm.listeners;

import java.util.concurrent.atomic.AtomicInteger;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import io.github.logeshlodi.orangehrm.config.Config;

/**
 * Runs a failed UI test again, up to {@code retry.count} times.
 *
 * <p>The OrangeHRM demo is a shared public server: it is reset now and then and can be slow. One
 * retry absorbs that noise. Keep the count low: a retry hides a real bug just as well as noise,
 * which is why the log says loudly that a retry happened.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);

    private final AtomicInteger attempts = new AtomicInteger();

    @Override
    public boolean retry(ITestResult result) {
        int max = Config.get().retryCount();
        if (attempts.incrementAndGet() <= max) {
            LOG.warn("Retrying {} (attempt {} of {}) after: {}", result.getName(), attempts.get(), max,
                    result.getThrowable() == null ? "no error" : result.getThrowable().getMessage());
            return true;
        }
        return false;
    }
}
