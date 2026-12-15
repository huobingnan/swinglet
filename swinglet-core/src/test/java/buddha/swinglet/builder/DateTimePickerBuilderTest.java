package buddha.swinglet.builder;

import buddha.swinglet.component.DateTimePickerMode;
import buddha.swinglet.component.JDateTimePicker;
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
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE)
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
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE_TIME)
                .dateTime(LocalDateTime.of(2026, 12, 13, 14, 30, 45))
                .seconds(true)
                .build();

        assertTrue(picker.isSecondsEnabled());
        assertEquals(LocalDateTime.of(2026, 12, 13, 14, 30, 45), picker.getDateTime());
    }

    @Test
    void buildsTimePicker() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.TIME)
                .time(LocalTime.of(9, 15))
                .build();

        assertEquals(DateTimePickerMode.TIME, picker.getMode());
        assertEquals(LocalTime.of(9, 15), picker.getTime());
    }

    @Test
    void rejectsWrongValueType() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE).build();

        assertThrows(IllegalArgumentException.class,
                () -> picker.setValue(LocalDateTime.now()));
    }

    @Test
    void rejectsSecondsForDateMode() {
        assertThrows(IllegalStateException.class,
                () -> new DateTimePickerBuilder(DateTimePickerMode.DATE).seconds(true));
    }

    @Test
    void notifiesValueChange() {
        AtomicReference<Object> value = new AtomicReference<>();
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE)
                .onChange(value::set)
                .build();

        picker.setValue(LocalDate.of(2026, 12, 25));

        assertEquals(LocalDate.of(2026, 12, 25), picker.getDate());
        assertEquals(LocalDate.of(2026, 12, 25), value.get());
    }
}
