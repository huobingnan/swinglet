package buddha.swingnext.builder;

import org.jdesktop.swingx.JXComboBox;

import javax.swing.ComboBoxModel;
import javax.swing.ListCellRenderer;

/**
 * SwingX {@link JXComboBox} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xComboBox(...)} 创建。</p>
 */
public final class JXComboBoxBuilder extends ComponentBuilder<JXComboBox, JXComboBoxBuilder> {

    private ComboBoxModel model;
    private Object[] items;
    private ListCellRenderer renderer;
    private Object selected;

    public JXComboBoxBuilder() {
    }

    public JXComboBoxBuilder(Object[] items) {
        this.items = items;
    }

    public JXComboBoxBuilder(ComboBoxModel model) {
        this.model = model;
    }

    public JXComboBoxBuilder items(Object... items) {
        this.items = items;
        this.model = null;
        return this;
    }

    public JXComboBoxBuilder model(ComboBoxModel model) {
        this.model = model;
        this.items = null;
        return this;
    }

    public JXComboBoxBuilder renderer(ListCellRenderer renderer) {
        this.renderer = renderer;
        return this;
    }

    public JXComboBoxBuilder selected(Object selected) {
        this.selected = selected;
        return this;
    }

    @Override
    protected JXComboBox create() {
        if (model != null) {
            return new JXComboBox(model);
        }
        if (items != null) {
            return new JXComboBox(items);
        }
        return new JXComboBox();
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected void apply(JXComboBox comboBox) {
        super.apply(comboBox);
        if (renderer != null) {
            comboBox.setRenderer(renderer);
        }
        if (selected != null) {
            comboBox.setSelectedItem(selected);
        }
    }
}
