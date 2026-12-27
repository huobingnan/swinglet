package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JCollapseTest {

    @Test
    void keepsPanelsInOrder() {
        JCollapse group = new JCollapse();
        JCollapsePanel first = new JCollapsePanel("第一项");
        JCollapsePanel second = new JCollapsePanel("第二项");

        group.addPanel(first);
        group.addPanel(second);

        assertEquals(2, group.getPanels().size());
        assertEquals(first, group.getPanels().get(0));
        assertEquals(second, group.getPanels().get(1));
    }

    @Test
    void lastPanelHasNoDivider() {
        JCollapse group = new JCollapse();
        JCollapsePanel first = new JCollapsePanel("第一项");
        JCollapsePanel second = new JCollapsePanel("第二项");

        group.addPanel(first);
        group.addPanel(second);

        assertNotNull(first.getBorder(), "非末项应绘制底部分隔线");
        assertNull(second.getBorder(), "末项不应绘制底部分隔线");
    }

    @Test
    void accordionCollapsesOthersWhenOneExpands() {
        JCollapse group = new JCollapse();
        group.setAccordion(true);
        JCollapsePanel first = new JCollapsePanel("第一项");
        JCollapsePanel second = new JCollapsePanel("第二项");
        group.addPanel(first);
        group.addPanel(second);

        second.setExpanded(true);

        assertTrue(second.isExpanded());
        assertFalse(first.isExpanded());
    }

    @Test
    void withoutAccordionSeveralPanelsStayExpanded() {
        JCollapse group = new JCollapse();
        JCollapsePanel first = new JCollapsePanel("第一项");
        JCollapsePanel second = new JCollapsePanel("第二项");
        group.addPanel(first);
        group.addPanel(second);

        second.setExpanded(true);

        assertTrue(second.isExpanded());
        assertTrue(first.isExpanded());
    }

    @Test
    void enablingAccordionKeepsOnlyFirstExpandedPanel() {
        JCollapse group = new JCollapse();
        JCollapsePanel first = new JCollapsePanel("第一项");
        JCollapsePanel second = new JCollapsePanel("第二项");
        group.addPanel(first);
        group.addPanel(second);

        group.setAccordion(true);

        assertTrue(first.isExpanded());
        assertFalse(second.isExpanded());
    }

    @Test
    void borderedCanBeTurnedOff() {
        JCollapse group = new JCollapse();

        assertNotNull(group.getBorder());

        group.setBordered(false);

        assertNull(group.getBorder());
    }

    @Test
    void removedPanelIsDetached() {
        JCollapse group = new JCollapse();
        JCollapsePanel panel = new JCollapsePanel("第一项");
        group.addPanel(panel);

        group.removePanel(panel);

        assertTrue(group.getPanels().isEmpty());
    }

    @Test
    void panelsExposeTheirContent() {
        JCollapse group = new JCollapse();
        JCollapsePanel panel = new JCollapsePanel("第一项");
        panel.setContent(new JLabel("内容"));

        group.addPanel(panel);

        assertNotNull(panel.getContent());
        assertEquals("第一项", panel.getTitle());
    }
}
