package buddha.swinglet.builder;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TableBuilderTest {

    @BeforeAll
    static void installLookAndFeel() throws Exception {
        SwingUtilities.invokeAndWait(() -> FlatLaf.setup(new FlatMacDarkLaf()));
    }

    @AfterAll
    static void restoreLookAndFeel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // 测试环境，忽略
            }
        });
    }

    @Test
    void appliesFlatLafDefaults() {
        JTable table = new TableBuilder(model()).build();

        assertEquals(36, table.getRowHeight());
        assertTrue(table.getShowHorizontalLines());
        assertFalse(table.getShowVerticalLines());
        assertTrue(table.getFillsViewportHeight());
        assertEquals(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION,
                table.getSelectionModel().getSelectionMode());
    }

    @Test
    void userStyleOverridesDefaults() {
        JTable table = new TableBuilder(model())
                .style("rowHeight: 50")
                .build();

        assertEquals(50, table.getRowHeight(), "用户 style 应覆盖默认行高");
    }

    @Test
    void keepsUserStylePropertiesWhenMerging() {
        JTable table = new TableBuilder(model())
                .style("focusWidth: 2")
                .build();

        String style = (String) table.getClientProperty(FlatClientProperties.STYLE);
        assertTrue(style.contains("focusWidth: 2"), "用户 style 应保留：" + style);
        assertTrue(style.contains("selectionArc: 8"), "默认样式应保留：" + style);
    }

    @Test
    void buildsModelFromRows() {
        JTable table = new TableBuilder()
                .rows(new Object[][]{{"a", 1}, {"b", 2}}, new String[]{"name", "value"})
                .build();

        assertEquals(2, table.getRowCount());
        assertEquals(2, table.getColumnCount());
        assertEquals("name", table.getColumnName(0));
    }

    @Test
    void appliesCustomOptions() {
        JTable table = new TableBuilder(model())
                .rowHeight(48)
                .verticalLines(true)
                .horizontalLines(false)
                .fillsViewportHeight(false)
                .selectionMode(ListSelectionModel.SINGLE_SELECTION)
                .autoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS)
                .build();

        assertEquals(48, table.getRowHeight());
        assertTrue(table.getShowVerticalLines());
        assertFalse(table.getShowHorizontalLines());
        assertFalse(table.getFillsViewportHeight());
        assertEquals(ListSelectionModel.SINGLE_SELECTION,
                table.getSelectionModel().getSelectionMode());
        assertEquals(JTable.AUTO_RESIZE_ALL_COLUMNS, table.getAutoResizeMode());
    }

    private static DefaultTableModel model() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"name", "value"}, 0);
        model.addRow(new Object[]{"a", 1});
        model.addRow(new Object[]{"b", 2});
        return model;
    }
}
