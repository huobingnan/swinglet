package buddha.swinglet.builder;

import buddha.swinglet.component.JCollapse;
import buddha.swinglet.component.JCollapsePanel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JCollapseBuilderTest {

    @Test
    void buildsGroupWithPanels() {
        JCollapse group = new JCollapseBuilder()
                .panel(new JCollapsePanelBuilder("第一项").build())
                .panel(new JCollapsePanelBuilder("第二项").build())
                .build();

        assertEquals(2, group.getPanels().size());
        assertEquals("第一项", group.getPanels().get(0).getTitle());
    }

    @Test
    void acceptsPanelBuilders() {
        JCollapse group = new JCollapseBuilder()
                .panel(new JCollapsePanelBuilder("第一项"))
                .build();

        assertEquals(1, group.getPanels().size());
    }

    @Test
    void accordionCanBeEnabled() {
        JCollapse group = new JCollapseBuilder()
                .panel(new JCollapsePanelBuilder("第一项").build())
                .panel(new JCollapsePanelBuilder("第二项").build())
                .accordion(true)
                .build();

        assertTrue(group.isAccordion());
        assertTrue(group.getPanels().get(0).isExpanded());
        assertFalse(group.getPanels().get(1).isExpanded());
    }

    @Test
    void borderCanBeDisabled() {
        JCollapse group = new JCollapseBuilder()
                .bordered(false)
                .build();

        assertFalse(group.isBordered());
        assertNull(group.getBorder());
    }

    @Test
    void borderIsShownByDefault() {
        JCollapse group = new JCollapseBuilder().build();

        assertTrue(group.isBordered());
        assertNotNull(group.getBorder());
    }
}
