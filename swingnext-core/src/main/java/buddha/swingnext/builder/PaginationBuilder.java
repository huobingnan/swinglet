package buddha.swingnext.builder;

import buddha.swingnext.component.JPagination;
import buddha.swingnext.component.PagedTableModel;
import buddha.swingnext.component.PaginationChangeListener;

import java.util.Objects;
import java.util.function.IntFunction;

/**
 * {@link JPagination} 的链式 Builder。
 */
public final class PaginationBuilder {

    private int total;
    private int current = 1;
    private int pageSize = 10;
    private int[] pageSizeOptions;
    private boolean showSizeChanger;
    private boolean showQuickJumper;
    private IntFunction<String> totalFormatter;
    private PaginationChangeListener onChange;
    private PagedTableModel model;

    /**
     * 通常通过 {@code SwingNext.pagination(...)} 创建。
     */
    public PaginationBuilder() {
    }

    public PaginationBuilder total(int total) {
        this.total = Math.max(0, total);
        return this;
    }

    public PaginationBuilder current(int current) {
        this.current = Math.max(1, current);
        return this;
    }

    public PaginationBuilder pageSize(int pageSize) {
        if (pageSize < 1) {
            throw new IllegalArgumentException("pageSize must be at least 1");
        }
        this.pageSize = pageSize;
        return this;
    }

    public PaginationBuilder pageSizeOptions(int... options) {
        this.pageSizeOptions = options;
        return this;
    }

    public PaginationBuilder showSizeChanger(boolean showSizeChanger) {
        this.showSizeChanger = showSizeChanger;
        return this;
    }

    public PaginationBuilder showQuickJumper(boolean showQuickJumper) {
        this.showQuickJumper = showQuickJumper;
        return this;
    }

    public PaginationBuilder showTotal(IntFunction<String> formatter) {
        this.totalFormatter = formatter;
        return this;
    }

    public PaginationBuilder onChange(PaginationChangeListener onChange) {
        this.onChange = onChange;
        return this;
    }

    /**
     * 绑定分页表格模型。
     *
     * @param model 分页表格模型
     * @return {@code this}
     */
    public PaginationBuilder model(PagedTableModel model) {
        this.model = Objects.requireNonNull(model, "model");
        return this;
    }

    public JPagination build() {
        JPagination pagination = new JPagination();
        pagination.setPageSize(pageSize);
        if (pageSizeOptions != null) {
            pagination.setPageSizeOptions(pageSizeOptions);
        }
        pagination.setTotal(total);
        pagination.setCurrent(current);
        pagination.setShowSizeChanger(showSizeChanger);
        pagination.setShowQuickJumper(showQuickJumper);
        pagination.setShowTotal(totalFormatter);
        pagination.setOnChange(onChange);
        if (model != null) {
            pagination.bind(model);
        }
        return pagination;
    }
}
