package buddha.swingnext.builder;

import buddha.swingnext.component.JEventPanel;
import buddha.swingnext.SwingNext;
import net.miginfocom.swing.MigLayout;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PanelBuilderTest {

    @Test
    void buildsPanelWithMigLayoutAndChildren() {
        JPanel panel = SwingNext.panel("fill, insets 20", "[][grow,fill]", "[]12[]")
                .add(SwingNext.label("名称"))
                .add(SwingNext.button("保存").build(), "growx, wrap")
                .build();

        assertInstanceOf(JEventPanel.class, panel);
        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
        assertEquals("名称", ((javax.swing.JLabel) panel.getComponent(0)).getText());
    }

    @Test
    void vboxBuildsTwoRowPanel() {
        JPanel panel = SwingNext.vBox(8)
                .add(SwingNext.label("A"))
                .add(SwingNext.label("B"))
                .build();

        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
    }

    @Test
    void rejectsNegativeGap() {
        assertThrows(IllegalArgumentException.class, () -> SwingNext.vBox(-1));
    }
}
