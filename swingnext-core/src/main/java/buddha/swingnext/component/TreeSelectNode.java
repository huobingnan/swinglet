package buddha.swingnext.component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * TreeSelect 的树节点。
 *
 * @param <T> 值类型
 */
public final class TreeSelectNode<T> {

    private final T value;
    private final String title;
    private final List<TreeSelectNode<T>> children = new ArrayList<>();
    private boolean disabled;
    private boolean selectable = true;

    private TreeSelectNode(T value, String title) {
        this.value = Objects.requireNonNull(value, "value");
        this.title = title == null ? String.valueOf(value) : title;
    }

    public static <T> TreeSelectNode<T> of(T value) {
        return new TreeSelectNode<>(value, String.valueOf(value));
    }

    public static <T> TreeSelectNode<T> of(T value, String title) {
        return new TreeSelectNode<>(value, title);
    }

    public TreeSelectNode<T> child(TreeSelectNode<T> child) {
        children.add(Objects.requireNonNull(child, "child"));
        return this;
    }

    public TreeSelectNode<T> children(Collection<? extends TreeSelectNode<T>> children) {
        if (children != null) {
            this.children.addAll(children);
        }
        return this;
    }

    public TreeSelectNode<T> disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    public TreeSelectNode<T> selectable(boolean selectable) {
        this.selectable = selectable;
        return this;
    }

    public T getValue() {
        return value;
    }

    public String getTitle() {
        return title;
    }

    public List<TreeSelectNode<T>> getChildren() {
        return List.copyOf(children);
    }

    public boolean isDisabled() {
        return disabled;
    }

    public boolean isSelectable() {
        return selectable;
    }
}
