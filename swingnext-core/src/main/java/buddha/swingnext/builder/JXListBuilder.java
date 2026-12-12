package buddha.swingnext.builder;

import org.jdesktop.swingx.JXList;

import javax.swing.ListModel;

/**
 * SwingX {@link JXList} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xList(...)} 创建。</p>
 */
public final class JXListBuilder extends ComponentBuilder<JXList, JXListBuilder> {

    private ListModel model;
    private Object[] items;
    private boolean sortable;
    private Boolean autoCreateRowSorter;
    private boolean rollover = true;

    public JXListBuilder() {
    }

    public JXListBuilder(Object[] items) {
        this.items = items;
    }

    public JXListBuilder(ListModel model) {
        this.model = model;
    }

    public JXListBuilder items(Object... items) {
        this.items = items;
        this.model = null;
        return this;
    }

    public JXListBuilder model(ListModel model) {
        this.model = model;
        this.items = null;
        return this;
    }

    public JXListBuilder sortable(boolean sortable) {
        this.sortable = sortable;
        return this;
    }

    public JXListBuilder autoCreateRowSorter(boolean autoCreate) {
        this.autoCreateRowSorter = autoCreate;
        return this;
    }

    public JXListBuilder rollover(boolean enabled) {
        this.rollover = enabled;
        return this;
    }

    @Override
    protected JXList create() {
        if (model != null) {
            return new JXList(model);
        }
        if (items != null) {
            return new JXList(items);
        }
        return new JXList();
    }

    @Override
    protected void apply(JXList list) {
        super.apply(list);
        list.setSortable(sortable);
        if (autoCreateRowSorter != null) {
            list.setAutoCreateRowSorter(autoCreateRowSorter);
        }
        list.setRolloverEnabled(rollover);
    }
}
