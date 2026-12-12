# 事件总线与 JPanel 生命周期

> 状态：已确认并落地 · 2026-12-12

---

## 1. 目标

1. 提供一个所有视图/容器都能继承的 `JPanel` 基类。
2. 面板挂载时自动注册 EventBus，卸载/销毁时自动反注册。
3. 提供简单、类型安全的跨组件通信 API，不需要每个视图写一堆 `@Subscribe` 方法。
4. 保证事件处理在 Swing EDT 上执行。
5. 与现有 `SwingNext.panel(...)`、`JImageViewer` 和单一工厂约定兼容。

---

## 2. 实测结论与约束

### 2.1 EventBus 3.3.1（eventbus-java）的限制

| 实测项 | 结果 | 影响 |
| :--- | :--- | :--- |
| `ThreadMode.MAIN` 在 JVM 上 | 仍在 post 的线程执行，**不切到 EDT** | 不能直接用 `MAIN` 更新界面 |
| 对没有 `@Subscribe` 方法的对象 `register` | **抛 NPE**（`clazz` 为 null） | 不能无条件 `register(this)` |
| 订阅方法可见性 | 必须是 public，且所在类可被反射访问 | 视图需要额外样板代码 |
| `Object` 参数的订阅方法 | 能收到所有事件 | 可以用一个统一入口做类型分发 |
| 事件继承 | 默认开启 | 父类型 handler 能收到子类型事件 |

结论：**EventBus 做底层，`JEventPanel` 做一层带生命周期和 EDT 派发的薄封装**。

### 2.2 当前项目现状

- `Events` 已有 `post/register/unregister/bus`，但还只是门面。
- `SwingNext.panel(...)` 目前返回普通 `JPanel`。
- `JImageViewer extends JPanel`，自己管理生命周期。
- `FrameBuilder` 的 content 接收 `Container`，可以接收 `JEventPanel`。
- 无头测试环境已验证：对 `JPanel` 手动调用 `addNotify()` / `removeNotify()` 可以正常工作。

---

## 3. 设计

### 3.1 `JEventPanel extends JPanel`

```java
public class JEventPanel extends JPanel {

    private final CopyOnWriteArrayList<Binding<?>> bindings = new CopyOnWriteArrayList<>();
    private volatile boolean registered;
    private volatile boolean disposed;

    public JEventPanel() { }
    public JEventPanel(LayoutManager layout) { super(layout); }
    // 其余 JPanel 构造器按需补齐

    /**
     * 订阅指定类型的事件，handler 一定在 EDT 上执行。
     */
    public final <T> JEventPanel on(Class<T> eventType, Consumer<? super T> handler) {
        bindings.add(new Binding<>(eventType, handler));
        return this;
    }

    public final <T> JEventPanel off(Class<T> eventType, Consumer<? super T> handler) {
        bindings.removeIf(binding -> binding.matches(eventType, handler));
        return this;
    }

    public final void post(Object event) {
        Events.post(event);
    }

    public final void postSticky(Object event) {
        Events.postSticky(event);
    }

    /**
     * EventBus 统一入口：接收所有事件，再按类型分发给 on(...) 注册的 handler。
     * POSTING 保证 EventBus 不会替我们做错误的线程切换；EDT 派发由我们自己做。
     */
    @Subscribe(threadMode = ThreadMode.POSTING, sticky = true)
    public final void onBusEvent(Object event) {
        if (event == null || bindings.isEmpty()) {
            return;
        }
        Runnable dispatch = () -> {
            if (!registered || disposed) {
                return;
            }
            for (Binding<?> binding : bindings) {
                if (binding.accepts(event)) {
                    binding.dispatch(event);
                }
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            dispatch.run();
        } else {
            SwingUtilities.invokeLater(dispatch);
        }
    }

    @Override
    public final void addNotify() {
        super.addNotify();
        if (!disposed && !registered) {
            onMount();
            registered = true;
            try {
                Events.register(this);
            } catch (RuntimeException ex) {
                registered = false;
                throw ex;
            }
        }
    }

    @Override
    public final void removeNotify() {
        try {
            if (registered) {
                Events.unregister(this);
                registered = false;
                onUnmount();
            }
        } finally {
            super.removeNotify();
        }
    }

    /**
     * 显式销毁：停止定时器/后台任务，并确保 EventBus 已反注册。
     * 面板被移出窗口时 removeNotify 已经会反注册；dispose 用于视图真正废弃的场景。
     */
    public final void dispose() {
        if (disposed) {
            return;
        }
        disposed = true;
        if (registered) {
            Events.unregister(this);
            registered = false;
        }
        bindings.clear();
        onDispose();
    }

    public final boolean isRegistered() {
        return registered;
    }

    protected void onMount() { }
    protected void onUnmount() { }
    protected void onDispose() { }
}
```

