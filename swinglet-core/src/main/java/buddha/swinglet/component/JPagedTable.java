package buddha.swinglet.component;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.util.Objects;

/**
 * 分页表格：表格 + 滚动区 + 分页条三件套。
 *
 * <p>表格的数据模型是 {@link PagedTableModel}，分页条绑定同一个模型，页码、
 * 每页条数与总行数天然同步。</p>
 *
 * <p>通常通过 {@code Swinglet.pagedTable(...)} 创建。</p>
 */
public final class JPagedTable extends JPanel {

    private final JTable table;
    private final JPagination pagination;
    private final PagedTableModel pagedModel;

    /**
     * 创建分页表格。
     *
     * @param table      表格（数据模型应为 {@code pagedModel}）
     * @param pagination 分页条
     * @param pagedModel 分页数据模型
     */
    public JPagedTable(JTable table, JPagination pagination, PagedTableModel pagedModel) {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        this.table = Objects.requireNonNull(table, "table");
        this.pagination = Objects.requireNonNull(pagination, "pagination");
        this.pagedModel = Objects.requireNonNull(pagedModel, "pagedModel");

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(pagination, BorderLayout.SOUTH);
        pagination.bind(pagedModel);
    }

    /**
     * 表格组件。
     *
     * @return 表格
     */
    public JTable getTable() {
        return table;
    }

    /**
     * 分页条。
     *
     * @return 分页条
     */
    public JPagination getPagination() {
        return pagination;
    }

    /**
     * 分页数据模型。
     *
     * @return 分页模型
     */
    public PagedTableModel getPagedModel() {
        return pagedModel;
    }
}
