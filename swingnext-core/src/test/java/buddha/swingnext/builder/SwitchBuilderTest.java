package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JSwitch;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwitchBuilderTest {

    @Test
    void appliesProperties() {
        Icon off = icon();
        Icon on = icon();
        JSwitch toggle = SwingNext.switchButton("通知")
                .hint("接收桌面通知")
                .icon(off)
                .selectedIcon(on)
                .selected(true)
                .accent(java.awt.Color.RED)
                .build();

        assertEquals("通知", toggle.getText());
        assertEquals("接收桌面通知", toggle.getHint());
        assertEquals(off, toggle.getIcon());
        assertEquals(on, toggle.getSelectedIcon());
        assertTrue(toggle.isSelected());
        assertEquals(java.awt.Color.RED, toggle.getAccent());
    }

    @Test
    void supportsCustomLabelAndCompactMode() {
        JSwitch toggle = SwingNext.switchButton("通知")
                .label(new javax.swing.JLabel("自定义"))
                .showLabel(false)
                .showIcon(false)
                .build();

        assertFalse(toggle.isShowLabel());
        assertFalse(toggle.isShowIcon());
        assertEquals("自定义", ((javax.swing.JLabel) toggle.getLabelComponent()).getText());
    }

    @Test
    void compactHidesLabelAndIcon() {
        JSwitch toggle = SwingNext.switchButton("通知").compact().build();

        assertFalse(toggle.isShowLabel());
        assertFalse(toggle.isShowIcon());
    }

    @Test
    void onChangeRunsOnClick() {
        AtomicBoolean value = new AtomicBoolean();
        AtomicInteger changes = new AtomicInteger();
        JSwitch toggle = SwingNext.switchButton("通知")
                .onChange(on -> {
                    changes.incrementAndGet();
                    value.set(on);
                })
                .build();

        toggle.doClick();

        assertEquals(1, changes.get());
        assertTrue(value.get());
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
