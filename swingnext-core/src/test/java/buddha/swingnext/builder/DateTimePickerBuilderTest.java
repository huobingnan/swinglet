package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.DateTimePickerMode;
import buddha.swingnext.component.JDateTimePicker;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DateTimePickerBuilderTest {

    @Test
    void buildsDatePicker() {
        JDateTimePicker picker = SwingNext.datePicker()
                .date(LocalDate.of(2026, 12, 13))
                .minDate(LocalDate.of(2020, 1, 1))
                .maxDate(LocalDate.of(2030, 12, 31))
                .build();

        assertEquals(DateTimePickerMode.DATE, picker.getMode());
        assertEquals(LocalDate.of(2026, 12, 13), picker.getDate());
        assertEquals(LocalDate.of(2020, 1, 1), picker.getMinDate());
        assertEquals(LocalDate.of(2030, 12, 31), picker.getMaxDate());
    }

    @Test
    void buildsDateTimePickerWithSeconds() {
        JDateTimePicker picker = SwingNext.dateTimePicker()
                .dateTime(LocalDateTime.of(2026, 12, 13, 14, 30, 45))
                .seconds(true)
                .build();

        assertTrue(picker.isSecondsEnabled());
        assertEquals(LocalDateTime.of(2026, 12, 13, 14, 30, 45), picker.getDateTime());
    }

    @Test
    void buildsTimePicker() {
        JDateTimePicker picker = SwingNext.timePicker(LocalTime.of(9, 15)).build();

        assertEquals(DateTimePickerMode.TIME, picker.getMode());
        assertEquals(LocalTime.of(9, 15), picker.getTime());
    }

    @Test
    void rejectsWrongValueType() {
        JDateTimePicker picker = SwingNext.datePicker().build();

        assertThrows(IllegalArgumentException.class,
                () -> picker.setValue(LocalDateTime.now()));
    }

    @Test
    void rejectsSecondsForDateMode() {
        assertThrows(IllegalStateException.class,
                () -> SwingNext.datePicker().seconds(true));
    }

    @Test
    void notifiesValueChange() {
        AtomicReference<Object> value = new AtomicReference<>();
        JDateTimePicker picker = SwingNext.datePicker()
                .onChange(value::set)
                .build();

        picker.setValue(LocalDate.of(2026, 12, 25));

        assertEquals(LocalDate.of(2026, 12, 25), picker.getDate());
        assertEquals(LocalDate.of(2026, 12, 25), value.get());
    }
}
