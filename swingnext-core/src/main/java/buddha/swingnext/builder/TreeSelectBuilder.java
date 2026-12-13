package buddha.swingnext.builder;

import buddha.swingnext.component.JTreeSelect;
import buddha.swingnext.component.TreeSelectNode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * {@link JTreeSelect} 的链式 Builder。
 *
 * @param <T> 值类型
 */
public final class TreeSelectBuilder<T> {

    private final List<TreeSelectNode<T>> items = new ArrayList<>();
    private Collection<T> values = List.of();
    private boolean multiple;
    private boolean checkable;
    private boolean showSearch = true;
    private boolean allowClear = true;
    private boolean expandAll = true;
    private String placeholder = "请选择";
    private boolean disabled;
    private BiConsumer<List<T>, List<String>> onChange;

    public TreeSelectBuilder() {
    }

    public TreeSelectBuilder(Collection<TreeSelectNode<T>> items) {
        if (items != null) {
            this.items.addAll(items);
        }
    }

    public TreeSelectBuilder<T> item(TreeSelectNode<T> item) {
        items.add(Objects.requireNonNull(item, "item"));
        return this;
    }

    public TreeSelectBuilder<T> items(Collection<TreeSelectNode<T>> items) {
        if (items != null) {
            this.items.addAll(items);
        }
        return this;
    }

    public TreeSelectBuilder<T> values(Collection<T> values) {
        this.values = values == null ? List.of() : values;
        return this;
    }

    public TreeSelectBuilder<T> multiple(boolean multiple) {
        this.multiple = multiple;
        return this;
    }

    public TreeSelectBuilder<T> checkable(boolean checkable) {
        this.checkable = checkable;
        return this;
    }

    public TreeSelectBuilder<T> showSearch(boolean showSearch) {
        this.showSearch = showSearch;
        return this;
    }

    public TreeSelectBuilder<T> allowClear(boolean allowClear) {
        this.allowClear = allowClear;
        return this;
    }

    public TreeSelectBuilder<T> expandAll(boolean expandAll) {
        this.expandAll = expandAll;
        return this;
    }

    public TreeSelectBuilder<T> placeholder(String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    public TreeSelectBuilder<T> disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    public TreeSelectBuilder<T> onChange(BiConsumer<List<T>, List<String>> onChange) {
        this.onChange = onChange;
        return this;
    }

    public JTreeSelect<T> build() {
        JTreeSelect<T> treeSelect = new JTreeSelect<>();
        treeSelect.setItems(items);
        treeSelect.setMultiple(multiple);
        treeSelect.setCheckable(checkable);
        treeSelect.setSelectedValues(values);
        treeSelect.setShowSearch(showSearch);
        treeSelect.setAllowClear(allowClear);
        treeSelect.setExpandAll(expandAll);
        treeSelect.setPlaceholder(placeholder);
        treeSelect.setEnabled(!disabled);
        treeSelect.setOnChange(onChange);
        return treeSelect;
    }
}
