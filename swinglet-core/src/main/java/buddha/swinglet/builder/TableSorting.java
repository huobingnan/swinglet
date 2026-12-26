package buddha.swinglet.builder;

import buddha.swinglet.component.PagedTableModel;

import javax.swing.JTable;
import javax.swing.event.RowSorterEvent;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 * 分页表格的跨页排序接线。
 *
 * <p>真正的排序发生在<b>源模型</b>的排序器上：分页模型读取的是排序后的视图，因此
 * 第 1 页显示的就是全局排序后的前 N 行，翻页后顺序保持一致。</p>
 *
 * <p>表格挂的是 {@link CrossPageRowSorter}：行映射恒等（不做页内重排），排序动作
 * 转发给源排序器，因此表头点击、排序箭头都保持原生行为。</p>
 */
final class TableSorting {

    private final TableRowSorter<TableModel> sourceSorter;
    private final SortedTableModel sortedModel;

    private TableSorting(TableModel source) {
        this.sourceSorter = new TableRowSorter<>(source);
        this.sourceSorter.setSortsOnUpdates(true);
        this.sortedModel = new SortedTableModel(source, sourceSorter);
    }

    /**
     * 创建排序接线。
     *
     * @param source 源数据模型
     * @return 排序接线
     */
    static TableSorting create(TableModel source) {
        return new TableSorting(source);
    }

    /**
     * 排序后的源视图，作为分页模型的数据来源。
     *
     * @return 排序后的模型
     */
    TableModel sortedModel() {
        return sortedModel;
    }

    /**
     * 把表格的表头排序动作转发给源排序器。
     *
     * @param table 表格
     * @param paged 分页模型
     */
    void attach(JTable table, PagedTableModel paged) {
        CrossPageRowSorter sorter = new CrossPageRowSorter(paged, sourceSorter);
        table.setRowSorter(sorter);

        sourceSorter.addRowSorterListener(event -> {
            if (event.getType() == RowSorterEvent.Type.SORTED) {
                // 排序后回到第一页，避免停留在越界页码
                paged.setPage(1);
            }
        });
    }
}
