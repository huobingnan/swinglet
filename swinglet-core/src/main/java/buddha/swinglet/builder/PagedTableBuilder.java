package buddha.swinglet.builder;

import buddha.swinglet.component.JPagedTable;
import buddha.swinglet.component.JPagination;
import buddha.swinglet.component.PagedTableModel;
import buddha.swinglet.component.PaginationChangeListener;

import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntFunction;

/**
 * 分页表格（表格 + 分页条）的链式 Builder。
 *
 * <p>表格样式通过 {@link #table(Consumer)} 复用 {@link TableBuilder}，不重复维护一份
 * 选项；排序默认开启，并且是<b>跨页排序</b>：排序器装在源模型上，翻页后顺序保持一致。</p>
 *
 * <pre>{@code
 * JPagedTable table = Swinglet.pagedTable(source)
 *         .pageSize(8)
 *         .showSizeChanger(true)
 *         .showTotal(total -> "共 " + total + " 条")
 *         .table(t -> t.rowHeight(40))
 *         .build();
 * }</pre>
 */
public final class PagedTableBuilder {

    private TableModel model;
    private int pageSize = 10;
    private int[] pageSizeOptions;
    private boolean showSizeChanger;
    private boolean showQuickJumper;
    private IntFunction<String> totalFormatter;
    private PaginationChangeListener onChange;
    private boolean sortable = true;
    private Consumer<TableBuilder> tableCustomizer;

    /**
     * 通常通过 {@code Swinglet.pagedTable(...)} 创建。
     */
    public PagedTableBuilder() {
    }

    /**
     * 通常通过 {@code Swinglet.pagedTable(...)} 创建。
     *
     * @param model 源数据模型
     */
    public PagedTableBuilder(TableModel model) {
        this.model = model;
    }

    /**
     * 设置源数据模型。
     *
     * @param model 源数据模型
     * @return {@code this}
     */
    public PagedTableBuilder model(TableModel model) {
        this.model = Objects.requireNonNull(model, "model");
        return this;
    }

    /**
     * 每页条数。默认 10。
     *
     * @param pageSize 每页条数
     * @return {@code this}
     */
    public PagedTableBuilder pageSize(int pageSize) {
        if (pageSize < 1) {
            throw new IllegalArgumentException("pageSize must be at least 1");
        }
        this.pageSize = pageSize;
        return this;
    }

    /**
     * 每页条数选项。
     *
     * @param options 可选值
     * @return {@code this}
     */
    public PagedTableBuilder pageSizeOptions(int... options) {
        this.pageSizeOptions = options;
        return this;
    }

    /**
     * 是否显示每页条数选择器。
     *
     * @param show 是否显示
     * @return {@code this}
     */
    public PagedTableBuilder showSizeChanger(boolean show) {
        this.showSizeChanger = show;
        return this;
    }

    /**
     * 是否显示快速跳页输入框。
     *
     * @param show 是否显示
     * @return {@code this}
     */
    public PagedTableBuilder showQuickJumper(boolean show) {
        this.showQuickJumper = show;
        return this;
    }

    /**
     * 总数文案。
     *
     * @param formatter 文案格式化
     * @return {@code this}
     */
    public PagedTableBuilder showTotal(IntFunction<String> formatter) {
        this.totalFormatter = formatter;
        return this;
    }

    /**
     * 页码/每页条数变化回调。
     *
     * @param onChange 回调
     * @return {@code this}
     */
    public PagedTableBuilder onChange(PaginationChangeListener onChange) {
        this.onChange = onChange;
        return this;
    }

    /**
     * 是否开启跨页排序。默认开启。
     *
     * <p>排序器装在源模型上，因此排序作用于全部数据，翻页后顺序保持一致。</p>
     *
     * @param sortable 是否开启
     * @return {@code this}
     */
    public PagedTableBuilder sortable(boolean sortable) {
        this.sortable = sortable;
        return this;
    }

    /**
     * 配置表格本身（行高、网格线、选中样式等）。
     *
     * @param customizer 表格配置
     * @return {@code this}
     */
    public PagedTableBuilder table(Consumer<TableBuilder> customizer) {
        this.tableCustomizer = Objects.requireNonNull(customizer, "customizer");
        return this;
    }

    /**
     * 构建分页表格。
     *
     * @return 分页表格
     */
    public JPagedTable build() {
        Objects.requireNonNull(model, "model");

        TableSorting sorting = sortable ? TableSorting.create(model) : null;
        TableModel effective = sorting != null ? sorting.sortedModel() : model;
        PagedTableModel paged = new PagedTableModel(effective, pageSize);

        TableBuilder tableBuilder = new TableBuilder().model(paged);
        if (tableCustomizer != null) {
            tableCustomizer.accept(tableBuilder);
        }
        JTable table = tableBuilder.build();
        // 分页表格不使用页内排序器：排序统一由源排序器负责（sortable=false 时完全不排序）
        table.setAutoCreateRowSorter(false);
        if (sorting != null) {
            sorting.attach(table, paged);
        }

        JPagination pagination = new JPagination();
        pagination.setShowSizeChanger(showSizeChanger);
        pagination.setShowQuickJumper(showQuickJumper);
        pagination.setShowTotal(totalFormatter);
        pagination.setOnChange(onChange);
        if (pageSizeOptions != null) {
            pagination.setPageSizeOptions(pageSizeOptions);
        }

        return new JPagedTable(table, pagination, paged);
    }
}
