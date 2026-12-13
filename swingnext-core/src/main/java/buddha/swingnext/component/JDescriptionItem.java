package buddha.swingnext.component;

import java.util.Objects;

/**
 * 描述列表中的一项。
 *
 * <p>普通项由标签和值组成；值可以是字符串、{@link javax.swing.Icon} 或任意
 * {@link java.awt.Component}。{@link #section(String)} 生成占满整行的分组标题。</p>
 */
public final class JDescriptionItem {

    private final String label;
    private final Object value;
    private final int span;
    private final boolean section;

    private JDescriptionItem(String label, Object value, int span, boolean section) {
        this.label = label == null ? "" : label;
        this.value = value;
        this.span = Math.max(1, span);
        this.section = section;
    }

    public static JDescriptionItem of(String label, Object value) {
        return new JDescriptionItem(label, value, 1, false);
    }

    public static JDescriptionItem of(String label, Object value, int span) {
        return new JDescriptionItem(label, value, span, false);
    }

    /**
     * 创建占满整行的分组标题。
     *
     * @param label 标题
     * @return 分组项
     */
    public static JDescriptionItem section(String label) {
        return new JDescriptionItem(Objects.requireNonNull(label, "label"), null, 1, true);
    }

    public String getLabel() {
        return label;
    }

    public Object getValue() {
        return value;
    }

    public int getSpan() {
        return span;
    }

    public boolean isSection() {
        return section;
    }
}
