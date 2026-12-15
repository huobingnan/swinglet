package buddha.swinglet.component;

import buddha.swinglet.builder.MultiSelectComboBoxBuilder;

import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JMultiSelectComboBoxTest {

    @Test
    void factoryBuildsComboBoxWithItems() {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(List.of("A", "B"))
                .build();

        assertEquals(List.of("A", "B"), combo.getItems());
        assertTrue(combo.getSelectedItems().isEmpty());
    }

    @Test
    void placeholderAndSummaryFollowSelection() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("A", "B", "C", "D"))
                .placeholder("请选择")
                .build();

        assertEquals("请选择", combo.summaryText());

        SwingUtilities.invokeAndWait(() -> combo.setSelectedItems(List.of("A")));
        assertEquals("A", combo.summaryText());

        SwingUtilities.invokeAndWait(() -> combo.setSelectedItems(List.of("A", "B")));
        assertEquals("A, B", combo.summaryText());

        SwingUtilities.invokeAndWait(() -> combo.setSelectedItems(List.of("A", "B", "D")));
        assertEquals("A, B +1", combo.summaryText());
    }

    @Test
    void selectionListenerRunsOnEdt() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(List.of("A", "B"))
                .build();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean onEdt = new AtomicBoolean();

        combo.onSelectionChange(selected -> {
            onEdt.set(SwingUtilities.isEventDispatchThread());
            latch.countDown();
        });
        SwingUtilities.invokeAndWait(() -> combo.setSelectedItems(List.of("B")));

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertTrue(onEdt.get());
        assertEquals(List.of("B"), combo.getSelectedItems());
    }

    @Test
    void disabledItemsCannotBeToggled() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("A", "B", "C"))
                .disabledPredicate("B"::equals)
                .build();

        assertTrue(combo.isItemDisabled("B"));
        assertFalse(combo.isItemDisabled("A"));

        SwingUtilities.invokeAndWait(() -> combo.toggleItem("B"));
        assertFalse(combo.isSelected("B"));

        SwingUtilities.invokeAndWait(combo::selectAll);
        assertTrue(combo.isSelected("A"));
        assertTrue(combo.isSelected("C"));
        assertFalse(combo.isSelected("B"));
    }

    @Test
    void filterIsDelegatedToModel() {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("Alpha", "Beta", "Gamma"))
                .build();

        assertEquals(List.of("Gamma"), combo.getFilteredItems("mm"));
    }

    @Test
    void setItemsRetainsExistingSelection() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("A", "B", "C"))
                .build();
        SwingUtilities.invokeAndWait(() -> combo.setSelectedItems(List.of("A", "C")));

        SwingUtilities.invokeAndWait(() -> combo.setItems(List.of("A", "B")));

        assertEquals(List.of("A"), combo.getSelectedItems());
    }

    @Test
    void clearSelectionAndSelectAll() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("A", "B"))
                .build();

        SwingUtilities.invokeAndWait(combo::selectAll);
        assertEquals(List.of("A", "B"), combo.getSelectedItems());

        SwingUtilities.invokeAndWait(combo::clearSelection);
        assertTrue(combo.getSelectedItems().isEmpty());
    }



    @Test
    void invertSelectionTogglesAllEnabledItems() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("A", "B", "C"))
                .selectedItems(List.of("A"))
                .build();

        SwingUtilities.invokeAndWait(combo::invertSelection);

        assertEquals(List.of("B", "C"), combo.getSelectedItems());
    }

    @Test
    void invertVisibleTouchesFilteredItemsOnly() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("Alpha", "Beta", "Gamma"))
                .selectedItems(List.of("Alpha"))
                .build();

        SwingUtilities.invokeAndWait(() -> combo.invertVisible("Ga"));

        assertEquals(List.of("Alpha", "Gamma"), combo.getSelectedItems());
    }

    @Test
    void invertSkipsDisabledItems() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("A", "B", "C"))
                .disabledPredicate("B"::equals)
                .selectedItems(List.of("A", "B"))
                .build();

        SwingUtilities.invokeAndWait(combo::invertSelection);

        assertEquals(List.of("B", "C"), combo.getSelectedItems());
    }

    @Test
    void popupSearchFiltersVisibleItems() throws Exception {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(
                        List.of("Alpha", "Beta", "Gamma"))
                .searchable(true)
                .build();

        SwingUtilities.invokeAndWait(() -> {
            MultiSelectPopup<String> popup = combo.popup();
            popup.refreshList();
            assertEquals(3, popup.visibleItemCount());
            popup.setSearchText("Ga");
            assertEquals(1, popup.visibleItemCount());
        });
    }

    @Test
    void popupHeightMustBePositive() {
        MultiSelectComboBoxBuilder<String> builder = new MultiSelectComboBoxBuilder<>();
        assertThrows(IllegalArgumentException.class, () -> builder.popupHeight(0));
    }

    @Test
    void builderOptionsAreApplied() {
        JMultiSelectComboBox<String> combo = new MultiSelectComboBoxBuilder<>(List.of("A"))
                .searchable(true)
                .selectAllVisible(false)
                .invertVisible(false)
                .clearable(false)
                .build();

        assertTrue(combo.isSearchable());
        assertFalse(combo.isSelectAllVisible());
        assertFalse(combo.isInvertVisible());
        assertFalse(combo.isClearable());
    }
}
