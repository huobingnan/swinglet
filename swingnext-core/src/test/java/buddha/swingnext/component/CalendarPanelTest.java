package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalendarPanelTest {

    @Test
    void yearAndMonthSelectionMoveToRequestedPeriod() {
        AtomicReference<LocalDate> selected = new AtomicReference<>();
        CalendarPanel panel = new CalendarPanel(selected::set);
        panel.setSelectedDate(LocalDate.of(2026, 12, 13));

        panel.selectYear(2027);
        assertEquals(2027, panel.getSelectedDate().getYear());

        panel.selectMonth(2);
        assertEquals(LocalDate.of(2027, 2, 13), panel.getSelectedDate());

        panel.selectDay(LocalDate.of(2027, 2, 20));
        assertEquals(LocalDate.of(2027, 2, 20), selected.get());
    }

    @Test
    void dateRangeClampsSelectedDate() {
        CalendarPanel panel = new CalendarPanel(date -> {
        });
        panel.setSelectedDate(LocalDate.of(2026, 12, 13));

        panel.setDateRange(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31));

        assertEquals(LocalDate.of(2027, 1, 1), panel.getSelectedDate());
    }

    @Test
    void selectsLeapDaySafely() {
        AtomicReference<LocalDate> selected = new AtomicReference<>();
        CalendarPanel panel = new CalendarPanel(selected::set);
        panel.setSelectedDate(LocalDate.of(2024, 2, 29));

        panel.selectYear(2025);

        assertEquals(LocalDate.of(2025, 2, 28), panel.getSelectedDate());
    }
}
