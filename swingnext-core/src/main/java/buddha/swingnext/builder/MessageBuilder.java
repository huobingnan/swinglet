package buddha.swingnext.builder;

import buddha.swingnext.component.JMessage;
import buddha.swingnext.component.MessageType;

import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.time.Duration;
import java.util.Objects;

/**
 * {@link JMessage} 的链式 Builder。
 *
 * <pre>{@code
 * SwingNext.message("This is a success message")
 *         .success()
 *         .duration(Duration.ofSeconds(3))
 *         .show(frame);
 * }</pre>
 */
public final class MessageBuilder {

    private final String text;
    private MessageType type = MessageType.INFO;
    private long durationMillis = 3000;
    private Runnable onClose;

    /**
     * 通常通过 {@code SwingNext.message(...)} 创建。
     *
     * @param text 消息文本
     */
    public MessageBuilder(String text) {
        this.text = text == null ? "" : text;
    }

    public MessageBuilder type(MessageType type) {
        this.type = Objects.requireNonNull(type, "type");
        return this;
    }

    public MessageBuilder info() {
        return type(MessageType.INFO);
    }

    public MessageBuilder success() {
        return type(MessageType.SUCCESS);
    }

    public MessageBuilder warning() {
        return type(MessageType.WARNING);
    }

    public MessageBuilder error() {
        return type(MessageType.ERROR);
    }

    public MessageBuilder loading() {
        return type(MessageType.LOADING);
    }

    /**
     * 展示时长；0 表示不自动关闭。
     *
     * @param duration 时长
     * @return {@code this}
     */
    public MessageBuilder duration(Duration duration) {
        if (duration == null || duration.isNegative() || duration.isZero()) {
            return durationMillis(0);
        }
        long millis;
        try {
            millis = duration.toMillis();
        } catch (ArithmeticException ex) {
            millis = Long.MAX_VALUE;
        }
        return durationMillis(millis);
    }

    public MessageBuilder durationMillis(long durationMillis) {
        this.durationMillis = Math.max(0, durationMillis);
        return this;
    }

    public MessageBuilder onClose(Runnable onClose) {
        this.onClose = onClose;
        return this;
    }

    public JMessage build() {
        return new JMessage(type, text, durationMillis, onClose);
    }

    public JMessage show() {
        Window window = activeWindow();
        if (window == null) {
            throw new IllegalStateException("没有可用的活动窗口");
        }
        return show(window);
    }

    public JMessage show(Component owner) {
        Window window = owner instanceof Window value
                ? value
                : javax.swing.SwingUtilities.getWindowAncestor(owner);
        if (window == null) {
            throw new IllegalStateException("组件不属于任何窗口");
        }
        return show(window);
    }

    public JMessage show(Window window) {
        JMessage message = build();
        message.show(window);
        return message;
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
