package buddha.swinglet.component;

import buddha.swinglet.builder.DateTimePickerBuilder;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JDateTimePickerTest {

    @Test
    void buildsDatePickerWithValueAndText() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE)
                .date(LocalDate.of(2026, 12, 13))
                .build();

        assertEquals(DateTimePickerMode.DATE, picker.getMode());
        assertEquals(LocalDate.of(2026, 12, 13), picker.getDate());
        assertEquals("2026-12-13", picker.getEditor().getText());
    }

    @Test
    void buildsDateTimePickerWithSeconds() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE_TIME)
                .dateTime(LocalDateTime.of(2026, 12, 13, 14, 30, 45))
                .seconds(true)
                .build();

        assertEquals(LocalDateTime.of(2026, 12, 13, 14, 30, 45), picker.getDateTime());
        assertEquals("2026-12-13 14:30:45", picker.getEditor().getText());
    }

    @Test
    void buildsTimePicker() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.TIME)
                .time(LocalTime.of(9, 15))
                .build();

        assertEquals(LocalTime.of(9, 15), picker.getTime());
        assertEquals("09:15", picker.getEditor().getText());
    }

    @Test
    void editorEnterCommitsValidText() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE).build();
        picker.getEditor().setText("2026-12-25");

        picker.getEditor().postActionEvent();

        assertEquals(LocalDate.of(2026, 12, 25), picker.getDate());
    }

    @Test
    void invalidEditorTextKeepsValueAndShowsError() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE)
                .date(LocalDate.of(2026, 12, 13))
                .build();
        picker.getEditor().setText("not-a-date");

        picker.getEditor().postActionEvent();

        assertEquals(LocalDate.of(2026, 12, 13), picker.getDate());
        assertTrue(picker.getEditor().getToolTipText().contains("yyyy-MM-dd"));
    }

    @Test
    void valueOutOfRangeIsRejected() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE)
                .minDate(LocalDate.of(2026, 1, 1))
                .maxDate(LocalDate.of(2026, 12, 31))
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> picker.setValue(LocalDate.of(2027, 1, 1)));
    }

    @Test
    void clearNotifiesListeners() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE)
                .date(LocalDate.of(2026, 12, 13))
                .build();
        List<Object> values = new ArrayList<>();
        picker.addValueListener(values::add);

        picker.clear();

        assertNull(picker.getDate());
        assertEquals(1, values.size());
        assertNull(values.get(0));
    }
}
