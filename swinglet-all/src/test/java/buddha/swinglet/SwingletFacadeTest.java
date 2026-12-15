package buddha.swinglet;

import net.miginfocom.swing.MigLayout;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SwingletFacadeTest {

    @Test
    void builderFactoriesRemainAvailableThroughFacade() {
        JButton button = Swinglet.button("保存").primary().build();

        assertEquals("保存", button.getText());
    }

    @Test
    void vboxBuildsTwoRowPanel() {
        JPanel panel = Swinglet.vBox(8)
                .add(Swinglet.label("A"))
                .add(Swinglet.label("B"))
                .build();

        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
        assertEquals("A", ((JLabel) panel.getComponent(0)).getText());
        assertEquals("B", ((JLabel) panel.getComponent(1)).getText());
    }

    @Test
    void hboxBuildsHorizontalPanel() {
        JPanel panel = Swinglet.hBox(4)
                .add(Swinglet.button("确定"))
                .add(Swinglet.button("取消"))
                .build();

        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
    }

    @Test
    void rejectsNegativeGap() {
        assertThrows(IllegalArgumentException.class, () -> Swinglet.vBox(-1));
        assertThrows(IllegalArgumentException.class, () -> Swinglet.hBox(-1));
    }
}