`Binding` 是一个小的内部记录：

```java
private record Binding<T>(Class<T> type, Consumer<? super T> handler) {
    boolean accepts(Object event) { return type.isInstance(event); }
    @SuppressWarnings("unchecked")
    void dispatch(Object event) { handler.accept((T) event); }
}
```

### 3.2 为什么注册放在 `addNotify`，而不是构造器

| 时机 | 行为 | 原因 |
| :--- | :--- | :--- |
| 构造器 | **不注册** | 子类字段还没初始化，事件可能立刻回调到半成品对象；未显示的面板会泄漏 |
| `addNotify` | 调用 `onMount()` + 注册 EventBus | Swing 的“挂载”生命周期，组件已加入可显示层级 |
| `removeNotify` | 反注册 + 调用 `onUnmount()` | 组件被移出层级/窗口关闭；可重复挂载 |
| `dispose` | 确保反注册 + 清空绑定 + `onDispose()` | 视图真正废弃，清理定时器/后台任务 |

注意：

- `addNotify` / `removeNotify` 可能被调用多次（移出再移入），基类做幂等处理。
- 视图如果只是 `setVisible(false)`，仍然注册；如果不希望隐藏视图继续收事件，可以后续加“显示时注册”策略。
- 面板创建但从未加入窗口时**不会**收到事件；需要提前接收的场景用 sticky event。

### 3.3 为什么不用原生 `@Subscribe`

不是不能，而是**不适合作为框架默认 API**：

- EventBus 的 `MAIN` 在 JVM 上不保证 EDT。
- 每个视图都要写 public `@Subscribe` 方法，还要自己处理线程切换。
- 没有 `@Subscribe` 的 JPanel 直接 `register` 会 NPE。
- 统一用 `@Subscribe(POSTING, sticky = true) onBusEvent(Object)` + 类型过滤，可以做到：
  - 一个入口注册；
  - 类型安全的 `on(Class<T>, Consumer<T>)`；
  - 统一 EDT 派发；
  - 统一生命周期。

如果某个视图确实想用原生 `@Subscribe`，仍然可以（EventBus 也会扫描到），但框架文档推荐使用 `on(...)`。

### 3.4 与现有面板/查看器集成

**`JEventPanel` 替换 `PanelBuilder` 的底层类型：**

```java
public final class PanelBuilder extends ComponentBuilder<JEventPanel, PanelBuilder> {
    @Override
    protected JEventPanel create() {
        return new JEventPanel(layout);
    }
}
```

- `SwingNext.panel(...)` 的调用方式不变，只是 `build()` 返回 `JEventPanel`。
- 因为 `JEventPanel extends JPanel`，现有 `JPanel panel = SwingNext.panel(...).build()` 仍然编译。
- 所有通过 `SwingNext.panel` 创建的视图/容器自动拥有事件总线生命周期。

**`JImageViewer` 改为继承 `JEventPanel`：**

```java
public final class JImageViewer extends JEventPanel {
    ...
    @Override
    protected void onDispose() {
        stopSlideshow();
        // 取消 loader、关闭缩略图线程
        super.onDispose();
    }
}
```

- 查看器自动参与事件总线生命周期。
- `dispose()` 由基类统一提供；查看器把清理逻辑放到 `onDispose()`。

### 3.5 使用示例

```java
public record UserSelected(long userId) { }

final class UserListPanel extends JEventPanel {
    UserListPanel() {
        super(new MigLayout("fill, insets 16"));
        // ... 列表 UI
    }

    void select(User user) {
        post(new UserSelected(user.id()));
    }
}

final class UserDetailPanel extends JEventPanel {
    private final JLabel title = new JLabel("请选择用户");

    UserDetailPanel() {
        super(new MigLayout("fill, insets 16"));
        add(title);
        on(UserSelected.class, event ->
                title.setText("用户 #" + event.userId()));
    }
}
```

- 两个面板加入同一个窗口后，`addNotify` 自动注册。
- `select` 里 `post`，详情面板的 handler 在 EDT 上更新界面。
- 面板移出窗口时自动反注册；窗口关闭/视图废弃时可再调用 `dispose()` 清理资源。

### 3.6 `Events` 门面补充

```java
public static void postSticky(Object event);
public static <T> T getSticky(Class<T> type);
public static <T> T removeSticky(Class<T> type);
public static void removeAllSticky();
```

`JEventPanel.postSticky(...)` 委托给这些方法。

---

## 4. 线程、顺序、异常、粘性事件

