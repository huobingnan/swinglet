package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.KeyStroke;
import java.awt.Graphics2D;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JSelectableLabelTest {

    @Test
    void draggingSelectsText() {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);

        press(label, xOf(label, "订单号 "));
        drag(label, xOf(label, "订单号 12"));

        assertTrue(label.hasSelection());
        assertEquals("12", label.getSelectedText());
        assertEquals(4, label.getSelectionStart());
        assertEquals(6, label.getSelectionEnd());
    }

    @Test
    void doubleClickSelectsWord() {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);

        click(label, xOf(label, "订单号 12"), 2);

        assertEquals("12345", label.getSelectedText());
    }

    @Test
    void tripleClickSelectsAll() {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);

        click(label, xOf(label, "订单"), 3);

        assertEquals("订单号 12345", label.getSelectedText());
    }

    @Test
    void selectAllAndClearSelection() {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);

        label.selectAll();
        assertEquals("订单号 12345", label.getSelectedText());
        assertEquals(0, label.getSelectionStart());
        assertEquals(9, label.getSelectionEnd());

        label.clearSelection();
        assertFalse(label.hasSelection());
        assertEquals("", label.getSelectedText());
        assertEquals(-1, label.getSelectionStart());
    }

    @Test
    void copySelectionPutsTextOnClipboard() throws Exception {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);
        Clipboard clipboard = new Clipboard("test");
        label.setClipboard(clipboard);
        label.selectAll();

        assertTrue(label.copySelection());
        assertEquals("订单号 12345", clipboard.getData(DataFlavor.stringFlavor));
    }

    @Test
    void copySelectionWithoutSelectionCopiesWholeText() throws Exception {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);
        Clipboard clipboard = new Clipboard("test");
        label.setClipboard(clipboard);

        assertTrue(label.copySelection());
        assertEquals("订单号 12345", clipboard.getData(DataFlavor.stringFlavor));
    }

    @Test
    void copyFailureReturnsFalse() {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);
        label.setClipboard(new Clipboard("test") {
            @Override
            public void setContents(java.awt.datatransfer.Transferable contents,
                                   java.awt.datatransfer.ClipboardOwner owner) {
                throw new IllegalStateException("clipboard busy");
            }
        });

        assertFalse(label.copySelection());
    }

    @Test
    void copyListenerReceivesCopiedText() {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);
        Clipboard clipboard = new Clipboard("test");
        label.setClipboard(clipboard);
        AtomicReference<String> copied = new AtomicReference<>();
        label.addCopyListener(copied::set);
        label.selectAll();

        label.copySelection();

        assertEquals("订单号 12345", copied.get());
    }

    @Test
    void copyAndSelectAllHaveKeyBindings() {
        JSelectableLabel label = createLabel("文本", 100, 30);

        assertEquals(JSelectableLabel.COPY_ACTION, label.getInputMap(JLabel.WHEN_FOCUSED)
                .get(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK)));
        assertEquals(JSelectableLabel.SELECT_ALL_ACTION, label.getInputMap(JLabel.WHEN_FOCUSED)
                .get(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK)));
        assertNotNull(label.getActionMap().get(JSelectableLabel.COPY_ACTION));
        assertNotNull(label.getActionMap().get(JSelectableLabel.SELECT_ALL_ACTION));
    }

    @Test
    void selectionIsHighlightedAndTextStaysReadable() {
        JSelectableLabel label = createLabel("订单号 12345", 200, 40);

        BufferedImage plain = paint(label);
        label.selectAll();
        BufferedImage selected = paint(label);

        assertTrue(countDifferent(plain, selected) > 0, "选区应当绘制出高亮像素");
    }

    @Test
    void htmlTextDoesNotSupportSelection() {
        JSelectableLabel label = createLabel("<html>订单号</html>", 200, 40);

        label.selectAll();

        assertFalse(label.hasSelection());
        assertEquals("", label.getSelectedText());
    }

    @Test
    void textChangeClearsSelection() {
        JSelectableLabel label = createLabel("订单号", 200, 40);
        label.selectAll();

        label.setText("新文本");

        assertFalse(label.hasSelection());
    }

    @Test
    void labelIsFocusableAndUsesTextCursor() {
        JSelectableLabel label = createLabel("文本", 100, 30);

        assertTrue(label.isFocusable());
        assertEquals(java.awt.Cursor.TEXT_CURSOR, label.getCursor().getType());
    }

    // ------------------------------------------------------------------
    // 辅助
    // ------------------------------------------------------------------

    private static JSelectableLabel createLabel(String text, int width, int height) {
        JSelectableLabel label = new JSelectableLabel(text);
        label.setSize(width, height);
        return label;
    }

    private static int xOf(JSelectableLabel label, String prefix) {
        return label.getFontMetrics(label.getFont()).stringWidth(prefix);
    }

    private static void press(JSelectableLabel label, int x) {
        dispatch(label, MouseEvent.MOUSE_PRESSED, x, 1);
    }

    private static void drag(JSelectableLabel label, int x) {
        dispatch(label, MouseEvent.MOUSE_DRAGGED, x, 0);
    }

    private static void click(JSelectableLabel label, int x, int clickCount) {
        dispatch(label, MouseEvent.MOUSE_PRESSED, x, clickCount);
    }

    private static void dispatch(JSelectableLabel label, int id, int x, int clickCount) {
        MouseEvent event = new MouseEvent(label, id, System.currentTimeMillis(),
                MouseEvent.BUTTON1_DOWN_MASK, x, 10, clickCount, false, MouseEvent.BUTTON1);
        label.dispatchEvent(event);
    }

    private static BufferedImage paint(JSelectableLabel label) {
        int width = label.getWidth();
        int height = label.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            label.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static int countDifferent(BufferedImage left, BufferedImage right) {
        int count = 0;
        for (int y = 0; y < left.getHeight(); y++) {
            for (int x = 0; x < left.getWidth(); x++) {
                if (left.getRGB(x, y) != right.getRGB(x, y)) {
                    count++;
                }
            }
        }
        return count;
    }
}
