package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimePanelTest {

    @Test
    void readsAndWritesTimeWithSeconds() {
        TimePanel panel = new TimePanel(true);
        panel.setTime(LocalTime.of(23, 59, 58));

        assertEquals(LocalTime.of(23, 59, 58), panel.getTime());
    }

    @Test
    void hidesSecondsWhenDisabled() {
        TimePanel panel = new TimePanel(false);
        panel.setTime(LocalTime.of(9, 15));

        assertEquals(LocalTime.of(9, 15), panel.getTime());
    }
}
