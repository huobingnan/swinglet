package buddha.swingnext.component;

import java.util.Objects;

/**
 * 穿梭框中的一项。
 *
 * @param <T> 值类型
 */
public final class TransferItem<T> {

    private final T value;
    private final String title;
    private String description = "";
    private boolean disabled;

    private TransferItem(T value, String title) {
        this.value = Objects.requireNonNull(value, "value");
        this.title = title == null ? String.valueOf(value) : title;
    }

    public static <T> TransferItem<T> of(T value) {
        return new TransferItem<>(value, String.valueOf(value));
    }

    public static <T> TransferItem<T> of(T value, String title) {
        return new TransferItem<>(value, title);
    }

    public TransferItem<T> description(String description) {
        this.description = description == null ? "" : description;
        return this;
    }

    public TransferItem<T> disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    public T getValue() {
        return value;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDisabled() {
        return disabled;
    }
}
