package buddha.swinglet.builder;

import buddha.swinglet.component.CollapseIconPosition;
import buddha.swinglet.component.CollapseSize;
import buddha.swinglet.component.JCollapsePanel;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JCollapsePanelBuilderTest {

    @Test
    void buildsPanelWithTitleAndContent() {
        JLabel content = new JLabel("内容");

        JCollapsePanel panel = new JCollapsePanelBuilder("标题").content(content).build();

        assertEquals("标题", panel.getTitle());
        assertSame(content, panel.getContent());
    }

    @Test
    void acceptsContentBuilder() {
        JCollapsePanel panel = new JCollapsePanelBuilder("标题")
                .content(new LabelBuilder("名称"))
                .build();

        assertEquals("名称", ((JLabel) panel.getContent()).getText());
    }

    @Test
    void isExpandedByDefault() {
        JCollapsePanel panel = new JCollapsePanelBuilder("标题").build();

        assertTrue(panel.isExpanded());
    }

    @Test
    void collapsedPanelCanBeConfigured() {
        JCollapsePanel panel = new JCollapsePanelBuilder("标题").expanded(false).build();

        assertFalse(panel.isExpanded());
    }

    @Test
    void nonCollapsiblePanelCanBeConfigured() {
        JCollapsePanel panel = new JCollapsePanelBuilder("标题").collapsible(false).build();

        assertFalse(panel.isCollapsible());
    }

    @Test
    void iconPositionCanBeConfigured() {
        assertEquals(CollapseIconPosition.LEFT,
                new JCollapsePanelBuilder("标题").build().getIconPosition());
        assertEquals(CollapseIconPosition.RIGHT,
                new JCollapsePanelBuilder("标题")
                        .iconPosition(CollapseIconPosition.RIGHT)
                        .build()
                        .getIconPosition());
    }

    @Test
    void sizeCanBeConfigured() {
        assertEquals(CollapseSize.MEDIUM,
                new JCollapsePanelBuilder("标题").build().getCollapseSize());
        assertEquals(CollapseSize.LARGE,
                new JCollapsePanelBuilder("标题")
                        .size(CollapseSize.LARGE)
                        .build()
                        .getCollapseSize());
        assertEquals(CollapseSize.SMALL,
                new JCollapsePanelBuilder("标题")
                        .size(CollapseSize.SMALL)
                        .build()
                        .getCollapseSize());
    }

    @Test
    void toggleCallbackIsNotFiredDuringBuild() {
        boolean[] fired = {false};

        JCollapsePanel panel = new JCollapsePanelBuilder("标题")
                .expanded(false)
                .onToggle(expanded -> fired[0] = true)
                .build();

        assertFalse(fired[0]);

        panel.toggle();

        assertTrue(fired[0]);
    }
}
