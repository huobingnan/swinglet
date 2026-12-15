package buddha.swinglet.builder;

import buddha.swinglet.component.JPagination;
import buddha.swinglet.component.PagedTableModel;
import org.junit.jupiter.api.Test;

import javax.swing.table.DefaultTableModel;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginationBuilderTest {

    @Test
    void buildsStandalonePagination() {
        JPagination pagination = new PaginationBuilder()
                .total(95)
                .current(4)
                .pageSize(10)
                .showSizeChanger(true)
                .showQuickJumper(true)
                .showTotal(total -> "共 " + total + " 条")
                .onChange((page, size) -> {
                })
                .build();

        assertEquals(95, pagination.getTotal());
        assertEquals(4, pagination.getCurrent());
        assertEquals(10, pagination.getPageSize());
        assertEquals(10, pagination.getPageCount());
        assertTrue(pagination.isShowSizeChanger());
        assertTrue(pagination.isShowQuickJumper());
    }

    @Test
    void buildsBoundPagination() {
        DefaultTableModel source = new DefaultTableModel(new Object[]{"name"}, 0);
        for (int i = 0; i < 23; i++) {
            source.addRow(new Object[]{"row" + i});
        }
        PagedTableModel paged = new PagedTableModel(source, 5);
        AtomicInteger calls = new AtomicInteger();
        JPagination pagination = new PaginationBuilder()
                .model(paged)
                .showSizeChanger(true)
                .onChange((page, size) -> calls.incrementAndGet())
                .build();

        assertEquals(23, pagination.getTotal());
        assertEquals(5, pagination.getPageSize());
        assertEquals(5, pagination.getPageCount());
        assertEquals(0, calls.get());
    }
}
