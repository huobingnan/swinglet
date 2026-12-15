package buddha.swinglet.builder;

import buddha.swinglet.component.JEventPanel;
import net.miginfocom.swing.MigLayout;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class PanelBuilderTest {

    @Test
    void buildsPanelWithMigLayoutAndChildren() {
        JPanel panel = new PanelBuilder("fill, insets 20", "[][grow,fill]", "[]12[]")
                .add(new LabelBuilder("名称"))
                .add(new ButtonBuilder("保存").build(), "growx, wrap")
                .build();

        assertInstanceOf(JEventPanel.class, panel);
        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
        assertEquals("名称", ((javax.swing.JLabel) panel.getComponent(0)).getText());
    }

}
