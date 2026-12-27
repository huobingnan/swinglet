package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JPopupMenu;
import java.awt.Component;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JBreadcrumbTest {

    private static JBreadcrumb breadcrumb(String... texts) {
        JBreadcrumb breadcrumb = new JBreadcrumb();
        List<BreadcrumbItem> items = new ArrayList<>();
        for (String text : texts) {
            items.add(BreadcrumbItem.of(text));
        }
        breadcrumb.setItems(items);
        return breadcrumb;
    }

    @Test
    void defaultSeparatorIsSlashAndCurrentIsLastItem() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品");

        assertEquals("/", breadcrumb.getSeparator().getText());
        assertEquals(1, breadcrumb.getCurrentIndex());
        assertEquals("面包屑", breadcrumb.getAccessibleContext().getAccessibleName());
    }

    @Test
    void itemsCanBeReplacedAndExtended() {
        JBreadcrumb breadcrumb = new JBreadcrumb();
        assertTrue(breadcrumb.getItems().isEmpty());
        assertEquals(-1, breadcrumb.getCurrentIndex());

        breadcrumb.setItems(List.of(BreadcrumbItem.of("首页")));
        breadcrumb.addItem(BreadcrumbItem.of("商品"));

        assertEquals(2, breadcrumb.getItems().size());
        assertEquals("商品", breadcrumb.getItems().get(1).getText());
        assertThrows(UnsupportedOperationException.class,
                () -> breadcrumb.getItems().add(BreadcrumbItem.of("更多")));
    }

    @Test
    void currentIndexIsClamped() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品", "详情");

        breadcrumb.setCurrentIndex(99);
        assertEquals(2, breadcrumb.getCurrentIndex());

        breadcrumb.setCurrentIndex(-1);
        assertEquals(2, breadcrumb.getCurrentIndex());

        breadcrumb.setCurrentIndex(0);
        assertEquals(0, breadcrumb.getCurrentIndex());
    }

    @Test
    void navigateFiresCallbackForNavigableItem() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品");
        List<BreadcrumbItem> navigated = new ArrayList<>();
        breadcrumb.setOnNavigate(navigated::add);

        assertTrue(breadcrumb.navigate(0));
        assertEquals(1, navigated.size());
        assertEquals("首页", navigated.get(0).getText());
    }

    @Test
    void navigateIgnoresCurrentDisabledAndNonClickableItems() {
        JBreadcrumb breadcrumb = new JBreadcrumb();
        breadcrumb.setItems(List.of(
                BreadcrumbItem.of("首页"),
                BreadcrumbItem.of("禁用").disabled(true),
                BreadcrumbItem.of("商品")));
        List<BreadcrumbItem> navigated = new ArrayList<>();
        breadcrumb.setOnNavigate(navigated::add);

        assertFalse(breadcrumb.navigate(2), "当前项不可导航");
        assertFalse(breadcrumb.navigate(1), "禁用项不可导航");
        assertFalse(breadcrumb.navigate(9), "越界索引不可导航");
        assertTrue(breadcrumb.navigate(0));
        assertEquals(1, navigated.size());

        breadcrumb.setClickable(false);
        assertFalse(breadcrumb.navigate(0));
        assertEquals(1, navigated.size());
    }

    @Test
    void disabledComponentBlocksNavigation() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品");
        List<BreadcrumbItem> navigated = new ArrayList<>();
        breadcrumb.setOnNavigate(navigated::add);

        breadcrumb.setEnabled(false);
        assertFalse(breadcrumb.navigate(0));
        assertTrue(navigated.isEmpty());
    }

    @Test
    void separatorCanBeTextOrIcon() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品");

        breadcrumb.setSeparator(BreadcrumbSeparator.text(">"));
        assertEquals(">", breadcrumb.getSeparator().getText());

        breadcrumb.setSeparator(null);
        assertEquals("/", breadcrumb.getSeparator().getText());
    }

    @Test
    void showsAllItemsWhenWidthIsSufficient() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品列表", "商品详情");
        breadcrumb.setSize(2000, 30);
        breadcrumb.doLayout();

        assertEquals(List.of(0, 1, 2), breadcrumb.getVisibleItemIndexes());
        assertTrue(breadcrumb.getHiddenItems().isEmpty());
    }

    @Test
    void collapsesMiddleItemsWhenWidthIsInsufficient() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品列表", "分类目录", "商品详情");
        breadcrumb.setSize(120, 30);
        breadcrumb.doLayout();

        List<Integer> visible = breadcrumb.getVisibleItemIndexes();
        assertEquals(0, visible.get(0).intValue());
        assertEquals(3, visible.get(visible.size() - 1).intValue());
        assertTrue(visible.size() < 4, "中间层级应被折叠");
        assertFalse(breadcrumb.getHiddenItems().isEmpty());
    }

    @Test
    void collapsibleCanBeDisabled() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品列表", "分类目录", "商品详情");
        breadcrumb.setCollapsible(false);
        breadcrumb.setSize(120, 30);
        breadcrumb.doLayout();

        assertEquals(List.of(0, 1, 2, 3), breadcrumb.getVisibleItemIndexes());
        assertTrue(breadcrumb.getHiddenItems().isEmpty());
    }

    @Test
    void overflowMenuListsHiddenItems() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品列表", "分类目录", "商品详情");
        breadcrumb.setSize(120, 30);
        breadcrumb.doLayout();

        JPopupMenu menu = breadcrumb.createOverflowMenu();
        assertNotNull(menu);
        assertEquals(breadcrumb.getHiddenItems().size(), menu.getComponentCount());
    }

    @Test
    void noOverflowMenuWithoutHiddenItems() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品");
        breadcrumb.setSize(2000, 30);
        breadcrumb.doLayout();

        assertNull(breadcrumb.createOverflowMenu());
    }

    @Test
    void clickingItemTriggersNavigation() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品");
        List<BreadcrumbItem> navigated = new ArrayList<>();
        breadcrumb.setOnNavigate(navigated::add);

        JLabel first = null;
        for (Component child : breadcrumb.getComponents()) {
            if (child instanceof JLabel label && "首页".equals(label.getText())) {
                first = label;
                break;
            }
        }
        assertNotNull(first);

        first.dispatchEvent(new MouseEvent(first, MouseEvent.MOUSE_CLICKED, 0,
                MouseEvent.BUTTON1, 0, 0, 1, false, MouseEvent.BUTTON1));

        assertEquals(1, navigated.size());
        assertEquals("首页", navigated.get(0).getText());
    }

    @Test
    void accessibleDescriptionListsAllLevels() {
        JBreadcrumb breadcrumb = breadcrumb("首页", "商品");

        assertEquals("首页 / 商品", breadcrumb.getAccessibleContext().getAccessibleDescription());
    }
}
