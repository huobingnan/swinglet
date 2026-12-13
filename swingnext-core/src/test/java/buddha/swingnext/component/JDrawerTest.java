package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JDrawerTest {

    @Test
    void exposesConfiguration() {
        JPanel content = new JPanel();
        JPanel footer = new JPanel();
        JDrawer drawer = new JDrawer();
        drawer.setTitle("订单详情");
        drawer.setDescription("右侧抽屉");
        drawer.setContent(content);
        drawer.setFooter(footer);
        drawer.setPlacement(DrawerPlacement.LEFT);
        drawer.setDrawerSize(420);
        drawer.setCloseOnMaskClick(false);
        drawer.setCloseOnEscape(false);
        drawer.setAnimated(false);

        assertEquals("订单详情", drawer.getTitle());
        assertEquals("右侧抽屉", drawer.getDescription());
        assertSame(content, drawer.getContent());
        assertSame(footer, drawer.getFooter());
        assertEquals(DrawerPlacement.LEFT, drawer.getPlacement());
        assertEquals(420, drawer.getDrawerSize());
        assertFalse(drawer.isCloseOnMaskClick());
        assertFalse(drawer.isCloseOnEscape());
        assertFalse(drawer.isAnimated());
        assertFalse(drawer.isOpen());
    }

    @Test
    void sizeIsClampedToMinimum() {
        JDrawer drawer = new JDrawer();
        drawer.setDrawerSize(100);
        assertEquals(200, drawer.getDrawerSize());
    }

    @Test
    void closeWhenClosedIsNoOp() {
        JDrawer drawer = new JDrawer();
        drawer.close();
        assertFalse(drawer.isOpen());
    }

    @Test
    void closeButtonConfigurationDoesNotAffectHeader() {
        JDrawer drawer = new JDrawer();
        drawer.setTitle("标题");
        assertEquals("标题", drawer.getTitle());
        assertTrue(drawer.getComponentCount() >= 3);
    }
}
