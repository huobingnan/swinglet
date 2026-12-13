package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.DrawerPlacement;
import buddha.swingnext.component.JDrawer;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class DrawerBuilderTest {

    @Test
    void buildsConfiguredDrawer() {
        JPanel content = new JPanel();
        JButton footer = new JButton("关闭");
        JDrawer drawer = SwingNext.drawer(content)
                .title("订单详情")
                .description("详情描述")
                .placement(DrawerPlacement.BOTTOM)
                .size(320)
                .footer(footer)
                .closeOnMaskClick(false)
                .closeOnEscape(false)
                .animated(false)
                .build();

        assertSame(content, drawer.getContent());
        assertSame(footer, drawer.getFooter());
        assertEquals("订单详情", drawer.getTitle());
        assertEquals("详情描述", drawer.getDescription());
        assertEquals(DrawerPlacement.BOTTOM, drawer.getPlacement());
        assertEquals(320, drawer.getDrawerSize());
        assertFalse(drawer.isCloseOnMaskClick());
        assertFalse(drawer.isCloseOnEscape());
        assertFalse(drawer.isAnimated());
    }

    @Test
    void rejectsTooSmallSize() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> SwingNext.drawer(new JPanel()).size(100));
    }
}
