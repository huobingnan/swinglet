package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MultiSelectModelTest {

    @Test
    void deduplicatesItems() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B", "A", "C"));

        assertEquals(List.of("A", "B", "C"), model.getItems());
    }

    @Test
    void selectionFollowsItemOrder() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B", "C"));
        model.setSelectedItems(List.of("C", "A"));

        assertEquals(List.of("A", "C"), model.getSelectedItems());
        assertTrue(model.isSelected("A"));
        assertFalse(model.isSelected("B"));
    }

    @Test
    void ignoresUnknownSelectedItems() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B"));
        model.setSelectedItems(List.of("B", "X"));

        assertEquals(List.of("B"), model.getSelectedItems());
    }

    @Test
    void toggleSkipsDisabledItems() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B"));
        model.setDisabledPredicate("B"::equals);

        model.toggle("B");
        assertFalse(model.isSelected("B"));

        model.toggle("A");
        assertTrue(model.isSelected("A"));
    }

    @Test
    void filterIsCaseInsensitive() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("Alpha", "Beta", "Gamma"));

        assertEquals(List.of("Gamma"), model.getFilteredItems("mm"));
        assertEquals(List.of("Alpha"), model.getFilteredItems("AL"));
        assertEquals(List.of("Alpha", "Beta", "Gamma"), model.getFilteredItems(""));
    }

    @Test
    void selectAllRespectsFilterAndDisabled() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("Alpha", "Beta", "Gamma"));
        model.setDisabledPredicate("Beta"::equals);

        model.selectAll("a");

        assertEquals(List.of("Alpha", "Gamma"), model.getSelectedItems());
    }

    @Test
    void setItemsRetainsStillExistingSelection() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B", "C"));
        model.setSelectedItems(List.of("A", "C"));

        model.setItems(List.of("A", "B"));

        assertEquals(List.of("A"), model.getSelectedItems());
    }


    @Test
    void invertTogglesSelectedState() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B", "C"));
        model.setSelectedItems(List.of("A"));

        model.invert(null);

        assertEquals(List.of("B", "C"), model.getSelectedItems());
    }

    @Test
    void invertSkipsDisabledItems() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B", "C"));
        model.setDisabledPredicate("B"::equals);
        model.setSelectedItems(List.of("A", "B"));

        model.invert(null);

        assertEquals(List.of("B", "C"), model.getSelectedItems());
    }

    @Test
    void invertOnlyTouchesFilteredItems() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("Alpha", "Beta", "Gamma"));
        model.setSelectedItems(List.of("Alpha"));

        model.invert("Ga");

        assertEquals(List.of("Alpha", "Gamma"), model.getSelectedItems());
    }

    @Test
    void clearSelectionClearsEverything() {
        MultiSelectModel<String> model = new MultiSelectModel<>();
        model.setItems(List.of("A", "B"));
        model.setSelectedItems(List.of("A", "B"));

        model.clearSelection();

        assertTrue(model.getSelectedItems().isEmpty());
        assertEquals(0, model.getSelectionCount());
    }
}
