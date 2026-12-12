package buddha.swingnext.component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 多选 ComboBox 的纯数据模型：items、selected、filter、disabled。
 *
 * <p>不依赖 Swing，便于单测；UI 层只负责渲染和交互。</p>
 */
final class MultiSelectModel<E> {

    private final List<E> items = new ArrayList<>();
    private final LinkedHashSet<E> selected = new LinkedHashSet<>();
    private Function<? super E, String> itemText = String::valueOf;
    private Predicate<? super E> disabledPredicate = item -> false;

    void setItems(Collection<E> values) {
        Objects.requireNonNull(values, "items");
        LinkedHashSet<E> unique = new LinkedHashSet<>();
        for (E value : values) {
            unique.add(Objects.requireNonNull(value, "item"));
        }
        items.clear();
        items.addAll(unique);
        selected.retainAll(unique);
    }

    List<E> getItems() {
        return List.copyOf(items);
    }

    void setItemText(Function<? super E, String> itemText) {
        this.itemText = itemText == null ? String::valueOf : itemText;
    }

    String getItemText(E item) {
        if (item == null) {
            return "";
        }
        return Objects.toString(itemText.apply(item), "");
    }

    void setDisabledPredicate(Predicate<? super E> disabledPredicate) {
        this.disabledPredicate = disabledPredicate == null ? item -> false : disabledPredicate;
    }

    boolean isDisabled(E item) {
        return item != null && disabledPredicate.test(item);
    }

    void setSelectedItems(Collection<E> values) {
        if (values == null) {
            selected.clear();
            return;
        }
        Set<E> wanted = new HashSet<>(values);
        selected.clear();
        for (E item : items) {
            if (wanted.contains(item)) {
                selected.add(item);
            }
        }
    }

    List<E> getSelectedItems() {
        List<E> result = new ArrayList<>();
        for (E item : items) {
            if (selected.contains(item)) {
                result.add(item);
            }
        }
        return List.copyOf(result);
    }

    boolean isSelected(E item) {
        return selected.contains(item);
    }

    void toggle(E item) {
        if (item == null || !items.contains(item) || isDisabled(item)) {
            return;
        }
        if (!selected.remove(item)) {
            selected.add(item);
        }
    }

    void selectAll(String query) {
        for (E item : getFilteredItems(query)) {
            if (!isDisabled(item)) {
                selected.add(item);
            }
        }
    }

    void invert(String query) {
        for (E item : getFilteredItems(query)) {
            if (isDisabled(item)) {
                continue;
            }
            if (!selected.remove(item)) {
                selected.add(item);
            }
        }
    }

    void clearSelection() {
        selected.clear();
    }

    int getSelectionCount() {
        return selected.size();
    }

    List<E> getFilteredItems(String query) {
        String normalized = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return List.copyOf(items);
        }
        List<E> result = new ArrayList<>();
        for (E item : items) {
            String text = getItemText(item).toLowerCase(Locale.ROOT);
            if (text.contains(normalized)) {
                result.add(item);
            }
        }
        return result;
    }
}
