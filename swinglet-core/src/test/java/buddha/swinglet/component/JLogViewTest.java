package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.AttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JLogViewTest {

    @Test
    void isReadOnlyButAllowsSelection() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            view.append("hello world");
            JTextPane pane = find(view, JTextPane.class).get(0);

            assertFalse(pane.isEditable());
            assertFalse(pane.getDragEnabled());
            pane.setSelectionStart(0);
            pane.setSelectionEnd(5);
            assertEquals("hello", pane.getSelectedText());
        });
    }

    @Test
    void acceptsAppendsFromBackgroundThreadInOrder() throws Exception {
        JLogView view = createView();
        view.append("start\n");
        Thread worker = new Thread(() -> {
            for (int i = 1; i <= 20; i++) {
                view.appendLine("line-" + i);
            }
        });
        worker.start();
        worker.join();

        SwingUtilities.invokeAndWait(() -> {
        });
        runOnEdt(() -> {
            assertEquals(21, view.getLineCount());
            assertTrue(view.getText().startsWith("start\nline-1\nline-2\n"));
            assertTrue(view.getText().endsWith("line-20\n"));
        });
    }

    @Test
    void clearRunsAfterPreviouslyQueuedWrites() throws Exception {
        JLogView view = createView();
        Thread worker = new Thread(() -> {
            view.append("old");
            view.clear();
            view.append("new");
        });
        worker.start();
        worker.join();

        SwingUtilities.invokeAndWait(() -> {
        });
        runOnEdt(() -> assertEquals("new", view.getText()));
    }

    @Test
    void drainsLargeBackgroundBurstInBatches() throws Exception {
        JLogView view = createView();
        Thread worker = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                view.appendLine("line-" + i);
            }
        });
        worker.start();
        worker.join();

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            AtomicInteger count = new AtomicInteger();
            SwingUtilities.invokeAndWait(() -> count.set(view.getLineCount()));
            if (count.get() == 1000) {
                break;
            }
            Thread.sleep(5);
        }
        runOnEdt(() -> {
            assertEquals(1000, view.getLineCount());
            assertTrue(view.getText().startsWith("line-0\n"));
            assertTrue(view.getText().endsWith("line-999\n"));
        });
    }

    @Test
    void appliesLevelAndAnsiStylesAndRecolorsOnBackgroundChange() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            view.setBackground(Color.WHITE);
            view.setForeground(Color.BLACK);
            view.append("info\n", LogLevel.INFO);
            view.append("warn\n", LogLevel.WARN);
            view.append("error\n", LogLevel.ERROR);
            view.append("msg \u001B[31mred\u001B[0m done\n", LogLevel.INFO);

            assertEquals("info\nwarn\nerror\nmsg red done\n", view.getText());
            JTextPane pane = find(view, JTextPane.class).get(0);
            StyledDocument document = pane.getStyledDocument();

            assertEquals(Color.BLACK, foregroundAt(document, 0));
            assertNotEquals(Color.BLACK, foregroundAt(document, indexOf(view, "warn")));
            Color lightError = new Color(0xB91C1C);
            assertEquals(lightError, foregroundAt(document, indexOf(view, "error")));
            assertEquals(lightError, foregroundAt(document, indexOf(view, "red")));
            assertEquals(Color.BLACK, foregroundAt(document, indexOf(view, "done")));

            view.setBackground(Color.BLACK);
            assertEquals(new Color(0xF87171), foregroundAt(document, indexOf(view, "error")));
            assertEquals(new Color(0xF87171), foregroundAt(document, indexOf(view, "red")));
            assertEquals(Color.BLACK, foregroundAt(document, indexOf(view, "done")));
        });
    }

    @Test
    void carriageReturnOverwritesCurrentLineAndCrlfStaysNewline() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            view.append("10%\r");
            view.append("20%");
            assertEquals("20%", view.getText());

            view.append("\r\nnext");
            assertEquals("20%\nnext", view.getText());

            view.append("\r");
            view.append("\nlast");
            assertEquals("20%\nnext\nlast", view.getText());
            assertEquals(3, view.getLineCount());
        });
    }

    @Test
    void clearResetsParserAndCounters() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            view.setMaxLines(2);
            view.append("a\nb\nc\n");
            view.append("\u001B[31m");
            assertTrue(view.getDroppedLineCount() > 0);

            view.clear();
            view.append("ok");

            assertEquals("ok", view.getText());
            assertEquals(0, view.getDroppedLineCount());
            assertEquals(1, view.getLineCount());
            assertEquals(2, view.getMaxLines());
        });
    }

    @Test
    void trimsOldestLinesAndKeepsCurrentLine() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            view.setMaxLines(3);

            view.append("a\nb\nc\nd\n");
            assertEquals("b\nc\nd\n", view.getText());
            assertEquals(3, view.getLineCount());
            assertEquals(1, view.getDroppedLineCount());

            view.append("e");
            assertEquals("c\nd\ne", view.getText());
            assertEquals(3, view.getLineCount());
            assertEquals(2, view.getDroppedLineCount());

            view.setMaxLines(2);
            assertEquals("d\ne", view.getText());
            assertEquals(2, view.getLineCount());
            assertEquals(3, view.getDroppedLineCount());

            view.appendLine("");
            assertEquals("d\ne\n", view.getText());
            assertEquals(2, view.getLineCount());
        });
    }

    @Test
    void countsBlankLinesButNotTrailingEmptyLine() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            view.append("a\n");
            assertEquals(1, view.getLineCount());
            view.append("\n\n");
            assertEquals(3, view.getLineCount());
            view.append("partial");
            assertEquals(4, view.getLineCount());
        });
    }

    @Test
    void rejectsInvalidMaxLines() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            assertThrows(IllegalArgumentException.class, () -> view.setMaxLines(0));
            assertThrows(IllegalArgumentException.class, () -> view.setMaxLines(-1));
        });
    }

    @Test
    void wrapAndFollowControlsExposePausedBar() {
        runOnEdt(() -> {
            JLogView view = new JLogView();
            JTextPane pane = find(view, JTextPane.class).get(0);
            assertTrue(view.isWrap());
            assertTrue(view.isFollowing());

            view.setWrap(false);
            assertFalse(view.isWrap());
            assertFalse(pane.getScrollableTracksViewportWidth());
            view.setWrap(true);
            assertTrue(pane.getScrollableTracksViewportWidth());

            JButton back = findButton(view, "回到底部");
            assertFalse(back.getParent().isVisible());
            view.setFollowing(false);
            assertFalse(view.isFollowing());
            assertTrue(back.getParent().isVisible());
            view.scrollToBottom();
            assertTrue(view.isFollowing());
            assertFalse(back.getParent().isVisible());
        });
    }

    @Test
    void followsAtBottomAndPausesWhenUserScrollsUp() throws Exception {
        AtomicReference<JLogView> reference = new AtomicReference<>();
        runOnEdt(() -> {
            JLogView view = new JLogView();
            view.setSize(420, 180);
            layoutRecursively(view);
            reference.set(view);
            for (int i = 0; i < 80; i++) {
                view.appendLine("line " + i);
            }
            layoutRecursively(view);
        });
        SwingUtilities.invokeAndWait(() -> {
        });

        runOnEdt(() -> {
            JLogView view = reference.get();
            JScrollBar bar = verticalBar(view);
            assertTrue(view.isFollowing());
            assertTrue(bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - 1);

            bar.setValue(0);
            assertFalse(view.isFollowing());
        });
        SwingUtilities.invokeAndWait(() -> {
        });
        runOnEdt(() -> {
            JLogView view = reference.get();
            JScrollBar bar = verticalBar(view);
            int valueWhilePaused = bar.getValue();
            view.appendLine("paused line");
            assertEquals(valueWhilePaused, bar.getValue());
            assertFalse(view.isFollowing());

            view.scrollToBottom();
        });
        SwingUtilities.invokeAndWait(() -> {
        });
        runOnEdt(() -> {
            JLogView view = reference.get();
            JScrollBar bar = verticalBar(view);
            assertTrue(view.isFollowing());
            assertTrue(bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - 1);

            bar.setValue(0);
            assertFalse(view.isFollowing());
            bar.setValue(bar.getMaximum());
            assertTrue(view.isFollowing());
        });
    }

    private static JLogView createView() {
        AtomicReference<JLogView> reference = new AtomicReference<>();
        runOnEdt(() -> reference.set(new JLogView()));
        return reference.get();
    }

    private static int indexOf(JLogView view, String value) {
        return view.getText().indexOf(value);
    }

    private static Color foregroundAt(StyledDocument document, int offset) {
        AttributeSet attributes = document.getCharacterElement(offset).getAttributes();
        return StyleConstants.getForeground(attributes);
    }

    private static JButton findButton(Container root, String text) {
        for (JButton button : find(root, JButton.class)) {
            if (text.equals(button.getText())) {
                return button;
            }
        }
        throw new AssertionError("Button not found: " + text);
    }

    private static JScrollBar verticalBar(Container root) {
        JScrollPane scrollPane = find(root, JScrollPane.class).get(0);
        return scrollPane.getVerticalScrollBar();
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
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
