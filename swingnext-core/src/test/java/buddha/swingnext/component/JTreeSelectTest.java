package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JTreeSelectTest {

    private List<TreeSelectNode<String>> items() {
        return List.of(
                TreeSelectNode.of("design", "设计")
                        .child(TreeSelectNode.of("ui", "UI 设计"))
                        .child(TreeSelectNode.of("ux", "UX 设计")),
                TreeSelectNode.of("dev", "研发")
                        .child(TreeSelectNode.of("frontend", "前端"))
                        .child(TreeSelectNode.of("backend", "后端")));
    }

    @Test
    void storesSelectedValuesAndLabels() {
        JTreeSelect<String> select = new JTreeSelect<>();
        select.setItems(items());
        select.setMultiple(true);
        select.setSelectedValues(List.of("ui", "frontend", "missing"));

        assertEquals(List.of("ui", "frontend"), select.getSelectedValues());
        assertEquals(List.of("UI 设计", "前端"), select.getSelectedLabels());
        assertEquals(2, select.getItems().size());
    }

    @Test
    void singleModeKeepsFirstValue() {
        JTreeSelect<String> select = new JTreeSelect<>();
        select.setItems(items());
        select.setMultiple(true);
        select.setSelectedValues(List.of("ui", "frontend"));
        select.setMultiple(false);

        assertEquals(List.of("ui"), select.getSelectedValues());
    }

    @Test
    void checkableImpliesMultiple() {
        JTreeSelect<String> select = new JTreeSelect<>();
        select.setCheckable(true);
        assertTrue(select.isCheckable());
        assertTrue(select.isMultiple());

        select.setEnabled(false);
        assertFalse(select.isEnabled());
    }

    @Test
    void clearingSelectionIsAvailable() {
        JTreeSelect<String> select = new JTreeSelect<>();
        select.setItems(items());
        select.setMultiple(true);
        select.setSelectedValues(List.of("ui"));
        select.setAllowClear(false);
        assertFalse(select.isAllowClear());

        select.setSelectedValues(List.of());
        assertTrue(select.getSelectedValues().isEmpty());
    }
}
