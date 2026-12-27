package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JTextAreaPaneTest {

    @Test
    void exposesNativeTextAreaAsViewportView() {
        JTextAreaPane pane = new JTextAreaPane();

        JTextArea area = pane.getTextArea();

        assertSame(area, pane.getViewport().getView(), "内部文本区应当就是视口视图");
        assertTrue(area.isEditable());
    }

    @Test
    void readsAndWritesText() {
        JTextAreaPane pane = new JTextAreaPane();

        pane.setText("hello");

        assertEquals("hello", pane.getText());
        assertEquals("hello", pane.getTextArea().getText());

        pane.setText(null);
        assertEquals("", pane.getText());
    }

    @Test
    void autoSizeFollowsContentUpToMaxRows() {
        JTextAreaPane pane = new JTextAreaPane();
        pane.setRows(6);
        pane.setAutoSize(true);

        pane.setText("一\n二\n三");
        assertEquals(3, pane.getRows(), "行数应随内容增长");
        assertEquals(6, pane.getMaxRows());

        pane.setText("1\n2\n3\n4\n5\n6\n7\n8");
        assertEquals(6, pane.getRows(), "超过上限后行数停在最大值");
    }

    @Test
    void autoSizeKeepsAtLeastOneRow() {
        JTextAreaPane pane = new JTextAreaPane();
        pane.setRows(5);
        pane.setAutoSize(true);

        pane.setText("");

        assertEquals(1, pane.getRows());
    }

    @Test
    void rowsStayFixedWhenAutoSizeDisabled() {
        JTextAreaPane pane = new JTextAreaPane();
        pane.setRows(4);

        pane.setText("一\n二\n三\n四\n五");

        assertEquals(4, pane.getRows());
    }

    @Test
    void turningAutoSizeOffRestoresMaxRows() {
        JTextAreaPane pane = new JTextAreaPane();
        pane.setRows(6);
        pane.setAutoSize(true);
        pane.setText("一\n二");

        pane.setAutoSize(false);

        assertEquals(6, pane.getRows());
        assertFalse(pane.isAutoSize());
    }

    @Test
    void rowsMustBePositive() {
        JTextAreaPane pane = new JTextAreaPane();

        assertThrows(IllegalArgumentException.class, () -> pane.setRows(0));
        assertThrows(IllegalArgumentException.class, () -> pane.setRows(-1));
    }

    @Test
    void readOnlyBlocksEditingButKeepsTextReadable() {
        JTextAreaPane pane = new JTextAreaPane();
        pane.setText("只读内容");

        pane.setReadOnly(true);

        assertTrue(pane.isReadOnly());
        assertFalse(pane.getTextArea().isEditable());
        assertEquals("只读内容", pane.getText());
    }

    @Test
    void readOnlyKeepsFieldBackground() {
        JTextAreaPane pane = new JTextAreaPane();
        Color background = pane.getTextArea().getBackground();

        pane.setReadOnly(true);

        assertEquals(background, pane.getTextArea().getBackground(),
                "只读态应当保留输入框底色，而不是变成面板底色");
    }

    @Test
    void tabInsertsTabDisablesFocusTraversal() {
        JTextAreaPane pane = new JTextAreaPane();

        assertTrue(pane.isTabInsertsTab());
        assertFalse(pane.getTextArea().getFocusTraversalKeysEnabled(),
                "Tab 插入制表符时不应再切换焦点");

        pane.setTabInsertsTab(false);
        assertTrue(pane.getTextArea().getFocusTraversalKeysEnabled());
    }

    @Test
    void readOnlyKeepsFocusTraversal() {
        JTextAreaPane pane = new JTextAreaPane();

        pane.setReadOnly(true);

        assertTrue(pane.getTextArea().getFocusTraversalKeysEnabled(),
                "只读模式下 Tab 应当继续切换焦点");
    }

    @Test
    void monospaceSwitchesFontFamilyOnly() {
        JTextAreaPane pane = new JTextAreaPane();
        Font original = pane.getTextArea().getFont();
        int size = original.getSize();

        pane.setMonospace(true);

        Font monospace = pane.getTextArea().getFont();
        assertEquals(Font.MONOSPACED, monospace.getFamily());
        assertEquals(size, monospace.getSize());
        assertTrue(pane.isMonospace());
    }

    @Test
    void maxLengthRejectsOversizedEdits() throws Exception {
        JTextAreaPane pane = new JTextAreaPane();
        pane.setMaxLength(5);

        assertEquals(5, pane.getMaxLength());
        pane.getTextArea().getDocument().insertString(0, "12345", null);
        assertEquals("12345", pane.getText());

        pane.getTextArea().getDocument().insertString(5, "6", null);
        assertEquals("12345", pane.getText(), "超出上限的编辑应当被拒绝");
    }

    @Test
    void maxLengthMustNotBeNegative() {
        JTextAreaPane pane = new JTextAreaPane();

        assertThrows(IllegalArgumentException.class, () -> pane.setMaxLength(-1));
    }

    @Test
    void commonPropertiesAreForwardedToTextArea() {
        JTextAreaPane pane = new JTextAreaPane();
        Font font = new Font(Font.SERIF, Font.PLAIN, 18);
        Color foreground = new Color(0x11, 0x22, 0x33);
        Color background = new Color(0x44, 0x55, 0x66);

        pane.setFont(font);
        pane.setForeground(foreground);
        pane.setBackground(background);
        pane.setToolTipText("提示");
        pane.setEnabled(false);

        JTextArea area = pane.getTextArea();
        assertEquals(font, area.getFont());
        assertEquals(foreground, area.getForeground());
        assertEquals(background, area.getBackground());
        assertEquals("提示", area.getToolTipText());
        assertFalse(area.isEnabled());
    }
}
