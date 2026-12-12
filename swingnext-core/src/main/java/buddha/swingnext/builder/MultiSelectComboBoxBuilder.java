package buddha.swingnext.builder;

import buddha.swingnext.component.JMultiSelectComboBox;


import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * {@link JMultiSelectComboBox} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.multiSelectComboBox(...)} 创建。</p>
 *
 * @param <E> 选项类型
 */
public final class MultiSelectComboBoxBuilder<E>
        extends ComponentBuilder<JMultiSelectComboBox<E>, MultiSelectComboBoxBuilder<E>> {

    private Collection<E> items;
    private Function<? super E, String> itemText;
    private Collection<E> selectedItems;
    private String placeholder = "";
    private boolean searchable;
    private boolean selectAllVisible = true;
    private boolean invertVisible = true;
    private boolean clearable = true;
    private int popupHeight = 320;
    private Predicate<? super E> disabledPredicate;
    private Consumer<List<E>> onSelectionChange;

    public MultiSelectComboBoxBuilder() {
    }

    public MultiSelectComboBoxBuilder(Collection<E> items) {
        this.items = Objects.requireNonNull(items, "items");
    }

    public MultiSelectComboBoxBuilder<E> items(Collection<E> items) {
        this.items = Objects.requireNonNull(items, "items");
        return this;
    }

    /**
     * 设置选项显示文本；默认 {@link String#valueOf(Object)}。
     *
     * @param itemText 文本函数
     * @return {@code this}
     */
    public MultiSelectComboBoxBuilder<E> itemText(Function<? super E, String> itemText) {
        this.itemText = itemText;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> selectedItems(Collection<E> selectedItems) {
        this.selectedItems = selectedItems;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> placeholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> searchable(boolean searchable) {
        this.searchable = searchable;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> selectAllVisible(boolean visible) {
        this.selectAllVisible = visible;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> invertVisible(boolean visible) {
        this.invertVisible = visible;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> clearable(boolean clearable) {
        this.clearable = clearable;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> popupHeight(int popupHeight) {
        if (popupHeight <= 0) {
            throw new IllegalArgumentException("popupHeight must be positive");
        }
        this.popupHeight = popupHeight;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> disabledPredicate(
            Predicate<? super E> disabledPredicate) {
        this.disabledPredicate = disabledPredicate;
        return this;
    }

    public MultiSelectComboBoxBuilder<E> onSelectionChange(
            Consumer<List<E>> listener) {
        this.onSelectionChange = Objects.requireNonNull(listener, "listener");
        return this;
    }

    @Override
    protected JMultiSelectComboBox<E> create() {
        return new JMultiSelectComboBox<>();
    }

    @Override
    protected void apply(JMultiSelectComboBox<E> comboBox) {
        super.apply(comboBox);
        if (itemText != null) {
            comboBox.setItemText(itemText);
        }
        comboBox.setPlaceholder(placeholder);
        comboBox.setSearchable(searchable);
        comboBox.setSelectAllVisible(selectAllVisible);
        comboBox.setInvertVisible(invertVisible);
        comboBox.setClearable(clearable);
        comboBox.setPopupHeight(popupHeight);
        if (disabledPredicate != null) {
            comboBox.setDisabledPredicate(disabledPredicate);
        }
        if (items != null) {
            comboBox.setItems(items);
        }
        if (selectedItems != null) {
            comboBox.setSelectedItems(selectedItems);
        }
        if (onSelectionChange != null) {
            comboBox.onSelectionChange(onSelectionChange);
        }
    }
}
