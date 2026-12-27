package buddha.swinglet.builder;

import buddha.swinglet.component.JSelectableLabel;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.awt.datatransfer.Clipboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabelBuilderTest {

    @Test
    void buildsNativeLabel() {
        JLabel label = new LabelBuilder("名称").build();

        assertEquals("名称", label.getText());
    }

    @Test
    void selectableLabelIsStillAJLabel() {
        JLabel label = new LabelBuilder("订单号 12345").selectable(true).build();

        JSelectableLabel selectable = assertInstanceOf(JSelectableLabel.class, label);
        assertEquals("订单号 12345", selectable.getText());
        assertTrue(selectable.isFocusable());
    }

    @Test
    void plainLabelStaysPlain() {
        JLabel label = new LabelBuilder("普通标签").build();

        assertEquals(JLabel.class, label.getClass());
    }

    @Test
    void onCopyIsWiredToTheLabel() {
        JSelectableLabel label = (JSelectableLabel) new LabelBuilder("可复制")
                .selectable(true)
                .onCopy(text -> {
                })
                .build();
        Clipboard clipboard = new Clipboard("test");
        label.setClipboard(clipboard);

        label.selectAll();
        assertTrue(label.copySelection());
    }

    @Test
    void titleVariantUsesBoldFont() {
        JLabel label = new LabelBuilder("标题").title().build();

        assertNotNull(label.getFont());
        assertTrue(label.getFont().isBold());
    }
}
