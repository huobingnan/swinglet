package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JTreeSelect;
import buddha.swingnext.component.TreeSelectNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeSelectBuilderTest {

    @Test
    void buildsConfiguredTreeSelect() {
        JTreeSelect<String> select = SwingNext.treeSelect(List.of(
                        TreeSelectNode.of("design", "设计")
                                .child(TreeSelectNode.of("ui", "UI 设计")),
                        TreeSelectNode.of("dev", "研发")))
                .values(List.of("ui"))
                .multiple(true)
                .checkable(true)
                .showSearch(false)
                .allowClear(false)
                .expandAll(false)
                .placeholder("选择分类")
                .build();

        assertEquals(List.of("ui"), select.getSelectedValues());
        assertEquals(List.of("UI 设计"), select.getSelectedLabels());
        assertTrue(select.isMultiple());
        assertTrue(select.isCheckable());
        assertFalse(select.isShowSearch());
        assertFalse(select.isAllowClear());
        assertFalse(select.isExpandAll());
    }
}
