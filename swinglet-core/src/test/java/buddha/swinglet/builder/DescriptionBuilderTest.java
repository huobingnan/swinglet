package buddha.swinglet.builder;

import buddha.swinglet.component.DescriptionLayout;
import buddha.swinglet.component.JDescription;
import buddha.swinglet.component.JSelectableLabel;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DescriptionBuilderTest {

    @Test
    void appliesPropertiesAndItems() {
        JDescription description = new DescriptionBuilder()
                .title("订单详情")
                .columns(2)
                .bordered(false)
                .layout(DescriptionLayout.HORIZONTAL)
                .item("Product", "Cloud Database")
                .item("Status", "Running", 2)
                .section("Config Info")
                .build();

        assertEquals("订单详情", description.getTitle());
        assertEquals(2, description.getColumns());
        assertFalse(description.isBordered());
        assertEquals(DescriptionLayout.HORIZONTAL, description.getDescriptionLayout());
        assertEquals(3, description.getItems().size());
        assertEquals(2, description.getItems().get(1).getSpan());
        assertTrue(description.getItems().get(2).isSection());
    }

    @Test
    void valuesAreSelectableByDefault() {
        JDescription description = new DescriptionBuilder()
                .item("订单号", "HT-2026-00128")
                .build();

        assertTrue(description.isSelectable());
        JLabel value = assertInstanceOf(JLabel.class, findValue(description));
        assertInstanceOf(JSelectableLabel.class, value);
        assertEquals("HT-2026-00128", value.getText());
    }

    @Test
    void valuesCanBeTurnedOff() {
        JDescription description = new DescriptionBuilder()
                .item("订单号", "HT-2026-00128")
                .selectable(false)
                .build();

        assertFalse(description.isSelectable());
        assertEquals(JLabel.class, findValue(description).getClass());
    }

    private static Component findValue(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && "HT-2026-00128".equals(label.getText())) {
                return child;
            }
            if (child instanceof Container container) {
                Component found = findValue(container);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    void rejectsInvalidColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> new DescriptionBuilder().columns(0));
        assertThrows(IllegalArgumentException.class,
                () -> new DescriptionBuilder().columns(13));
    }
}
