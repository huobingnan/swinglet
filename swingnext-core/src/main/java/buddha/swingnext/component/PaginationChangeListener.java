package buddha.swingnext.component;

/**
 * 分页变化回调。
 */
@FunctionalInterface
public interface PaginationChangeListener {

    /**
     * @param page     当前页，从 1 开始
     * @param pageSize 每页条数
     */
    void onChange(int page, int pageSize);
}
