package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ButtonBuilderTest {

    @Test
    void buildsNativeButtonWithConfiguredProperties() {
        JButton button = SwingNext.button("保存")
                .primary()
                .tooltip("保存修改")
                .onClick(event -> {
                })
                .build();

        assertEquals("保存", button.getText());
        assertEquals("保存修改", button.getToolTipText());
        assertEquals(1, button.getActionListeners().length);
        assertNotNull(button.getClientProperty(FlatClientProperties.STYLE));
    }

    @Test
    void builderIsSingleUse() {
        ButtonBuilder builder = SwingNext.button("保存");
        builder.build();

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void customizeRunsAfterBuiltInConfiguration() {
        JButton button = SwingNext.button("原名")
                .customize(target -> target.setText("自定义"))
                .build();

        assertEquals("自定义", button.getText());
    }
}
