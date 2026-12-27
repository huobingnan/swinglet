package buddha.swinglet.builder;

import buddha.swinglet.component.JErrorDialog;

import java.awt.Window;

/**
 * {@link JErrorDialog} 的链式 Builder。
 *
 * <pre>{@code
 * Swinglet.errorDialog(ex)
 *         .owner(frame)
 *         .title("保存失败")
 *         .message("无法写入用户信息，请稍后重试")
 *         .showAndWait();
 * }</pre>
 */
public final class ErrorDialogBuilder {

    private final Throwable throwable;
    private Window owner;
    private String title = "发生错误";
    private String message;
    private String context;
    private int width = 520;
    private boolean detailsVisible;
    private Runnable onClose;

    /**
     * 通常通过 {@code Swinglet.errorDialog(...)} 创建。
     *
     * @param throwable 要展示的异常，允许为 null
     */
    public ErrorDialogBuilder(Throwable throwable) {
        this.throwable = throwable;
    }

    public ErrorDialogBuilder owner(Window owner) {
        this.owner = owner;
        return this;
    }

    public ErrorDialogBuilder title(String title) {
        this.title = title;
        return this;
    }

    /**
     * 自定义摘要文字；非空时覆盖自动摘要。
     *
     * @param message 摘要文字
     * @return {@code this}
     */
    public ErrorDialogBuilder message(String message) {
        this.message = message;
        return this;
    }

    /**
     * 补充信息行，例如线程名、时间戳。
     *
     * @param context 补充信息
     * @return {@code this}
     */
    public ErrorDialogBuilder context(String context) {
        this.context = context;
        return this;
    }

    /**
     * 设置对话框宽度。
     *
     * @param width 宽度，不能小于 360
     * @return {@code this}
     * @throws IllegalArgumentException 宽度小于 360
     */
    public ErrorDialogBuilder width(int width) {
        if (width < 360) {
            throw new IllegalArgumentException("width must be at least 360");
        }
        this.width = width;
        return this;
    }

    /**
     * 是否默认展开堆栈详情。
     *
     * @param detailsVisible true 表示展开
     * @return {@code this}
     */
    public ErrorDialogBuilder detailsVisible(boolean detailsVisible) {
        this.detailsVisible = detailsVisible;
        return this;
    }

    /**
     * 关闭后回调。
     *
     * @param onClose 回调
     * @return {@code this}
     */
    public ErrorDialogBuilder onClose(Runnable onClose) {
        this.onClose = onClose;
        return this;
    }

    public JErrorDialog build() {
        JErrorDialog dialog = new JErrorDialog(throwable);
        if (owner != null) {
            dialog.setOwner(owner);
        }
        if (title != null) {
            dialog.setTitle(title);
        }
        if (message != null) {
            dialog.setMessage(message);
        }
        if (context != null) {
            dialog.setContext(context);
        }
        dialog.setPreferredWidth(width);
        dialog.setDetailsVisible(detailsVisible);
        if (onClose != null) {
            dialog.onClose(onClose);
        }
        return dialog;
    }

    /**
     * 构建并以模态方式显示，阻塞到用户关闭。
     */
    public void showAndWait() {
        build().showAndWait();
    }
}
