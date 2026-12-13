package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import java.awt.Color;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JLoadingTest {

    @Test
    void configuresTextAccentScrimAndTimeout() {
        JLoading loading = new JLoading();
        AtomicBoolean timedOut = new AtomicBoolean();

        loading.text("加载中")
                .accent(Color.RED)
                .scrimColor(new Color(0, 0, 0, 80))
                .timeout(Duration.ofSeconds(5))
                .onTimeout(() -> timedOut.set(true));

        assertEquals("加载中", loading.getText());
        assertEquals(Color.RED, loading.getAccent());
        assertEquals(new Color(0, 0, 0, 80), loading.getScrimColor());
        assertEquals(5000, loading.getTimeoutMillis());
        assertFalse(timedOut.get());
        assertFalse(loading.isLoading());
        assertFalse(loading.isGlobal());
        assertNull(loading.getTarget());
    }

    @Test
    void zeroTimeoutClearsTimeout() {
        JLoading loading = new JLoading();
        loading.timeout(Duration.ofSeconds(5));
        loading.timeout(Duration.ZERO);
        assertEquals(0, loading.getTimeoutMillis());

        loading.timeoutMillis(-1);
        assertEquals(0, loading.getTimeoutMillis());
    }

    @Test
    void hiddenTargetAndGlobalWithoutWindowAreNoOps() {
        JLoading loading = new JLoading();

        loading.show(new JPanel());
        assertFalse(loading.isLoading());

        loading.showGlobal();
        assertFalse(loading.isLoading());

        loading.close();
        assertFalse(loading.isLoading());
    }

    @Test
    void accessibleRoleIsProgressBar() {
        JLoading loading = new JLoading();
        assertEquals(javax.accessibility.AccessibleRole.PROGRESS_BAR,
                loading.getAccessibleContext().getAccessibleRole());
        assertEquals("Loading", loading.getAccessibleContext().getAccessibleName());
    }
}
