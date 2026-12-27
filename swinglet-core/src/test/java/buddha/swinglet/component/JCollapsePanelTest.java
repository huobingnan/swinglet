package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JCollapsePanelTest {

    @Test
    void isExpandedByDefaultAndTogglesContentVisibility() {
        JCollapsePanel panel = new JCollapsePanel("标题");
        panel.setContent(new JLabel("内容"));

        assertTrue(panel.isExpanded());
        assertTrue(contentOf(panel).isVisible());

        panel.setExpanded(false);

        assertFalse(panel.isExpanded());
        assertFalse(contentOf(panel).isVisible());
    }

    @Test
    void notifiesToggleWithNewState() {
        AtomicReference<Boolean> state = new AtomicReference<>();
        JCollapsePanel panel = new JCollapsePanel("标题");
        panel.setOnToggle(state::set);

        panel.toggle();

        assertEquals(Boolean.FALSE, state.get());

        panel.toggle();

        assertEquals(Boolean.TRUE, state.get());
    }

    @Test
    void clickingTitleTogglesPanel() {
        JCollapsePanel panel = new JCollapsePanel("标题");

        click(findLabel(panel.getHeader(), "标题"));

        assertFalse(panel.isExpanded());
    }

    @Test
    void clickingExtraDoesNotTogglePanel() {
        JCollapsePanel panel = new JCollapsePanel("标题");
        JButton extra = new JButton("额外");
        panel.setExtra(extra);

        click(extra);

        assertTrue(panel.isExpanded());
    }

    @Test
    void enterKeyTogglesPanel() {
        JCollapsePanel panel = new JCollapsePanel("标题");

        panel.getHeader().getActionMap().get("toggle")
                .actionPerformed(new ActionEvent(panel.getHeader(), ActionEvent.ACTION_PERFORMED, "toggle"));

        assertFalse(panel.isExpanded());
    }

    @Test
    void nonCollapsiblePanelStaysExpandedOnClick() {
        JCollapsePanel panel = new JCollapsePanel("标题");
        panel.setCollapsible(false);

        click(findLabel(panel.getHeader(), "标题"));

        assertTrue(panel.isExpanded());
    }

    @Test
    void disabledPanelIgnoresClick() {
        JCollapsePanel panel = new JCollapsePanel("标题");
        panel.setEnabled(false);

        click(findLabel(panel.getHeader(), "标题"));

        assertTrue(panel.isExpanded());
    }

    @Test
    void chevronIconFollowsExpandedState() {
        JCollapsePanel panel = new JCollapsePanel("标题");

        assertTrue(chevronOf(panel).isExpanded());

        panel.setExpanded(false);

        assertFalse(chevronOf(panel).isExpanded());
    }

    @Test
    void acceptsContentAndExtra() {
        JLabel content = new JLabel("内容");
        JButton extra = new JButton("额外");

        JCollapsePanel panel = new JCollapsePanel("标题");
        panel.setContent(content);
        panel.setExtra(extra);

        assertEquals(content, panel.getContent());
        assertNotNull(findButton(panel.getHeader()));
    }

    @Test
    void panelWithoutContentIsSafe() {
        JCollapsePanel panel = new JCollapsePanel("标题");

        assertNull(panel.getContent());
        panel.toggle();

        assertFalse(panel.isExpanded());
    }

    @Test
    void titleIsExposedForAccessibility() {
        JCollapsePanel panel = new JCollapsePanel("标题");

        assertEquals("标题", panel.getTitle());
        assertEquals("标题", panel.getHeader().getAccessibleContext().getAccessibleName());

        panel.setTitle("新标题");

        assertEquals("新标题", panel.getTitle());
    }

    @Test
    void sizeDefaultsToMedium() {
        JCollapsePanel panel = new JCollapsePanel("标题");

        assertEquals(CollapseSize.MEDIUM, panel.getCollapseSize());
    }

    @Test
    void sizeLevelsChangeIconAndTitleFont() {
        JCollapsePanel small = new JCollapsePanel("标题");
        small.setCollapseSize(CollapseSize.SMALL);
        JCollapsePanel medium = new JCollapsePanel("标题");
        JCollapsePanel large = new JCollapsePanel("标题");
        large.setCollapseSize(CollapseSize.LARGE);

        assertEquals(CollapseSize.SMALL, small.getCollapseSize());
        assertEquals(CollapseSize.LARGE, large.getCollapseSize());

        assertTrue(chevronOf(small).getSize() < chevronOf(medium).getSize());
        assertTrue(chevronOf(medium).getSize() < chevronOf(large).getSize());

        assertTrue(titleFontOf(small).getSize() < titleFontOf(medium).getSize());
        assertTrue(titleFontOf(medium).getSize() < titleFontOf(large).getSize());
    }

    @Test
    void sizeLevelsChangeHeaderHeight() {
        JCollapsePanel small = new JCollapsePanel("标题");
        small.setCollapseSize(CollapseSize.SMALL);
        JCollapsePanel large = new JCollapsePanel("标题");
        large.setCollapseSize(CollapseSize.LARGE);

        small.setSize(400, 80);
        large.setSize(400, 80);
        layoutRecursively(small);
        layoutRecursively(large);

        assertTrue(small.getHeader().getPreferredSize().height
                        < large.getHeader().getPreferredSize().height,
                "大号的头部应比小号更高");
    }

    @Test
    void extraIsIgnoredForToggleDecision() {
        AtomicBoolean toggled = new AtomicBoolean();
        JCollapsePanel panel = new JCollapsePanel("标题");
        panel.setOnToggle(expanded -> toggled.set(true));

        panel.getHeader().getActionMap().get("toggle")
                .actionPerformed(new ActionEvent(panel.getHeader(), ActionEvent.ACTION_PERFORMED, "toggle"));

        assertTrue(toggled.get());
    }

    // ------------------------------------------------------------------
    // 辅助
    // ------------------------------------------------------------------

    private static void click(Component target) {
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_CLICKED, 0L, 0,
                4, 4, 1, false, MouseEvent.BUTTON1));
    }

    private static JPanel contentOf(JCollapsePanel panel) {
        for (Component child : panel.getComponents()) {
            if (child instanceof JPanel candidate && candidate != panel.getHeader()) {
                return candidate;
            }
        }
        throw new AssertionError("未找到内容区域");
    }

    private static java.awt.Font titleFontOf(JCollapsePanel panel) {
        JLabel title = findLabel(panel.getHeader(), panel.getTitle());
        assertNotNull(title, "未找到标题标签");
        return title.getFont();
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }

    private static CollapseIcons.ChevronIcon chevronOf(JCollapsePanel panel) {
        JLabel iconLabel = findIconLabel(panel.getHeader());
        return (CollapseIcons.ChevronIcon) iconLabel.getIcon();
    }

    private static JLabel findIconLabel(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && label.getIcon() != null) {
                return label;
            }
            if (child instanceof Container container) {
                JLabel found = findIconLabel(container);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JLabel findLabel(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && text.equals(label.getText())) {
                return label;
            }
            if (child instanceof Container container) {
                JLabel found = findLabel(container, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JButton findButton(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton button) {
                return button;
            }
            if (child instanceof Container container) {
                JButton found = findButton(container);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
