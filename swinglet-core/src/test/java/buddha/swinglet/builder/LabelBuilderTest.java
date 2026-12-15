package buddha.swinglet.builder;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabelBuilderTest {

    @Test
    void buildsNativeLabel() {
        JLabel label = new LabelBuilder("名称").build();

        assertEquals("名称", label.getText());
    }

    @Test
    void titleVariantUsesBoldFont() {
        JLabel label = new LabelBuilder("标题").title().build();

        assertNotNull(label.getFont());
        assertTrue(label.getFont().isBold());
    }
}
