package buddha.swingnext.builder;

import buddha.swingnext.component.JConfirmPopover;
import buddha.swingnext.component.PopoverPlacement;

import javax.swing.Icon;
import java.awt.Color;
import java.util.Objects;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * {@link JConfirmPopover} 的链式 Builder。
 *
 * <p>通常通过 {@code SwingNext.confirmPopover()} 创建：</p>
 * <pre>{@code
 * JConfirmPopover popover = SwingNext.confirmPopover()
 *         .title("删除记录？")
 *         .message("删除后无法恢复。")
 *         .danger()
 *         .confirmText("删除")
 *         .onConfirm(() -> delete())
 *         .build();
 *
 * popover.show(deleteButton);
 * }</pre>
 */
public final class ConfirmPopoverBuilder
        extends ComponentBuilder<JConfirmPopover, ConfirmPopoverBuilder> {

    private String title;
    private String message;
    private String confirmText;
    private String cancelText;
    private boolean danger;
    private boolean showIcon = true;
    private Icon icon;
    private Color accent;
    private int maxWidth = 320;
    private PopoverPlacement placement = PopoverPlacement.AUTO;
    private boolean closeOnConfirm = true;
    private Runnable onConfirm;
    private Supplier<CompletionStage<Void>> onConfirmAsync;
    private Runnable onCancel;
    private Consumer<Boolean> onOpenChange;

    /**
     * 通常通过 {@code SwingNext.confirmPopover()} 创建。
     */
    public ConfirmPopoverBuilder() {
    }

    public ConfirmPopoverBuilder title(String title) {
        this.title = title;
        return this;
    }

    public ConfirmPopoverBuilder message(String message) {
        this.message = message;
        return this;
    }

    public ConfirmPopoverBuilder confirmText(String confirmText) {
        this.confirmText = confirmText;
        return this;
    }

    public ConfirmPopoverBuilder cancelText(String cancelText) {
        this.cancelText = cancelText;
        return this;
    }

    /**
     * 危险操作：确认按钮和默认图标使用红色。
     *
     * @return {@code this}
     */
    public ConfirmPopoverBuilder danger() {
        return danger(true);
    }

    public ConfirmPopoverBuilder danger(boolean danger) {
        this.danger = danger;
        return this;
    }

    public ConfirmPopoverBuilder showIcon(boolean showIcon) {
        this.showIcon = showIcon;
        return this;
    }

    public ConfirmPopoverBuilder icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public ConfirmPopoverBuilder accent(Color accent) {
        this.accent = accent;
        return this;
    }

    public ConfirmPopoverBuilder maxWidth(int maxWidth) {
        if (maxWidth < 180) {
            throw new IllegalArgumentException("maxWidth must be at least 180");
        }
        this.maxWidth = maxWidth;
        return this;
    }

    public ConfirmPopoverBuilder placement(PopoverPlacement placement) {
        this.placement = Objects.requireNonNull(placement, "placement");
        return this;
    }

    public ConfirmPopoverBuilder closeOnConfirm(boolean closeOnConfirm) {
        this.closeOnConfirm = closeOnConfirm;
        return this;
    }

    /**
     * 同步确认回调。抛出异常时 Popover 保持打开并显示错误。
     *
     * @param onConfirm 确认逻辑
     * @return {@code this}
     */
    public ConfirmPopoverBuilder onConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
        return this;
    }

    /**
     * 异步确认回调：Popover 显示处理中状态，完成后关闭或显示错误。
     * 回调在 EDT 上执行，应快速返回 {@link CompletionStage}，不要在这里阻塞。
     *
     * @param onConfirmAsync 返回异步结果的逻辑
     * @return {@code this}
     */
    public ConfirmPopoverBuilder onConfirmAsync(
            Supplier<CompletionStage<Void>> onConfirmAsync) {
        this.onConfirmAsync = onConfirmAsync;
        return this;
    }

    public ConfirmPopoverBuilder onCancel(Runnable onCancel) {
        this.onCancel = onCancel;
        return this;
    }

    public ConfirmPopoverBuilder onOpenChange(Consumer<Boolean> onOpenChange) {
        this.onOpenChange = onOpenChange;
        return this;
    }

    @Override
    protected JConfirmPopover create() {
        return new JConfirmPopover();
    }

    @Override
    protected void apply(JConfirmPopover popover) {
        super.apply(popover);
        if (title != null) {
            popover.setTitle(title);
        }
        if (message != null) {
            popover.setMessage(message);
        }
        if (confirmText != null) {
            popover.setConfirmText(confirmText);
        }
        if (cancelText != null) {
            popover.setCancelText(cancelText);
        }
        popover.setDanger(danger);
        popover.setShowIcon(showIcon);
        popover.setIcon(icon);
        if (accent != null) {
            popover.setAccent(accent);
        }
        popover.setMaxWidth(maxWidth);
        popover.setPlacement(placement);
        popover.setCloseOnConfirm(closeOnConfirm);
        if (onConfirm != null) {
            popover.setOnConfirm(onConfirm);
        }
        if (onConfirmAsync != null) {
            popover.setOnConfirmAsync(onConfirmAsync);
        }
        popover.setOnCancel(onCancel);
        popover.setOnOpenChange(onOpenChange);
    }
}
