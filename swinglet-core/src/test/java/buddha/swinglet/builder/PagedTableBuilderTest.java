package buddha.swinglet.builder;

import buddha.swinglet.component.JPagedTable;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PagedTableBuilderTest {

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
    void buildsCompositeWithPagination() {
        JPagedTable table = new PagedTableBuilder(source(25)).pageSize(10).build();

        assertEquals(25, table.getPagedModel().getTotalRowCount());
        assertEquals(25, table.getPagination().getTotal());
        assertEquals(10, table.getTable().getRowCount());
        assertEquals(10, table.getPagination().getPageSize());
    }

    @Test
    void paginationAndModelStayInSync() {
        JPagedTable table = new PagedTableBuilder(source(25)).pageSize(10).build();

        table.getPagination().setCurrent(3);
        assertEquals(3, table.getPagedModel().getPage());

        table.getPagedModel().setPage(2);
        assertEquals(2, table.getPagination().getCurrent());
    }

    @Test
    void sortsAcrossPagesInsteadOfWithinPage() {
        JPagedTable table = new PagedTableBuilder(source(25)).pageSize(10).build();
        JTable jTable = table.getTable();

        jTable.getRowSorter().setSortKeys(
                List.of(new RowSorter.SortKey(0, SortOrder.DESCENDING)));

        assertEquals("user 25", jTable.getValueAt(0, 0),
                "排序应作用于全部数据，而不是当前页");
        assertEquals("user 16", jTable.getValueAt(9, 0));

        table.getPagination().setCurrent(3);
        assertEquals("user 05", jTable.getValueAt(0, 0),
                "翻页后应保持同一排序顺序");
        // 第 3 页只剩 5 行
        assertEquals(5, jTable.getRowCount());
        assertEquals("user 01", jTable.getValueAt(4, 0));
    }

    @Test
    void headerClickSortsAcrossPages() throws Exception {
        JPagedTable table = new PagedTableBuilder(source(25)).pageSize(10).build();
        JTable jTable = table.getTable();
        jTable.setSize(600, 200);
        jTable.doLayout();

        clickHeader(jTable, 0);

        assertEquals("user 01", jTable.getValueAt(0, 0), "表头点击应触发升序排序");
        table.getPagination().setCurrent(3);
        assertEquals("user 21", jTable.getValueAt(0, 0));
    }

    @Test
    void sortingCanBeDisabled() {
        JPagedTable table = new PagedTableBuilder(source(25))
                .pageSize(10)
                .sortable(false)
                .build();

        assertNull(table.getTable().getRowSorter());
        assertEquals("user 01", table.getTable().getValueAt(0, 0));
    }

    @Test
    void keepsTableStylingOptions() {
        JPagedTable table = new PagedTableBuilder(source(25))
                .table(t -> t.rowHeight(48))
                .build();

        assertEquals(48, table.getTable().getRowHeight());
    }

    private static void clickHeader(JTable table, int column) {
        JTableHeader header = table.getTableHeader();
        Rectangle rect = header.getHeaderRect(column);
        long now = System.currentTimeMillis();
        header.dispatchEvent(new MouseEvent(header, MouseEvent.MOUSE_PRESSED, now, 0,
                rect.x + 2, rect.y + 2, 1, false, MouseEvent.BUTTON1));
        header.dispatchEvent(new MouseEvent(header, MouseEvent.MOUSE_RELEASED, now + 20, 0,
                rect.x + 2, rect.y + 2, 1, false, MouseEvent.BUTTON1));
    }

    private static DefaultTableModel source(int rows) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"name", "value"}, 0);
        for (int i = 1; i <= rows; i++) {
            model.addRow(new Object[]{String.format("user %02d", i), i});
        }
        return model;
    }
}
