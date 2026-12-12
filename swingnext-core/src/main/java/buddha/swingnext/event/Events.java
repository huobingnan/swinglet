package buddha.swingnext.event;

import org.greenrobot.eventbus.EventBus;

/**
 * EventBus 的基础封装。
 *
 * <p>应用级事件可以直接用 {@link #post(Object)} 发送；面板内部通常通过
 * {@link buddha.swingnext.component.JEventPanel#post(Object)} 和
 * {@link buddha.swingnext.component.JEventPanel#on(Class, java.util.function.Consumer)} 使用。</p>
 */
public final class Events {

    private Events() {
    }

    /**
     * 返回全局 EventBus。
     *
     * @return 全局总线
     */
    public static EventBus bus() {
        return EventBus.getDefault();
    }

    public static void post(Object event) {
        EventBus.getDefault().post(event);
    }

    /**
     * 发送粘性事件。之后注册的订阅者也能收到。
     *
     * @param event 事件
     */
    public static void postSticky(Object event) {
        EventBus.getDefault().postSticky(event);
    }

    /**
     * 读取指定类型的粘性事件。
     *
     * @param type 事件类型
     * @param <T>  事件类型
     * @return 粘性事件，可能为 {@code null}
     */
    public static <T> T getSticky(Class<T> type) {
        return EventBus.getDefault().getStickyEvent(type);
    }

    /**
     * 移除指定类型的粘性事件。
     *
     * @param type 事件类型
     * @param <T>  事件类型
     * @return 被移除的事件，可能为 {@code null}
     */
    public static <T> T removeSticky(Class<T> type) {
        return EventBus.getDefault().removeStickyEvent(type);
    }

    /**
     * 移除所有粘性事件。
     */
    public static void removeAllSticky() {
        EventBus.getDefault().removeAllStickyEvents();
    }

    public static void register(Object subscriber) {
        EventBus.getDefault().register(subscriber);
    }

    public static void unregister(Object subscriber) {
        EventBus.getDefault().unregister(subscriber);
    }
}
