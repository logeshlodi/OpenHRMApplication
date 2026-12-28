package io.github.logeshlodi.orangehrm.tests.widgets;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.components.DatePickerComponent;
import io.github.logeshlodi.orangehrm.tests.BaseTest;

/** Leave List > From Date: the calendar pop-up, and typing in the field's own format. */
public class DatePickerWidgetTest extends BaseTest {

    @Test(groups = {"ui", "widgets"}, description = "Pick a day in the calendar, one month on")
    public void pickFromTheCalendar() {
        DatePickerComponent from = loginAsAdmin().sideMenu().openLeave().fromDate();
        String before = from.value();

        String month = from.openCalendar().shownMonth();
        String nextMonth = from.nextMonth().shownMonth();
        from.pickDay(15);

        assertThat(nextMonth).isNotEqualTo(month);
        assertThat(from.value()).isNotEqualTo(before).matches("\\d{4}-\\d{2}-\\d{2}").contains("15");
    }

    @Test(groups = {"ui", "widgets"}, description = "Type a date in the format the field asks for")
    public void typeADate() {
        DatePickerComponent from = loginAsAdmin().sideMenu().openLeave().fromDate();
        LocalDate date = LocalDate.of(LocalDate.now().getYear(), 3, 9);
        String pattern = from.format().replace("mm", "MM");

        from.typeDate(date);

        assertThat(from.value()).isEqualTo(date.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)));
    }
}
