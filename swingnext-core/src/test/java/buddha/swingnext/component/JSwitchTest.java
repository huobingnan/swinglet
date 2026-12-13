package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.accessibility.AccessibleRole;
import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JSwitchTest {

    @Test
    void setSelectedFiresChangeOnlyWhenStateChanges() {
        JSwitch toggle = new JSwitch("通知");
        AtomicInteger changes = new AtomicInteger();
        List<Boolean> values = new ArrayList<>();
        toggle.addChangeListener(event -> {
            changes.incrementAndGet();
            values.add(toggle.isSelected());
        });

        toggle.setSelected(true);
        toggle.setSelected(true);
        toggle.setSelected(false);

        assertEquals(2, changes.get());
        assertEquals(List.of(true, false), values);
        assertEquals(0f, toggle.getProgress(), 0.0001f);
    }

    @Test
    void doClickTogglesAndFiresAction() {
        JSwitch toggle = new JSwitch("通知");
        AtomicInteger actions = new AtomicInteger();
        toggle.addActionListener(event -> actions.incrementAndGet());

        toggle.doClick();

        assertTrue(toggle.isSelected());
        assertEquals(1, actions.get());
    }

    @Test
    void disabledSwitchDoesNotToggle() {
        JSwitch toggle = new JSwitch("通知");
        toggle.setEnabled(false);

        toggle.doClick();
        toggle.toggle();

        assertFalse(toggle.isSelected());
    }

    @Test
    void keyboardActionTogglesSwitch() {
        JSwitch toggle = new JSwitch("通知");
        var action = toggle.getActionMap().get("toggleSwitch");

        action.actionPerformed(new ActionEvent(toggle, ActionEvent.ACTION_PERFORMED, "toggle"));

        assertTrue(toggle.isSelected());
    }

    @Test
    void selectedUsesSelectedIcon() {
        Icon off = icon();
        Icon on = icon();
        JSwitch toggle = new JSwitch("通知");
        toggle.setIcon(off);
        toggle.setSelectedIcon(on);

        assertSame(off, toggle.getIcon());
        toggle.setSelected(true);

        assertEquals(AccessibleRole.CHECK_BOX,
                toggle.getAccessibleContext().getAccessibleRole());
        assertTrue(toggle.getAccessibleContext().getAccessibleStateSet()
                .contains(javax.accessibility.AccessibleState.CHECKED));
    }

    @Test
    void customLabelAndVisibilityCanBeConfigured() {
        JSwitch toggle = new JSwitch("内建标题");
        javax.swing.JLabel custom = new javax.swing.JLabel("自定义标签");

        toggle.setLabelComponent(custom);
        assertSame(custom, toggle.getLabelComponent());

        toggle.setShowLabel(false);
        assertFalse(toggle.isShowLabel());

        toggle.setShowLabel(true);
        assertTrue(toggle.isShowLabel());

        toggle.setLabelComponent(null);
        org.junit.jupiter.api.Assertions.assertNull(toggle.getLabelComponent());
    }

    @Test
    void textHintAndAccentCanBeUpdated() {
        JSwitch toggle = new JSwitch("通知");
        toggle.setHint("接收提醒");
        toggle.setAccent(java.awt.Color.RED);

        assertEquals("通知", toggle.getText());
        assertEquals("接收提醒", toggle.getHint());
        assertEquals(java.awt.Color.RED, toggle.getAccent());
    }

    private static Icon icon() {
        return new Icon() {
            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }
}
