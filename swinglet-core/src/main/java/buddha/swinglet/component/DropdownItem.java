package buddha.swinglet.component;

import javax.swing.Icon;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Dropdown 的菜单项，支持图标、禁用态、危险操作、分隔线和子菜单。
 */
public final class DropdownItem {

    private final String key;
    private final String label;
    private final Icon icon;
    private final boolean disabled;
    private final boolean danger;
    private final boolean divider;
    private final List<DropdownItem> children;
    private final Runnable onClick;

    private DropdownItem(String key, String label, Icon icon, boolean disabled,
                         boolean danger, boolean divider, Collection<DropdownItem> children,
                         Runnable onClick) {
        this.key = key;
        this.label = label;
        this.icon = icon;
        this.disabled = disabled;
        this.danger = danger;
        this.divider = divider;
        this.children = List.copyOf(children);
        this.onClick = onClick;
    }

    public static DropdownItem of(String label) {
        return of(label, label);
    }

    public static DropdownItem of(String key, String label) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(label, "label");
        return new DropdownItem(key, label, null, false, false, false, List.of(), null);
    }

    public static DropdownItem divider() {
        return new DropdownItem(null, null, null, true, false, true, List.of(), null);
    }

    public static DropdownItem submenu(String key, String label,
                                       Collection<DropdownItem> children) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(children, "children");
        if (children.isEmpty()) {
            throw new IllegalArgumentException("A submenu must contain at least one item");
        }
        return new DropdownItem(key, label, null, false, false, false, children, null);
    }

    public static DropdownItem submenu(String key, String label, DropdownItem... children) {
        Objects.requireNonNull(children, "children");
        List<DropdownItem> items = new ArrayList<>(children.length);
        for (DropdownItem child : children) {
            items.add(Objects.requireNonNull(child, "child"));
        }
        return submenu(key, label, items);
    }

    public DropdownItem icon(Icon icon) {
        return copy(icon, disabled, danger, children, onClick);
    }

    public DropdownItem disabled(boolean disabled) {
        return copy(icon, disabled, danger, children, onClick);
    }

    public DropdownItem danger() {
        return danger(true);
    }

    public DropdownItem danger(boolean danger) {
        return copy(icon, disabled, danger, children, onClick);
    }

    public DropdownItem children(Collection<DropdownItem> children) {
        Objects.requireNonNull(children, "children");
        if (divider) {
            throw new IllegalStateException("A divider cannot have children");
        }
        return copy(icon, disabled, danger, children, onClick);
    }

    public DropdownItem onClick(Runnable onClick) {
        return copy(icon, disabled, danger, children, onClick);
    }

    private DropdownItem copy(Icon newIcon, boolean newDisabled, boolean newDanger,
                              Collection<DropdownItem> newChildren, Runnable newOnClick) {
        return new DropdownItem(key, label, newIcon, newDisabled, newDanger, divider,
                newChildren, newOnClick);
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public Icon getIcon() {
        return icon;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public boolean isDanger() {
        return danger;
    }

    public boolean isDivider() {
        return divider;
    }

    public List<DropdownItem> getChildren() {
        return children;
    }

    public boolean hasChildren() {
        return !children.isEmpty();
    }

    public Runnable getOnClick() {
        return onClick;
    }
}
