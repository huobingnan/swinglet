package buddha.swinglet.component;

import javax.swing.Icon;
import java.util.Objects;

/**
 * 面包屑的分隔符。
 *
 * <p>分隔符可以是文本（默认 {@code "/"}）或图标。两者互斥：设置了图标时文本被忽略。</p>
 *
 * <pre>{@code
 * JBreadcrumb breadcrumb = Swinglet.breadcrumb()
 *         .separator(BreadcrumbSeparator.icon(rightIcon))
 *         .item("首页")
 *         .item("商品列表")
 *         .build();
 * }</pre>
 */
public final class BreadcrumbSeparator {

    private final String text;
    private final Icon icon;

    private BreadcrumbSeparator(String text, Icon icon) {
        this.text = text;
        this.icon = icon;
    }

    /**
     * 创建文本分隔符。
     *
     * @param text 分隔文本
     * @return 分隔符
     */
    public static BreadcrumbSeparator text(String text) {
        return new BreadcrumbSeparator(Objects.requireNonNull(text, "text"), null);
    }

    /**
     * 创建图标分隔符。
     *
     * @param icon 分隔图标
     * @return 分隔符
     */
    public static BreadcrumbSeparator icon(Icon icon) {
        return new BreadcrumbSeparator(null, Objects.requireNonNull(icon, "icon"));
    }

    /**
     * 创建默认的斜杠分隔符。
     *
     * @return 分隔符
     */
    public static BreadcrumbSeparator slash() {
        return text("/");
    }

    /**
     * 分隔文本；使用图标分隔符时为 null。
     *
     * @return 分隔文本
     */
    public String getText() {
        return text;
    }

    /**
     * 分隔图标；使用文本分隔符时为 null。
     *
     * @return 分隔图标
     */
    public Icon getIcon() {
        return icon;
    }
}
