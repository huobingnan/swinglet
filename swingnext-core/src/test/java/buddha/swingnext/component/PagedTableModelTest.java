package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.swing.table.DefaultTableModel;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PagedTableModelTest {

    private DefaultTableModel source(int rows) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"name"}, 0);
        for (int i = 0; i < rows; i++) {
            model.addRow(new Object[]{"row" + i});
        }
        return model;
    }

    @Test
    void exposesCurrentPageRows() {
        DefaultTableModel source = source(25);
        PagedTableModel paged = new PagedTableModel(source, 10);

        assertEquals(25, paged.getTotalRowCount());
        assertEquals(3, paged.getPageCount());
        assertEquals(10, paged.getRowCount());
        assertEquals("row0", paged.getValueAt(0, 0));

        paged.setPage(2);
        assertEquals("row10", paged.getValueAt(0, 0));

        paged.setPage(3);
        assertEquals(5, paged.getRowCount());
        assertEquals("row20", paged.getValueAt(0, 0));
    }

    @Test
    void pageSizeResetsToFirstPage() {
        PagedTableModel paged = new PagedTableModel(source(25), 10);
        paged.setPage(3);
        paged.setPageSize(20);

        assertEquals(1, paged.getPage());
        assertEquals(20, paged.getRowCount());
        assertEquals(2, paged.getPageCount());
    }

    @Test
    void editsMapToSourceRow() {
        DefaultTableModel source = source(25);
        PagedTableModel paged = new PagedTableModel(source, 10);
        paged.setPage(2);
        paged.setValueAt("changed", 0, 0);

        assertEquals("changed", source.getValueAt(10, 0));
    }

    @Test
    void sourceChangesUpdateTotalAndClampPage() {
        DefaultTableModel source = source(25);
        PagedTableModel paged = new PagedTableModel(source, 10);
        paged.setPage(3);

        source.addRow(new Object[]{"row25"});
        assertEquals(26, paged.getTotalRowCount());

        source.setRowCount(5);
        assertEquals(5, paged.getTotalRowCount());
        assertEquals(1, paged.getPage());
    }
}
