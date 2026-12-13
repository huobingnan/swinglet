package buddha.swingnext.builder;

import buddha.swingnext.component.JNotification;
import buddha.swingnext.component.NotificationType;

import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.time.Duration;
import java.util.Objects;

/**
 * {@link JNotification} 的链式 Builder。
 *
 * <pre>{@code
 * SwingNext.notification("保存成功")
 *         .message("用户资料已更新")
 *         .success()
 *         .timeout(Duration.ofSeconds(4))
 *         .show(frame);
 * }</pre>
 */
public final class NotificationBuilder {

    private String title;
    private String message;
    private NotificationType type = NotificationType.INFO;
    private int width = 360;
    private long timeoutMillis = 4500;
    private String actionText;
    private Runnable action;
    private boolean closeOnAction = true;
    private Runnable onClose;

    /**
     * 通常通过 {@code SwingNext.notification(...)} 创建。
     */
    public NotificationBuilder() {
    }

    public NotificationBuilder title(String title) {
        this.title = title;
        return this;
    }

    public NotificationBuilder message(String message) {
        this.message = message;
        return this;
    }

    public NotificationBuilder type(NotificationType type) {
        this.type = Objects.requireNonNull(type, "type");
        return this;
    }

    public NotificationBuilder info() {
        return type(NotificationType.INFO);
    }

    public NotificationBuilder success() {
        return type(NotificationType.SUCCESS);
    }

    public NotificationBuilder warning() {
        return type(NotificationType.WARNING);
    }

    public NotificationBuilder error() {
        return type(NotificationType.ERROR);
    }

    public NotificationBuilder width(int width) {
        if (width < 260) {
            throw new IllegalArgumentException("width must be at least 260");
        }
        this.width = width;
        return this;
    }

    /**
     * 自动关闭时间；0 表示不自动关闭。
     *
     * @param timeout 超时时间
     * @return {@code this}
     */
    public NotificationBuilder timeout(Duration timeout) {
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            return timeoutMillis(0);
        }
        long millis;
        try {
            millis = timeout.toMillis();
        } catch (ArithmeticException ex) {
            millis = Long.MAX_VALUE;
        }
        return timeoutMillis(millis);
    }

    public NotificationBuilder timeoutMillis(long timeoutMillis) {
        this.timeoutMillis = Math.max(0, timeoutMillis);
        return this;
    }

    public NotificationBuilder action(String text, Runnable action) {
        this.actionText = text;
        this.action = action;
        return this;
    }

    public NotificationBuilder closeOnAction(boolean closeOnAction) {
        this.closeOnAction = closeOnAction;
        return this;
    }

    public NotificationBuilder onClose(Runnable onClose) {
        this.onClose = onClose;
        return this;
    }

    public JNotification build() {
        return new JNotification(type, title, message, width,
                timeoutMillis, actionText, action, closeOnAction, onClose);
    }

    /**
     * 在当前活动窗口显示通知。
     *
     * @return 通知句柄
     */
    public JNotification show() {
        Window window = activeWindow();
        if (window == null) {
            throw new IllegalStateException("没有可用的活动窗口");
        }
        return show(window);
    }

    /**
     * 在指定内容所属窗口显示通知。
     *
     * @param owner 窗口或窗口内组件
     * @return 通知句柄
     */
    public JNotification show(Component owner) {
        Window window = owner instanceof Window value
                ? value
                : javax.swing.SwingUtilities.getWindowAncestor(owner);
        if (window == null) {
            throw new IllegalStateException("组件不属于任何窗口");
        }
        return show(window);
    }

    public JNotification show(Window window) {
        JNotification notification = build();
        notification.show(window);
        return notification;
    }

    private static Window activeWindow() {
        Window active = KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .getActiveWindow();
        if (active != null) {
            return active;
        }
        for (Window window : Window.getWindows()) {
            if (window.isShowing()) {
                return window;
            }
        }
        return null;
    }
}
