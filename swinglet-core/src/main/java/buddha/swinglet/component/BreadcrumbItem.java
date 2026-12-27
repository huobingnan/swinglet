package buddha.swinglet.component;

import javax.swing.Icon;
import java.util.Objects;

/**
 * 面包屑中的一项。
 *
 * <p>一项由文本组成，可以额外携带图标、业务身份值（用于路由跳转）、悬浮提示
 * 和禁用标记。</p>
 *
 * <pre>{@code
 * BreadcrumbItem item = BreadcrumbItem.of("商品详情", "/orders/1001")
 *         .icon(homeIcon)
 *         .tooltip("查看订单详情");
 * }</pre>
 */
public final class BreadcrumbItem {

    private final String text;
    private Icon icon;
    private Object value;
    private String tooltip;
    private boolean disabled;

    private BreadcrumbItem(String text) {
        this.text = Objects.requireNonNull(text, "text");
    }

    /**
     * 创建一项。
     *
     * @param text 文本
     * @return 面包屑项
     */
    public static BreadcrumbItem of(String text) {
        return new BreadcrumbItem(text);
    }

    /**
     * 创建带业务身份值的一项。
     *
     * @param text  文本
     * @param value 业务身份值，允许为 null
     * @return 面包屑项
     */
    public static BreadcrumbItem of(String text, Object value) {
        return new BreadcrumbItem(text).value(value);
    }

    /**
     * 设置图标，显示在文本左侧。
     *
     * @param icon 图标，允许为 null
     * @return {@code this}
     */
    public BreadcrumbItem icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    /**
     * 设置业务身份值，点击该项时通过导航回调回传。
     *
     * @param value 业务身份值，允许为 null
     * @return {@code this}
     */
    public BreadcrumbItem value(Object value) {
        this.value = value;
        return this;
    }

    /**
     * 设置悬浮提示。
     *
     * @param tooltip 悬浮提示，允许为 null
     * @return {@code this}
     */
    public BreadcrumbItem tooltip(String tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    /**
     * 设置是否禁用。禁用的项不可点击，也不参与导航回调。
     *
     * @param disabled 是否禁用
     * @return {@code this}
     */
    public BreadcrumbItem disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    public String getText() {
        return text;
    }

    public Icon getIcon() {
        return icon;
    }

    public Object getValue() {
        return value;
    }

    public String getTooltip() {
        return tooltip;
    }

    public boolean isDisabled() {
        return disabled;
    }
}
