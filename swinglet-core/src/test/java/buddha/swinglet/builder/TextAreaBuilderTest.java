package buddha.swinglet.builder;

import buddha.swinglet.component.JTextAreaPane;
import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.Test;

import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Font;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextAreaBuilderTest {

    @Test
    void buildsTextAreaPaneWithNativeTextArea() {
        JTextAreaPane pane = new TextAreaBuilder("初始文本").build();

        JTextArea area = pane.getTextArea();
        assertSame(area, pane.getViewport().getView());
        assertEquals("初始文本", area.getText());
        assertEquals("初始文本", pane.getText());
    }

    @Test
    void defaultsMatchHouseStyle() {
        JTextAreaPane pane = new TextAreaBuilder().build();
        JTextArea area = pane.getTextArea();

        assertEquals(4, pane.getRows());
        assertEquals(0, area.getColumns());
        assertTrue(area.getLineWrap());
        assertTrue(area.getWrapStyleWord());
        assertEquals(8, area.getTabSize());
        assertTrue(area.isEditable());
        assertFalse(pane.isReadOnly());
        assertEquals(0, pane.getMaxLength());
        assertFalse(pane.isMonospace());
        assertFalse(pane.isAutoSize());
        assertTrue(pane.isTabInsertsTab());
    }

    @Test
    void invalidArgumentsAreRejected() {
        TextAreaBuilder builder = new TextAreaBuilder();

        assertThrows(IllegalArgumentException.class, () -> builder.rows(0));
        assertThrows(IllegalArgumentException.class, () -> builder.columns(-1));
        assertThrows(IllegalArgumentException.class, () -> builder.tabSize(0));
        assertThrows(IllegalArgumentException.class, () -> builder.maxLength(-1));
    }

    @Test
    void appliesRowsAndColumns() {
        JTextAreaPane pane = new TextAreaBuilder()
                .rows(7)
                .columns(20)
                .build();

        assertEquals(7, pane.getRows());
        assertEquals(20, pane.getTextArea().getColumns());
    }

    @Test
    void appliesWrapAndTabSettings() {
        JTextAreaPane pane = new TextAreaBuilder()
                .lineWrap(false)
                .wrapStyleWord(false)
                .tabSize(4)
                .build();
        JTextArea area = pane.getTextArea();

        assertFalse(area.getLineWrap());
        assertFalse(area.getWrapStyleWord());
        assertEquals(4, area.getTabSize());
    }

    @Test
    void readOnlyBlocksEditing() {
        JTextAreaPane pane = new TextAreaBuilder("内容")
                .readOnly(true)
                .build();

        assertTrue(pane.isReadOnly());
        assertFalse(pane.getTextArea().isEditable());
    }

    @Test
    void monospaceSwitchesFontFamily() {
        JTextAreaPane pane = new TextAreaBuilder()
                .monospace(true)
                .build();

        assertTrue(pane.isMonospace());
        assertEquals(Font.MONOSPACED, pane.getTextArea().getFont().getFamily());
    }

    @Test
    void maxLengthRejectsOversizedInput() throws Exception {
        JTextAreaPane pane = new TextAreaBuilder()
                .maxLength(3)
                .build();
        JTextArea area = pane.getTextArea();

        area.getDocument().insertString(0, "abc", null);
        assertEquals("abc", area.getText());

        area.getDocument().insertString(3, "d", null);
        assertEquals("abc", area.getText(), "超出上限的编辑应当被拒绝");
    }

    @Test
    void autoSizeKeepsRowsInRange() {
        JTextAreaPane pane = new TextAreaBuilder()
                .rows(3)
                .autoSize(true)
                .build();

        pane.setText("一\n二\n三\n四\n五");

        assertEquals(3, pane.getRows());
    }

    @Test
    void onChangeReportsCurrentText() throws Exception {
        AtomicReference<String> latest = new AtomicReference<>();

        JTextAreaPane pane = new TextAreaBuilder()
                .onChange(latest::set)
                .build();

        pane.getTextArea().getDocument().insertString(0, "hi", null);

        assertEquals("hi", latest.get());
    }

    @Test
    void regexValidationFlagsInvalidText() throws Exception {
        AtomicBoolean valid = new AtomicBoolean(true);

        JTextAreaPane pane = new TextAreaBuilder()
                .regex("\\d+", "只能填数字")
                .onValidation(valid::set)
                .build();
        JTextArea area = pane.getTextArea();

        area.getDocument().insertString(0, "abc", null);

        assertFalse(valid.get(), "非法文本应触发校验失败回调");
        Object style = area.getClientProperty(FlatClientProperties.STYLE);
        assertTrue(style instanceof String && ((String) style).contains("error"),
                "非法文本应切换为错误色边框样式");
    }

    @Test
    void commonPropertiesAreForwardedToTextArea() {
        Font font = new Font(Font.SERIF, Font.PLAIN, 16);
        Color foreground = new Color(0x11, 0x22, 0x33);

        JTextAreaPane pane = new TextAreaBuilder()
                .font(font)
                .foreground(foreground)
                .background(Color.WHITE)
                .tooltip("提示")
                .enabled(false)
                .build();
        JTextArea area = pane.getTextArea();

        assertEquals(font, area.getFont());
        assertEquals(foreground, area.getForeground());
        assertEquals(Color.WHITE, area.getBackground());
        assertEquals("提示", area.getToolTipText());
        assertFalse(area.isEnabled());
    }

    @Test
    void builderCanOnlyBuildOnce() {
        TextAreaBuilder builder = new TextAreaBuilder();
        builder.build();

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void textAreaFactoryBuildsTextAreaPane() {
        assertInstanceOf(JTextAreaPane.class, new TextAreaBuilder().build());
    }
}
