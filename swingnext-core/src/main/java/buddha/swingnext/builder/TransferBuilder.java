package buddha.swingnext.builder;

import buddha.swingnext.component.JTransfer;
import buddha.swingnext.component.TransferItem;
import buddha.swingnext.component.TransferRenderer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * {@link JTransfer} 的链式 Builder。
 *
 * @param <T> 值类型
 */
public final class TransferBuilder<T> {

    private final List<TransferItem<T>> items = new ArrayList<>();
    private Collection<T> targetKeys = List.of();
    private String sourceTitle = "待选";
    private String targetTitle = "已选";
    private boolean showSearch = true;
    private boolean showSelectAll = true;
    private TransferRenderer<T> renderer;
    private BiConsumer<List<T>, List<T>> onChange;

    public TransferBuilder() {
    }

    public TransferBuilder(Collection<TransferItem<T>> items) {
        if (items != null) {
            this.items.addAll(items);
        }
    }

    public TransferBuilder<T> item(TransferItem<T> item) {
        items.add(Objects.requireNonNull(item, "item"));
        return this;
    }

    public TransferBuilder<T> items(Collection<TransferItem<T>> items) {
        if (items != null) {
            this.items.addAll(items);
        }
        return this;
    }

    public TransferBuilder<T> targetKeys(Collection<T> keys) {
        this.targetKeys = keys == null ? List.of() : keys;
        return this;
    }

    public TransferBuilder<T> titles(String sourceTitle, String targetTitle) {
        this.sourceTitle = sourceTitle;
        this.targetTitle = targetTitle;
        return this;
    }

    public TransferBuilder<T> showSearch(boolean showSearch) {
        this.showSearch = showSearch;
        return this;
    }

    public TransferBuilder<T> showSelectAll(boolean showSelectAll) {
        this.showSelectAll = showSelectAll;
        return this;
    }

    public TransferBuilder<T> renderer(TransferRenderer<T> renderer) {
        this.renderer = renderer;
        return this;
    }

    public TransferBuilder<T> onChange(BiConsumer<List<T>, List<T>> onChange) {
        this.onChange = onChange;
        return this;
    }

    public JTransfer<T> build() {
        JTransfer<T> transfer = new JTransfer<>();
        transfer.setShowSearch(showSearch);
        transfer.setShowSelectAll(showSelectAll);
        transfer.setTitles(sourceTitle, targetTitle);
        transfer.setItems(items);
        transfer.setTargetKeys(targetKeys);
        transfer.setRenderer(renderer);
        transfer.setOnChange(onChange);
        return transfer;
    }
}
