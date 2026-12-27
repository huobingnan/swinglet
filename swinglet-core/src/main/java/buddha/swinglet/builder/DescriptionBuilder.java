package buddha.swinglet.builder;

import buddha.swinglet.component.DescriptionLayout;
import buddha.swinglet.component.JDescription;
import buddha.swinglet.component.JDescriptionItem;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * {@link JDescription} 的链式 Builder。
 *
 * <pre>{@code
 * JDescription description = Swinglet.description()
 *         .title("订单详情")
 *         .columns(3)
 *         .item("Product", "Cloud Database")
 *         .item("Billing Mode", "Prepaid")
 *         .item("Automatic Renewal", "YES")
 *         .item("Status", statusLabel, 3)
 *         .section("Config Info")
 *         .item("Region", "cn-hangzhou")
 *         .build();
 * }</pre>
 */
public final class DescriptionBuilder extends ComponentBuilder<JDescription, DescriptionBuilder> {

    private String title;
    private Component extra;
    private int columns = 3;
    private boolean bordered = true;
    private boolean selectable = true;
    private DescriptionLayout layout = DescriptionLayout.VERTICAL;
    private final List<JDescriptionItem> items = new ArrayList<>();

    /**
     * 通常通过 {@code Swinglet.description()} 创建。
     */
    public DescriptionBuilder() {
    }

    public DescriptionBuilder title(String title) {
        this.title = title;
        return this;
    }

    public DescriptionBuilder extra(Component extra) {
        this.extra = extra;
        return this;
    }

    /**
     * 设置描述列表的值是否可选中复制。
     *
     * <p>默认开启：订单号、金额这类值经常需要复制。开启后值会进入 Tab 焦点顺序，需要保持
     * 原焦点顺序时调用 {@code .selectable(false)}。</p>
     *
     * @param selectable 是否可选中复制
     * @return {@code this}
     */
    public DescriptionBuilder selectable(boolean selectable) {
        this.selectable = selectable;
        return this;
    }

    public DescriptionBuilder columns(int columns) {
        if (columns < 1 || columns > 12) {
            throw new IllegalArgumentException("columns must be between 1 and 12");
        }
        this.columns = columns;
        return this;
    }

    public DescriptionBuilder bordered(boolean bordered) {
        this.bordered = bordered;
        return this;
    }

    public DescriptionBuilder layout(DescriptionLayout layout) {
        this.layout = layout != null ? layout : DescriptionLayout.VERTICAL;
        return this;
    }

    public DescriptionBuilder item(String label, Object value) {
        items.add(JDescriptionItem.of(label, value));
        return this;
    }

    public DescriptionBuilder item(String label, Object value, int span) {
        items.add(JDescriptionItem.of(label, value, span));
        return this;
    }

    public DescriptionBuilder item(JDescriptionItem item) {
        items.add(item);
        return this;
    }

    public DescriptionBuilder section(String label) {
        items.add(JDescriptionItem.section(label));
        return this;
    }

    public DescriptionBuilder items(Collection<JDescriptionItem> items) {
        if (items != null) {
            this.items.addAll(items);
        }
        return this;
    }

    @Override
    protected JDescription create() {
        return new JDescription();
    }

    @Override
    protected void apply(JDescription description) {
        if (title != null) {
            description.setTitle(title);
        }
        if (extra != null) {
            description.setExtra(extra);
        }
        description.setColumns(columns);
        description.setBordered(bordered);
        description.setSelectable(selectable);
        description.setDescriptionLayout(layout);
        description.setItems(items);
        super.apply(description);
    }
}
