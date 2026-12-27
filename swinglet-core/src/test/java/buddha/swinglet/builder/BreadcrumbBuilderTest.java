package buddha.swinglet.builder;

import buddha.swinglet.component.BreadcrumbItem;
import buddha.swinglet.component.JBreadcrumb;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BreadcrumbBuilderTest {

    @Test
    void builderAppliesItemsSeparatorAndCurrent() {
        JBreadcrumb breadcrumb = new BreadcrumbBuilder()
                .item("首页")
                .item("商品", "/products")
                .separator(">")
                .current(0)
                .build();

        assertEquals(2, breadcrumb.getItems().size());
        assertEquals("商品", breadcrumb.getItems().get(1).getText());
        assertEquals("/products", breadcrumb.getItems().get(1).getValue());
        assertEquals(">", breadcrumb.getSeparator().getText());
        assertEquals(0, breadcrumb.getCurrentIndex());
    }

    @Test
    void builderAppliesFlags() {
        JBreadcrumb breadcrumb = new BreadcrumbBuilder()
                .item("首页")
                .clickable(false)
                .collapsible(false)
                .spacing(12)
                .build();

        assertFalse(breadcrumb.isClickable());
        assertFalse(breadcrumb.isCollapsible());
        assertEquals(12, breadcrumb.getSpacing());
    }

    @Test
    void builderRejectsNegativeSpacing() {
        assertThrows(IllegalArgumentException.class, () -> new BreadcrumbBuilder().spacing(-1));
    }

    @Test
    void builderWiresNavigationCallback() {
        List<BreadcrumbItem> navigated = new ArrayList<>();
        JBreadcrumb breadcrumb = new BreadcrumbBuilder()
                .item("首页")
                .item("商品")
                .onNavigate(navigated::add)
                .build();

        assertTrue(breadcrumb.navigate(0));
        assertEquals(1, navigated.size());
        assertEquals("首页", navigated.get(0).getText());
    }

    @Test
    void builderAcceptsItemCollection() {
        JBreadcrumb breadcrumb = new BreadcrumbBuilder()
                .items(List.of(BreadcrumbItem.of("首页"), BreadcrumbItem.of("商品")))
                .build();

        assertEquals(2, breadcrumb.getItems().size());
    }

    @Test
    void builderCanOnlyBuildOnce() {
        BreadcrumbBuilder builder = new BreadcrumbBuilder().item("首页");
        builder.build();

        assertThrows(IllegalStateException.class, builder::build);
    }
}
