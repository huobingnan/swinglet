package buddha.swingnext.component;

import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 把完整 {@link TableModel} 包装成分页模型，直接交给 JTable 使用。
 *
 * <pre>{@code
 * PagedTableModel paged = new PagedTableModel(sourceModel, 10);
 * JTable table = new JTable(paged);
 * JPagination pagination = SwingNext.pagination(paged).build();
 * }</pre>
 */
public final class PagedTableModel extends AbstractTableModel {

    /**
     * 页码/每页条数/总行数变化监听。
     */
    @FunctionalInterface
    public interface Listener {
        void paginationChanged();
    }

    private final TableModel source;
    private final List<Listener> listeners = new ArrayList<>();
    private final TableModelListener sourceListener = this::sourceChanged;
    private int pageSize;
    private int page = 1;

    public PagedTableModel(TableModel source) {
        this(source, 10);
    }

    public PagedTableModel(TableModel source, int pageSize) {
        this.source = Objects.requireNonNull(source, "source");
        this.pageSize = Math.max(1, pageSize);
        source.addTableModelListener(sourceListener);
    }

    public TableModel getSourceModel() {
        return source;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalRowCount() {
        return source.getRowCount();
    }

    public int getPageCount() {
        return Math.max(1, (getTotalRowCount() + pageSize - 1) / pageSize);
    }

    public void setPage(int page) {
        int next = Math.max(1, Math.min(getPageCount(), page));
        if (next == this.page) {
            return;
        }
        this.page = next;
        fireTableDataChanged();
        notifyListeners();
    }

    public void setPageSize(int pageSize) {
        int next = Math.max(1, pageSize);
        if (next == this.pageSize) {
            return;
        }
        this.pageSize = next;
        this.page = 1;
        fireTableDataChanged();
        notifyListeners();
    }

    /**
     * 当前页第一行对应源模型的行号。
     *
     * @param viewRow 当前页行号
     * @return 源模型行号
     */
    public int getSourceRowIndex(int viewRow) {
        return (page - 1) * pageSize + viewRow;
    }

    public void addListener(Listener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    // ------------------------------------------------------------------
    // TableModel
    // ------------------------------------------------------------------

    @Override
    public int getRowCount() {
        int total = getTotalRowCount();
        if (total <= 0) {
            return 0;
        }
        int offset = (page - 1) * pageSize;
        return Math.max(0, Math.min(pageSize, total - offset));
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
        return source.isCellEditable(getSourceRowIndex(row), column);
    }

    @Override
    public Object getValueAt(int row, int column) {
        return source.getValueAt(getSourceRowIndex(row), column);
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        source.setValueAt(value, getSourceRowIndex(row), column);
    }

    private void sourceChanged(TableModelEvent event) {
        page = Math.max(1, Math.min(getPageCount(), page));
        if (event.getFirstRow() == TableModelEvent.HEADER_ROW) {
            fireTableStructureChanged();
        } else {
            fireTableDataChanged();
        }
        notifyListeners();
    }

    private void notifyListeners() {
        for (Listener listener : new ArrayList<>(listeners)) {
            listener.paginationChanged();
        }
    }
}
