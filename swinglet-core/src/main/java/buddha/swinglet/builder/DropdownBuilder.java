package buddha.swinglet.builder;

import buddha.swinglet.component.DropdownItem;
import buddha.swinglet.component.DropdownOpenSource;
import buddha.swinglet.component.DropdownPlacement;
import buddha.swinglet.component.DropdownTrigger;
import buddha.swinglet.component.JDropdown;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * {@link JDropdown} 的链式 Builder。
 *
 * <pre>{@code
 * JDropdown dropdown = Swinglet.dropdown()
 *         .trigger(Swinglet.button("更多").build())
 *         .triggerMode(DropdownTrigger.CLICK)
 *         .item("edit", "编辑", () -> edit())
 *         .divider()
 *         .item(DropdownItem.of("delete", "删除").danger())
 *         .build();
 * }</pre>
 */
public final class DropdownBuilder extends ComponentBuilder<JDropdown, DropdownBuilder> {

    private Component trigger;
    private final List<DropdownItem> items = new ArrayList<>();
    private EnumSet<DropdownTrigger> triggerModes = EnumSet.of(DropdownTrigger.HOVER);
    private DropdownPlacement placement = DropdownPlacement.BOTTOM_LEFT;
    private boolean autoAdjustOverflow = true;
    private boolean disabled;
    private boolean closeOnItemClick = true;
    private Component popupContent;
    private Consumer<DropdownItem> onSelect;
    private BiConsumer<Boolean, DropdownOpenSource> onOpenChange;

    public DropdownBuilder trigger(Component trigger) {
        this.trigger = Objects.requireNonNull(trigger, "trigger");
        return this;
    }

    public DropdownBuilder item(String label) {
        items.add(DropdownItem.of(label));
        return this;
    }

    public DropdownBuilder item(String key, String label) {
        items.add(DropdownItem.of(key, label));
        return this;
    }

    public DropdownBuilder item(String key, String label, Runnable onClick) {
        items.add(DropdownItem.of(key, label).onClick(onClick));
        return this;
    }

    public DropdownBuilder item(DropdownItem item) {
        items.add(Objects.requireNonNull(item, "item"));
        return this;
    }

    public DropdownBuilder items(Collection<DropdownItem> items) {
        this.items.clear();
        for (DropdownItem item : Objects.requireNonNull(items, "items")) {
            this.items.add(Objects.requireNonNull(item, "item"));
        }
        return this;
    }

    public DropdownBuilder divider() {
        items.add(DropdownItem.divider());
        return this;
    }

    public DropdownBuilder triggerMode(DropdownTrigger trigger) {
        this.triggerModes = EnumSet.of(Objects.requireNonNull(trigger, "trigger"));
        return this;
    }

    public DropdownBuilder triggerModes(Set<DropdownTrigger> triggerModes) {
        Objects.requireNonNull(triggerModes, "triggerModes");
        if (triggerModes.isEmpty()) {
            throw new IllegalArgumentException("At least one trigger mode is required");
        }
        this.triggerModes = EnumSet.copyOf(triggerModes);
        return this;
    }

    public DropdownBuilder placement(DropdownPlacement placement) {
        this.placement = Objects.requireNonNull(placement, "placement");
        return this;
    }

    public DropdownBuilder autoAdjustOverflow(boolean autoAdjustOverflow) {
        this.autoAdjustOverflow = autoAdjustOverflow;
        return this;
    }

    public DropdownBuilder disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    public DropdownBuilder closeOnItemClick(boolean closeOnItemClick) {
        this.closeOnItemClick = closeOnItemClick;
        return this;
    }

    public DropdownBuilder popupContent(Component popupContent) {
        this.popupContent = Objects.requireNonNull(popupContent, "popupContent");
        return this;
    }

    public DropdownBuilder onSelect(Consumer<DropdownItem> onSelect) {
        this.onSelect = onSelect;
        return this;
    }

    public DropdownBuilder onOpenChange(
            BiConsumer<Boolean, DropdownOpenSource> onOpenChange) {
        this.onOpenChange = onOpenChange;
        return this;
    }

    @Override
    protected JDropdown create() {
        return new JDropdown();
    }

    @Override
    protected void apply(JDropdown dropdown) {
        super.apply(dropdown);
        dropdown.setTrigger(trigger);
        dropdown.setItems(items);
        dropdown.setTriggerModes(triggerModes);
        dropdown.setPlacement(placement);
        dropdown.setAutoAdjustOverflow(autoAdjustOverflow);
        dropdown.setDisabled(disabled);
        dropdown.setCloseOnItemClick(closeOnItemClick);
        dropdown.setOnSelect(onSelect);
        dropdown.setOnOpenChange(onOpenChange);
        if (popupContent != null) {
            dropdown.setPopupContent(popupContent);
        }
    }
}
