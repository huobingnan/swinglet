package buddha.swinglet.builder;

import javax.swing.RowSorter;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.util.List;

/**
 * 把表格的表头排序动作转发给“源排序器”的行排序器。
 *
 * <p>行映射保持恒等（不做页内重排），排序键完全委托给源排序器：表头点击 →
 * {@code toggleSortOrder} → 源排序器对全部数据排序 → 当前页的内容随之更新。
 * FlatLaf 也能照常从 {@code getSortKeys()} 读到排序状态并绘制原生排序箭头。</p>
 */
final class CrossPageRowSorter extends RowSorter<TableModel> {

    private final TableModel model;
    private final TableRowSorter<TableModel> sourceSorter;

    CrossPageRowSorter(TableModel model, TableRowSorter<TableModel> sourceSorter) {
        this.model = model;
        this.sourceSorter = sourceSorter;
    }

    @Override
    public TableModel getModel() {
        return model;
    }

    @Override
    public void toggleSortOrder(int column) {
        sourceSorter.toggleSortOrder(column);
    }

    @Override
    public int convertRowIndexToModel(int index) {
        return index;
    }

    @Override
    public int convertRowIndexToView(int index) {
        return index;
    }

    @Override
    public void setSortKeys(List<? extends SortKey> keys) {
        sourceSorter.setSortKeys(keys);
    }

    @Override
    public List<? extends SortKey> getSortKeys() {
        return sourceSorter.getSortKeys();
    }

    @Override
    public int getViewRowCount() {
        return model.getRowCount();
    }

    @Override
    public int getModelRowCount() {
        return model.getRowCount();
    }

    @Override
    public void modelStructureChanged() {
        // 真实变更由源排序器负责
    }

    @Override
    public void allRowsChanged() {
        // 真实变更由源排序器负责
    }

    @Override
    public void rowsInserted(int firstRow, int endRow) {
        // 真实变更由源排序器负责
    }

    @Override
    public void rowsDeleted(int firstRow, int endRow) {
        // 真实变更由源排序器负责
    }

    @Override
    public void rowsUpdated(int firstRow, int endRow) {
        // 真实变更由源排序器负责
    }

    @Override
    public void rowsUpdated(int firstRow, int endRow, int column) {
        // 真实变更由源排序器负责
    }

}
