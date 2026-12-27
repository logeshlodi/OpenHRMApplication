package io.github.logeshlodi.orangehrm.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

/**
 * Gives every test in the {@code ui} group the {@link RetryAnalyzer}, so no test has to repeat
 * {@code retryAnalyzer = RetryAnalyzer.class}. Unit tests never retry: they have no network to blame.
 */
public class RetryTransformer implements IAnnotationTransformer {

    // TestNG declares this method with raw types, so the override must use them too.
    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor,
                          Method testMethod) {
        if (Arrays.asList(annotation.getGroups()).contains("ui")) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
