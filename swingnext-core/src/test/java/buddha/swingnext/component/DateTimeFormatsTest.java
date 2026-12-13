package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DateTimeFormatsTest {

    @Test
    void formatsAndParsesDate() {
        LocalDate date = LocalDate.of(2026, 12, 13);
        assertEquals("2026-12-13", DateTimeFormats.format(date, DateTimePickerMode.DATE, false));
        assertEquals(date, DateTimeFormats.parse("2026-12-13", DateTimePickerMode.DATE, false));
        assertNull(DateTimeFormats.parse("  ", DateTimePickerMode.DATE, false));
        assertThrows(DateTimeParseException.class,
                () -> DateTimeFormats.parse("2026-02-30", DateTimePickerMode.DATE, false));
    }

    @Test
    void formatsAndParsesDateTimeWithOptionalSeconds() {
        LocalDateTime value = LocalDateTime.of(2026, 12, 13, 14, 30, 45);
        assertEquals("2026-12-13 14:30",
                DateTimeFormats.format(value, DateTimePickerMode.DATE_TIME, false));
        assertEquals("2026-12-13 14:30:45",
                DateTimeFormats.format(value, DateTimePickerMode.DATE_TIME, true));
        assertEquals(value.withSecond(0),
                DateTimeFormats.parse("2026-12-13 14:30", DateTimePickerMode.DATE_TIME, false));
        assertEquals(value,
                DateTimeFormats.parse("2026-12-13 14:30:45", DateTimePickerMode.DATE_TIME, true));
    }

    @Test
    void formatsAndParsesTime() {
        LocalTime value = LocalTime.of(9, 15, 20);
        assertEquals("09:15", DateTimeFormats.format(value, DateTimePickerMode.TIME, false));
        assertEquals("09:15:20", DateTimeFormats.format(value, DateTimePickerMode.TIME, true));
        assertEquals(value.withSecond(0),
                DateTimeFormats.parse("09:15", DateTimePickerMode.TIME, false));
        assertEquals(value, DateTimeFormats.parse("09:15:20", DateTimePickerMode.TIME, true));
    }
}
