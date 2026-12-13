package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JDescriptionTest {

    @Test
    void addItemsAndSections() {
        JDescription description = new JDescription();
        description.addItem("Product", "Cloud Database");
        description.addItem("Usage Time", "2019-04-24", 2);
        description.addSection("Config Info");
        description.addItem("Region", "cn-hangzhou");

        List<JDescriptionItem> items = description.getItems();
        assertEquals(4, items.size());
        assertEquals("Product", items.get(0).getLabel());
        assertEquals("Cloud Database", items.get(0).getValue());
        assertEquals(2, items.get(1).getSpan());
        assertTrue(items.get(2).isSection());
        assertEquals("Config Info", items.get(2).getLabel());
    }

    @Test
    void setItemsReplacesAndClearRemovesAll() {
        JDescription description = new JDescription();
        description.addItem("Product", "Cloud Database");

        description.setItems(List.of(
                JDescriptionItem.of("Billing Mode", "Prepaid"),
                JDescriptionItem.section("Config Info")));

        assertEquals(2, description.getItems().size());
        assertEquals("Billing Mode", description.getItems().get(0).getLabel());

        description.clear();
        assertTrue(description.getItems().isEmpty());
    }

    @Test
    void columnsAreClamped() {
        JDescription description = new JDescription();

        description.setColumns(0);
        assertEquals(1, description.getColumns());

        description.setColumns(99);
        assertEquals(12, description.getColumns());
    }

    @Test
    void titleExtraAndLayoutCanBeConfigured() {
        JDescription description = new JDescription();
        JLabel extra = new JLabel("copy");

        description.setTitle("Order");
        description.setExtra(extra);
        description.setBordered(false);
        description.setDescriptionLayout(DescriptionLayout.HORIZONTAL);

        assertEquals("Order", description.getTitle());
        assertSame(extra, description.getExtra());
        assertFalse(description.isBordered());
        assertEquals(DescriptionLayout.HORIZONTAL, description.getDescriptionLayout());
    }

    @Test
    void valueCanBeAnyComponent() {
        JLabel value = new JLabel("Running");
        JDescription description = new JDescription();
        description.addItem("Status", value, 3);

        assertSame(value, description.getItems().get(0).getValue());
    }
}