- **线程**：`on(...)` 的 handler 一定在 EDT 上执行；即使事件从后台线程 post。
- **顺序**：EventBus 的 POSTING 调用是同步的；`JEventPanel` 从后台线程收到事件后按 `invokeLater` 入队，EDT 侧保持先进先出。EDT 内 post 时 handler 同步执行。
- **异常**：单个 handler 抛异常不会影响后面的 handler；基类对每个 handler 做 try/catch，交给当前线程的 `UncaughtExceptionHandler`，没有处理器时打印堆栈。
- **粘性事件**：支持 `postSticky`；`onBusEvent` 标记了 `sticky = true`，面板注册时会收到 sticky 事件，再按类型分发给已注册的 handler。`onMount()` 在注册前执行，保证视图初始化完成后才回调。
- **事件类型**：优先用不可变对象/record；按类型过滤，父类型 handler 可以接收子类型事件。

---

## 5. 影响面与迁移

| 位置 | 变化 |
| :--- | :--- |
| 新增 `JEventPanel` | 所有视图/容器的基类；`SwingNext.panel` 默认使用 |
| `PanelBuilder` | `build()` 返回 `JEventPanel`；调用方赋给 `JPanel` 仍兼容 |
| `SwingNext.panel` | 不变；自动生成 `JEventPanel` |
| `JImageViewer` | 改为继承 `JEventPanel`；`dispose` 改为 `onDispose` 钩子 |
| `Events` | 补充 sticky 相关方法 |
| 测试 | 新增 `JEventPanelTest` 8 个用例；`PanelBuilderTest` 增加类型断言 |
| Demo | 新增 `EventBusDemo`，两个面板互相通信 |

---

## 6. 里程碑

| 阶段 | 内容 | 验收 |
| :--- | :--- | :--- |
| **E0** ✅ | `JEventPanel` + `Events` 扩展 | 挂载/卸载/重复挂载测试通过 |
| **E1** ✅ | `PanelBuilder` / `JImageViewer` 接入 | 现有测试不回归；查看器仍是 JPanel |
| **E2** ✅ | `EventBusDemo` + 文档 | 两个面板通过事件通信 |
| **E3（可选）** | 事件作用域、异步 handler、事件调试面板 | 按反馈 |

---

## 7. 风险

| 风险 | 影响 | 对策 |
| :--- | :--- | :--- |
| 全局 EventBus | 多窗口/多文档互相收事件 | 先全局；后续按窗口加 scope |
| 面板未 removeNotify 导致泄漏 | EventBus 持有强引用 | `dispose` 兜底；框架窗口关闭时遍历 dispose |
| 所有面板都注册 | 事件分发到更多对象 | `onBusEvent` 无 handler 时快速返回；后续可懒注册 |
| handler 异常 | 影响其他 handler | 每个 handler 独立 try/catch |
| 事件在后台线程排队后面板已卸载 | 更新已卸载视图 | dispatch 前检查 `registered/disposed` |
| 原生 `@Subscribe` 误用 | 后台线程更新 UI | 文档推荐 `on(...)`，不暴露原生订阅示例 |

---

## 8. 已确认决策

| 决策 | 结果 |
| :--- | :--- |
| 基类名称 | **`JEventPanel`** |
| 生命周期 | **`addNotify` 注册 / `removeNotify` 反注册 + `dispose` 兜底** |
| 订阅 API | **`on(Class<T>, Consumer<T>)`，handler 保证在 EDT** |
| 面板默认 | **`SwingNext.panel` 默认返回 `JEventPanel`** |
| 作用域 | **全局单例 EventBus** |
| 粘性事件 | `onBusEvent` 使用 `sticky = true`，挂载时补发 |

## 9. 实现进度

- `JEventPanel`：构造器、`on/off`、`post/postSticky`、`getSticky/removeSticky`、
  `addNotify/removeNotify`、`dispose`、`onMount/onUnmount/onDispose` 全部落地。
- `PanelBuilder` 改为构建 `JEventPanel`；`SwingNext.panel(...)` 自动获得事件生命周期。
- `JImageViewer` 改为继承 `JEventPanel`；资源清理迁移到 `onDispose()`。
- `Events` 增加 sticky 事件 API。
- `EventBusDemo` 演示两个 `JEventPanel` 的跨组件通信；截图见 `docs/images/eventbus.png`。
- 新增 8 个 `JEventPanelTest` 用例；叠加多选 ComboBox 24 个，当前总计 **73 个测试全部通过**。
- `./gradlew clean build` 通过。

运行演示：

```bash
./gradlew :swingnext-demo:eventBus
```

## 10. 后续

- 事件作用域（按窗口/视图隔离）。
- 异步 handler / 事件优先级。
- 窗口关闭时自动遍历内容树 `dispose`。
- 事件调试面板/日志。
