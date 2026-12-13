package buddha.swingnext.builder;

import buddha.swingnext.component.DescriptionLayout;
import buddha.swingnext.component.JDescription;
import buddha.swingnext.component.JDescriptionItem;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * {@link JDescription} 的链式 Builder。
 *
 * <pre>{@code
 * JDescription description = SwingNext.description()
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
    private DescriptionLayout layout = DescriptionLayout.VERTICAL;
    private final List<JDescriptionItem> items = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.description()} 创建。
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
        description.setDescriptionLayout(layout);
        description.setItems(items);
        super.apply(description);
    }
}
