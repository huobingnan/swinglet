package buddha.swinglet.component;

import buddha.swinglet.builder.LogViewBuilder;
import org.junit.jupiter.api.Test;

import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogViewBuilderTest {

    @Test
    void buildsWithDefaultsAndInitialText() {
        runOnEdt(() -> {
            JLogView view = new LogViewBuilder().text("line").build();

            assertEquals(5000, view.getMaxLines());
            assertTrue(view.isWrap());
            assertTrue(view.isFollowing());
            assertEquals("line", view.getText());
            assertEquals(1, view.getLineCount());
        });
    }

    @Test
    void appliesConfigurationAndDecoratedProperties() {
        runOnEdt(() -> {
            Font font = new Font(Font.MONOSPACED, Font.PLAIN, 17);
            JLogView view = new LogViewBuilder()
                    .maxLines(12)
                    .wrap(false)
                    .following(false)
                    .font(font)
                    .background(Color.WHITE)
                    .foreground(Color.BLACK)
                    .text("plain")
                    .build();

            assertEquals(12, view.getMaxLines());
            assertFalse(view.isWrap());
            assertFalse(view.isFollowing());
            assertFalse(find(view, JTextPane.class).get(0).getScrollableTracksViewportWidth());

            JTextPane pane = find(view, JTextPane.class).get(0);
            assertEquals(17, pane.getFont().getSize());
            assertEquals(Color.WHITE, pane.getBackground());
            assertEquals(Color.BLACK, StyleConstants.getForeground(
                    pane.getStyledDocument().getCharacterElement(0).getAttributes()));
            assertTrue(find(view, javax.swing.JButton.class).get(0).getParent().isVisible());
        });
    }

    @Test
    void rejectsNonPositiveMaxLines() {
        assertThrows(IllegalArgumentException.class,
                () -> new LogViewBuilder().maxLines(0));
    }

    private static <T> List<T> find(Container root, Class<T> type) {
        List<T> result = new ArrayList<>();
        collect(root, type, result);
        return result;
    }

    private static <T> void collect(Component component, Class<T> type, List<T> result) {
        if (type.isInstance(component)) {
            result.add(type.cast(component));
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                collect(child, type, result);
            }
        }
    }

    private static void runOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof Error error) {
                throw error;
            }
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new AssertionError(cause);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AssertionError(ex);
        }
    }
}
