package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.swing.table.DefaultTableModel;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JPaginationTest {

    @Test
    void pageCountAndClamping() {
        JPagination pagination = new JPagination();
        pagination.setTotal(100);
        pagination.setPageSize(10);
        assertEquals(10, pagination.getPageCount());

        pagination.setCurrent(3);
        assertEquals(3, pagination.getCurrent());

        pagination.setCurrent(99);
        assertEquals(10, pagination.getCurrent());

        pagination.setPageSize(20);
        assertEquals(1, pagination.getCurrent());
        assertEquals(5, pagination.getPageCount());
    }

    @Test
    void bindsToPagedTableModelBothWays() {
        DefaultTableModel source = new DefaultTableModel(new Object[]{"name"}, 0);
        for (int i = 0; i < 25; i++) {
            source.addRow(new Object[]{"row" + i});
        }
        PagedTableModel paged = new PagedTableModel(source, 10);
        JPagination pagination = new JPagination();
        pagination.bind(paged);

        assertEquals(25, pagination.getTotal());
        assertEquals(1, pagination.getCurrent());

        paged.setPage(2);
        assertEquals(2, pagination.getCurrent());

        pagination.setCurrent(3);
        assertEquals(3, paged.getPage());

        pagination.setPageSize(20);
        assertEquals(20, paged.getPageSize());
        assertEquals(1, paged.getPage());
        assertEquals(1, pagination.getCurrent());
    }
}
