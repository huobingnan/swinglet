package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AudioTimeTest {

    @Test
    void formatsUnderOneHour() {
        assertEquals("0:00", AudioTime.format(Duration.ZERO));
        assertEquals("0:05", AudioTime.format(Duration.ofSeconds(5)));
        assertEquals("3:18", AudioTime.format(Duration.ofSeconds(198)));
        assertEquals("59:59", AudioTime.format(Duration.ofSeconds(3599)));
    }

    @Test
    void formatsHours() {
        assertEquals("1:00:00", AudioTime.format(Duration.ofHours(1)));
        assertEquals("1:02:03", AudioTime.format(Duration.ofSeconds(3723)));
    }

    @Test
    void formatsUnknown() {
        assertEquals("--:--", AudioTime.format(null));
        assertEquals("--:--", AudioTime.format(Duration.ofSeconds(-1)));
    }

    @Test
    void clampsPosition() {
        Duration duration = Duration.ofSeconds(10);
        assertEquals(Duration.ZERO, AudioTime.clamp(Duration.ofSeconds(-5), duration));
        assertEquals(duration, AudioTime.clamp(Duration.ofSeconds(20), duration));
        assertEquals(Duration.ofSeconds(5), AudioTime.clamp(Duration.ofSeconds(5), duration));
        assertEquals(Duration.ofSeconds(20), AudioTime.clamp(Duration.ofSeconds(20), null));
    }
}
