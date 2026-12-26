package buddha.swinglet.builder;

import javax.swing.event.RowSorterEvent;
import javax.swing.event.RowSorterListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 * 把排序器的排序视图包装成 {@link TableModel}。
 *
 * <p>{@link TableRowSorter} 本身不是 {@code TableModel}，但它知道“视图行 → 模型行”
 * 的映射，因此可以用它把排序后的顺序以普通表格模型的形式暴露出来。</p>
 */
final class SortedTableModel extends AbstractTableModel {

    private final TableModel source;
    private final TableRowSorter<TableModel> sorter;

    SortedTableModel(TableModel source, TableRowSorter<TableModel> sorter) {
        this.source = source;
        this.sorter = sorter;
        sorter.addRowSorterListener(new RowSorterListener() {
            @Override
            public void sorterChanged(RowSorterEvent event) {
                if (event.getType() == RowSorterEvent.Type.SORTED
                        || event.getType() == RowSorterEvent.Type.SORT_ORDER_CHANGED) {
                    fireTableDataChanged();
                }
            }
        });
    }

    @Override
    public int getRowCount() {
        return source.getRowCount();
    }

    @Override
    public int getColumnCount() {
        return source.getColumnCount();
    }

    @Override
    public String getColumnName(int column) {
        return source.getColumnName(column);
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return source.getColumnClass(column);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return source.isCellEditable(modelRow(row), column);
    }

    @Override
    public Object getValueAt(int row, int column) {
        return source.getValueAt(modelRow(row), column);
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        source.setValueAt(value, modelRow(row), column);
    }

    private int modelRow(int viewRow) {
        int modelRow = sorter.convertRowIndexToModel(viewRow);
        return modelRow < 0 ? viewRow : modelRow;
    }
}
