package buddha.swingnext.component;

import buddha.swingnext.event.Events;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.LayoutManager;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 带事件总线生命周期的面板基类。
 *
 * <p>挂载到可显示层级时（{@link #addNotify()}）自动注册 EventBus，
 * 从层级移除时（{@link #removeNotify()}）自动反注册；{@link #dispose()}
 * 用于视图真正废弃时做最终清理。</p>
 *
 * <p>事件通过类型化 API 订阅：</p>
 * <pre>{@code
 * on(UserSelected.class, event -> detailPanel.show(event.userId()));
 * post(new UserSelected(42));
 * }</pre>
 *
 * <p>所有通过 {@code on(...)} 注册的 handler 都保证在 EDT 上执行。</p>
 */
public class JEventPanel extends JPanel {

    private final CopyOnWriteArrayList<Binding<?>> bindings = new CopyOnWriteArrayList<>();

    private volatile boolean registered;
    private volatile boolean disposed;

    public JEventPanel() {
    }

    public JEventPanel(LayoutManager layout) {
        super(layout);
    }

    public JEventPanel(boolean isDoubleBuffered) {
        super(isDoubleBuffered);
    }

    public JEventPanel(LayoutManager layout, boolean isDoubleBuffered) {
        super(layout, isDoubleBuffered);
    }

    /**
     * 订阅指定类型的事件。父类型 handler 可以接收子类型事件。
     *
     * @param eventType 事件类型
     * @param handler   事件处理逻辑，保证在 EDT 上执行
     * @param <T>       事件类型
     * @return {@code this}
     */
    public final <T> JEventPanel on(Class<T> eventType, Consumer<? super T> handler) {
        bindings.add(new Binding<>(
                Objects.requireNonNull(eventType, "eventType"),
                Objects.requireNonNull(handler, "handler")));
        return this;
    }

    /**
     * 移除与 {@link #on(Class, Consumer)} 对应的一次订阅。
     *
     * @param eventType 事件类型
     * @param handler   之前注册的同一个 handler 实例
     * @param <T>       事件类型
     * @return {@code this}
     */
    public final <T> JEventPanel off(Class<T> eventType, Consumer<? super T> handler) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(handler, "handler");
        bindings.removeIf(binding -> binding.matches(eventType, handler));
        return this;
    }

    /**
     * 发送事件。可从任意线程调用。
     *
     * @param event 事件
     */
    public final void post(Object event) {
        Events.post(event);
    }

    /**
     * 发送粘性事件。
     *
     * @param event 事件
     */
    public final void postSticky(Object event) {
        Events.postSticky(event);
    }

    /**
     * 读取粘性事件。
     *
     * @param type 事件类型
     * @param <T>  事件类型
     * @return 粘性事件，可能为 {@code null}
     */
    public final <T> T getSticky(Class<T> type) {
        return Events.getSticky(type);
    }

    /**
     * 移除粘性事件。
     *
     * @param type 事件类型
     * @param <T>  事件类型
     * @return 被移除的事件，可能为 {@code null}
     */
    public final <T> T removeSticky(Class<T> type) {
        return Events.removeSticky(type);
    }

    /**
     * EventBus 统一入口：接收所有事件，再按类型分发给 {@link #on(Class, Consumer)}
     * 注册的 handler。
     *
     * <p>使用 {@link ThreadMode#POSTING} 是为了避免 EventBus 在普通 JVM 上对
     * {@code MAIN} 的错误线程语义；EDT 派发由本类自己完成。{@code sticky = true}
     * 让面板挂载时也能收到此前发布的粘性事件。</p>
     *
     * @param event 事件
     */
    @Subscribe(threadMode = ThreadMode.POSTING, sticky = true)
    public final void onBusEvent(Object event) {
        if (event == null || bindings.isEmpty()) {
            return;
        }
        Runnable dispatch = () -> dispatchOnEdt(event);
        if (SwingUtilities.isEventDispatchThread()) {
            dispatch.run();
        } else {
            SwingUtilities.invokeLater(dispatch);
        }
    }

    private void dispatchOnEdt(Object event) {
        if (!registered || disposed) {
            return;
        }
        for (Binding<?> binding : bindings) {
            if (binding.accepts(event)) {
                try {
                    binding.dispatch(event);
                } catch (RuntimeException ex) {
                    reportHandlerException(ex);
                }
            }
        }
    }

    private static void reportHandlerException(RuntimeException exception) {
        Thread thread = Thread.currentThread();
        Thread.UncaughtExceptionHandler handler = thread.getUncaughtExceptionHandler();
        if (handler != null) {
            handler.uncaughtException(thread, exception);
        } else {
            exception.printStackTrace();
        }
    }

    /**
     * 调用 {@link #onMount()} 并注册 EventBus。
     *
     * <p>先执行 onMount，保证视图初始化完成后，注册时补发的粘性事件可以安全回调。
     * 声明为 final，子类请覆盖 {@link #onMount()} / {@link #onUnmount()}。</p>
     */
    @Override
    public final void addNotify() {
        super.addNotify();
        if (disposed || registered) {
            return;
        }
        onMount();
        registered = true;
        try {
            Events.register(this);
        } catch (RuntimeException ex) {
            registered = false;
            throw ex;
        }
    }

    /**
     * 反注册 EventBus 并调用 {@link #onUnmount()}。
     */
    @Override
    public final void removeNotify() {
        try {
            if (registered) {
                try {
                    Events.unregister(this);
                } finally {
                    registered = false;
                }
                onUnmount();
            }
        } finally {
            super.removeNotify();
        }
    }

    /**
     * 显式销毁：确保反注册、清空订阅，并调用 {@link #onDispose()}。
     *
     * <p>面板被移出窗口时 {@link #removeNotify()} 已经会反注册；dispose 用于视图
     * 真正废弃、需要停止定时器或后台任务的场景。</p>
     */
    public final void dispose() {
        if (disposed) {
            return;
        }
        disposed = true;
        if (registered) {
            try {
                Events.unregister(this);
            } finally {
                registered = false;
            }
        }
        bindings.clear();
        onDispose();
    }

    /**
     * 当前是否已注册到 EventBus。
     *
     * @return 是否已注册
     */
    public final boolean isRegistered() {
        return registered;
    }

    /**
     * 是否已调用 {@link #dispose()}。
     *
     * @return 是否已销毁
     */
    public final boolean isDisposed() {
        return disposed;
    }

    /**
     * 面板挂载到可显示层级后的回调。
     */
    protected void onMount() {
    }

    /**
     * 面板从可显示层级移除后的回调。
     */
    protected void onUnmount() {
    }

    /**
     * 面板销毁时的回调。
     */
    protected void onDispose() {
    }

    private record Binding<T>(Class<T> type, Consumer<? super T> handler) {

        boolean accepts(Object event) {
            return type.isInstance(event);
        }

        @SuppressWarnings("unchecked")
        void dispatch(Object event) {
            handler.accept((T) event);
        }

        boolean matches(Class<?> eventType, Consumer<?> eventHandler) {
            return type == eventType && handler == eventHandler;
        }
    }
}
