package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.DescriptionLayout;
import buddha.swingnext.component.JDescription;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DescriptionBuilderTest {

    @Test
    void appliesPropertiesAndItems() {
        JDescription description = SwingNext.description()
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
    void rejectsInvalidColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> SwingNext.description().columns(0));
        assertThrows(IllegalArgumentException.class,
                () -> SwingNext.description().columns(13));
    }
}
