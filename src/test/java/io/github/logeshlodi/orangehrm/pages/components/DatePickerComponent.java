package io.github.logeshlodi.orangehrm.pages.components;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.orangehrm.pages.BasePage;

/**
 * An OrangeHRM date field with its calendar pop-up, such as Leave List > From Date.
 *
 * <p>Two ways in, as with any date picker: click through the calendar, or type the date. Typing
 * needs the field's own format, and OrangeHRM's comes from its localization settings (the demo
 * shows "yyyy-dd-mm"), so {@link #typeDate} reads the placeholder instead of guessing.
 */
public class DatePickerComponent extends BasePage {

    private static final By CALENDAR = By.cssSelector(".oxd-calendar-wrapper");

    private final String label;

    public DatePickerComponent(WebDriver driver, String label) {
        super(driver);
        this.label = label;
    }

    private By input() {
        return FormField.byLabel(label, "input");
    }

    public String value() {
        return visible(input()).getDomProperty("value");
    }

    /** The format the field asks for, from its placeholder, e.g. "yyyy-dd-mm". */
    public String format() {
        return visible(input()).getDomAttribute("placeholder");
    }

    /** Opens the calendar with the field's calendar icon. */
    public DatePickerComponent openCalendar() {
        click(FormField.byLabel(label, "i[contains(@class,'oxd-date-input-icon')]"));
        visible(CALENDAR);
        return this;
    }

    /** "December 2026": the month and year the open calendar shows. */
    public String shownMonth() {
        return text(By.cssSelector(".oxd-calendar-selector-month-selected")) + " "
                + text(By.cssSelector(".oxd-calendar-selector-year-selected"));
    }

    /** Moves the open calendar one month on, with the arrow at the right of its header. */
    public DatePickerComponent nextMonth() {
        String before = shownMonth();
        click(By.xpath("//div[contains(@class,'oxd-calendar-header')]//button[.//i[contains(@class,'bi-chevron-right')]]"));
        wait.until(d -> !shownMonth().equals(before));
        return this;
    }

    /** Clicks a day of the month the calendar shows; the calendar then closes. */
    public DatePickerComponent pickDay(int day) {
        click(By.xpath("//div[contains(@class,'oxd-calendar-dates-grid')]//div[contains(@class,'oxd-calendar-date')]"
                + "[normalize-space()='" + day + "']"));
        wait.until(d -> all(CALENDAR).isEmpty());
        return this;
    }

    /**
     * Types the date in the field's own format and leaves the field. The old value goes first with
     * Ctrl+A and Backspace: OrangeHRM does not see a plain clear(), which empties only the HTML.
     */
    public DatePickerComponent typeDate(LocalDate date) {
        String javaPattern = format().replace("mm", "MM");   // yyyy-dd-mm: "mm" is the month here
        WebElement field = visible(input());
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(date.format(DateTimeFormatter.ofPattern(javaPattern, Locale.ENGLISH)));
        field.sendKeys(Keys.TAB);
        return this;
    }
}
