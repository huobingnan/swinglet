package buddha.swinglet.builder;

import buddha.swinglet.component.BreadcrumbItem;
import buddha.swinglet.component.BreadcrumbSeparator;
import buddha.swinglet.component.JBreadcrumb;

import javax.swing.Icon;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JBreadcrumb} 的链式 Builder。
 *
 * <pre>{@code
 * JBreadcrumb breadcrumb = Swinglet.breadcrumb()
 *         .item("首页", "/")
 *         .item("商品列表", "/products")
 *         .item("商品详情", "/products/1001")
 *         .onNavigate(item -> router.push(item.getValue()))
 *         .build();
 * }</pre>
 */
public final class BreadcrumbBuilder extends ComponentBuilder<JBreadcrumb, BreadcrumbBuilder> {

    private final java.util.List<BreadcrumbItem> items = new java.util.ArrayList<>();
    private BreadcrumbSeparator separator = BreadcrumbSeparator.slash();
    private int current = -1;
    private boolean clickable = true;
    private boolean collapsible = true;
    private int spacing = 8;
    private Consumer<BreadcrumbItem> onNavigate;

    /**
     * 通常通过 {@code Swinglet.breadcrumb()} 创建。
     */
    public BreadcrumbBuilder() {
    }

    /**
     * 添加一级层级。
     *
     * @param text 层级文本
     * @return {@code this}
     */
    public BreadcrumbBuilder item(String text) {
        items.add(BreadcrumbItem.of(text));
        return this;
    }

    /**
     * 添加带业务身份值的一级层级。
     *
     * @param text  层级文本
     * @param value 业务身份值，允许为 null
     * @return {@code this}
     */
    public BreadcrumbBuilder item(String text, Object value) {
        items.add(BreadcrumbItem.of(text, value));
        return this;
    }

    /**
     * 添加一级层级。
     *
     * @param item 层级
     * @return {@code this}
     */
    public BreadcrumbBuilder item(BreadcrumbItem item) {
        items.add(Objects.requireNonNull(item, "item"));
        return this;
    }

    /**
     * 批量添加层级。
     *
     * @param items 层级集合，允许为 null
     * @return {@code this}
     */
    public BreadcrumbBuilder items(Collection<BreadcrumbItem> items) {
        if (items != null) {
            this.items.addAll(items);
        }
        return this;
    }

    /**
     * 设置文本分隔符。
     *
     * @param text 分隔文本
     * @return {@code this}
     */
    public BreadcrumbBuilder separator(String text) {
        this.separator = BreadcrumbSeparator.text(text);
        return this;
    }

    /**
     * 设置图标分隔符。
     *
     * @param icon 分隔图标
     * @return {@code this}
     */
    public BreadcrumbBuilder separator(Icon icon) {
        this.separator = BreadcrumbSeparator.icon(icon);
        return this;
    }

    /**
     * 设置分隔符。
     *
     * @param separator 分隔符，允许为 null（视为默认斜杠）
     * @return {@code this}
     */
    public BreadcrumbBuilder separator(BreadcrumbSeparator separator) {
        this.separator = separator != null ? separator : BreadcrumbSeparator.slash();
        return this;
    }

    /**
     * 设置当前项。
     *
     * @param current 索引，-1 表示末项
     * @return {@code this}
     */
    public BreadcrumbBuilder current(int current) {
        this.current = current;
        return this;
    }

    /**
     * 设置是否允许点击导航。
     *
     * @param clickable 是否允许
     * @return {@code this}
     */
    public BreadcrumbBuilder clickable(boolean clickable) {
        this.clickable = clickable;
        return this;
    }

    /**
     * 设置宽度不足时是否折叠中间层级。
     *
     * @param collapsible 是否折叠
     * @return {@code this}
     */
    public BreadcrumbBuilder collapsible(boolean collapsible) {
        this.collapsible = collapsible;
        return this;
    }

    /**
     * 设置层级与分隔符之间的间距。
     *
     * @param spacing 间距，不能为负数
     * @return {@code this}
     */
    public BreadcrumbBuilder spacing(int spacing) {
        if (spacing < 0) {
            throw new IllegalArgumentException("spacing must not be negative");
        }
        this.spacing = spacing;
        return this;
    }

    /**
     * 注册导航回调。
     *
     * @param onNavigate 回调，允许为 null
     * @return {@code this}
     */
    public BreadcrumbBuilder onNavigate(Consumer<BreadcrumbItem> onNavigate) {
        this.onNavigate = onNavigate;
        return this;
    }

    @Override
    protected JBreadcrumb create() {
        return new JBreadcrumb();
    }

    @Override
    protected void apply(JBreadcrumb breadcrumb) {
        breadcrumb.setItems(items);
        breadcrumb.setSeparator(separator);
        breadcrumb.setCurrentIndex(current);
        breadcrumb.setClickable(clickable);
        breadcrumb.setCollapsible(collapsible);
        breadcrumb.setSpacing(spacing);
        breadcrumb.setOnNavigate(onNavigate);
        super.apply(breadcrumb);
    }
}
