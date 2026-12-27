# BackgroundTask 后台任务与 EDT 回切规划与实现

> 状态：**P0 已落地（2026-12-27）**。
>
> 目标：新增统一的后台任务抽象 —— 在后台线程执行耗时工作，把成功、失败、取消、
> 进度等回调**自动送到 EDT**，让业务代码更新 UI 时不需要手写
> `SwingUtilities.invokeLater`。

---

## 1. 职责划分

```text
Swinglet.background(work)            swinglet-all 门面：三个重载（Callable / Work / Runnable）
        │
        ▼
BackgroundTask<T>                    swinglet-core/util：任务句柄 + EDT 回调派发
        │
        ├── 任务体 ──► 共享线程池（swinglet-bg-N，守护线程）
        │                    │
        │                    ├─ 成功 ─┐
        │                    ├─ 失败 ─┤
        │                    └─ 取消 ─┘
        │                             │
        │                    CompletableFuture<T>
        │                             │
        │                    Edt.run(...)  ← 一次 EDT 跳转
        │                             │
        └── onSuccess / onError / onCancel / onFinally / onProgress（均在 EDT）
```

- `BackgroundTask` 属于 `util`（基础设施），**不 import `component` / `builder` / `Swinglet`**。
- 门面方法只加到 `swinglet-all` 的 `Swinglet`。
- 不改动任何现有组件（`ImageLoader` / `JAudioPlayer` / `ThumbnailStrip` / `ProcessLogPump`）。

---

## 2. 数据流

1. `Swinglet.background(work)` 只**创建**任务，不启动 —— 允许先把回调挂好再 `start()`。
2. `start()` 把任务体提交到共享线程池；工作线程名 `swinglet-bg-<序号>`（可 `name(...)` 加后缀）。
3. 工作线程执行任务体：成功 `future.complete(value)`，失败 `future.completeExceptionally(cause)`，
   取消 `future.cancel(false)`。
4. `future.whenComplete(...)` 在完成线程上触发 → `Edt.run(...)` 派发到 EDT →
   **一次** EDT 跳转内依次执行 `onSuccess`/`onError`/`onCancel` 与 `onFinally`。
5. `ctx.progress(...)` 同样经 `Edt.run` 派发，与终态回调共享同一条 EDT 队列 →
   **顺序保证**（进度先于终态到达）。

---

## 3. 公共 API

### 3.1 `util/BackgroundTask.java`

```java
public final class BackgroundTask<T> {

    /** 进度载荷：文本 + 可选百分比（percent 为 0–100，-1 表示未知）。 */
    public record Progress(String message, int percent) {
        public Progress(String message);
        public boolean hasPercent();
    }

    /** 任务上下文：进度发布、取消感知、EDT 回切。刻意不携带结果类型。 */
    public interface Context {
        void progress(String message);
        void progress(String message, int percent);
        void ui(Runnable action);
        boolean isCancelled();
        boolean isDone();
    }

    /** 需要访问任务能力的任务体。 */
    @FunctionalInterface
    public interface Work<T> {
        T run(Context context) throws Exception;
    }

    // ---- 入口 ----
    public static <T> BackgroundTask<T> create(Callable<T> work);
    public static <T> BackgroundTask<T> create(Work<T> work);
    public static BackgroundTask<Void> create(Runnable work);

    // ---- 回调配置（建议在 start() 之前设置）----
    public BackgroundTask<T> onSuccess(Consumer<T> action);
    public BackgroundTask<T> onError(Consumer<Throwable> action);
    public BackgroundTask<T> onCancel(Runnable action);
    public BackgroundTask<T> onFinally(Runnable action);
    public BackgroundTask<T> onProgress(Consumer<Progress> action);
    public BackgroundTask<T> name(String name);

    // ---- 任务能力（任务体内或任意线程均可调用）----
    public void progress(String message);
    public void progress(String message, int percent);
    public void ui(Runnable action);
    public boolean isCancelled();
    public boolean isDone();

    // ---- 生命周期 ----
    public void start();                 // 终态操作，重复调用只生效一次
    public boolean cancel();
    public CompletableFuture<T> future();
}
```

### 3.2 `Swinglet` 门面（swinglet-all）

```java
public static <T> BackgroundTask<T> background(Callable<T> work);
public static <T> BackgroundTask<T> background(BackgroundTask.Work<T> work);
public static BackgroundTask<Void> background(Runnable work);
```

### 3.3 用法

```java
// 简单任务
Swinglet.background(() -> repository.loadUsers())
        .onSuccess(users -> table.setModel(toModel(users)))   // EDT
        .onError(ex -> Swinglet.errorDialog(ex).showAndWait()) // EDT
        .onFinally(() -> Swinglet.loading().close())            // EDT
        .start();

// 需要进度 / 中途回切 EDT
Swinglet.background(ctx -> {
            for (File f : files) {
                process(f);
                ctx.progress("已处理 " + f.getName(), percentOf(f));
                ctx.ui(() -> detailLabel.setText(f.getName()));  // 立即回 EDT
            }
            return count;
        })
        .onProgress(p -> {
            status.setText(p.message());
            if (p.hasPercent()) {
                bar.setValue(p.percent());
            }
        })
        .onSuccess(count -> status.setText("完成 " + count + " 项"))
        .start();

// 组合 / 等待
BackgroundTask<List<User>> task = Swinglet.background(() -> repository.loadUsers());
task.onSuccess(users -> table.setModel(toModel(users))).start();
List<User> users = task.future().get(5, TimeUnit.SECONDS);
```

---

## 4. 关键设计决策

### 4.1 上下文不携带结果类型

`Work<T>` 的参数类型是**非泛型**的 `BackgroundTask.Context`，而不是 `BackgroundTask<T>`。

原因：Java 的类型推断无法从隐式 lambda 的**返回值**推断类的类型参数；当 lambda
带参数且参数类型里出现 `T` 时，推断会形成循环并退化为 `Object`。用非泛型上下文
打破循环后，结果类型可以直接由任务体返回值推断，链式调用上的 `onSuccess` 也能
拿到正确类型：

```java
// 推断成功：result 是 String
Swinglet.background(ctx -> { ctx.progress("…"); return "共 3 项"; })
        .onSuccess(result -> result.length());   // 编译通过
```

> 对照：若上下文写成 `BackgroundTask<T>`，同样的链式调用里 `result` 会被推断为
> `Object`，`result.length()` 无法编译。

### 4.2 重载消歧

三个入口重载按**参数个数**天然不冲突：

| 写法 | 选中重载 | 原因 |
| :--- | :--- | :--- |
| `background(() -> repo.load())` | `Callable<T>` | 0 参 + 值兼容；`Callable` 比 `Runnable` 更具体 |
| `background(() -> { save(); })` | `Runnable` | 0 参 + void 兼容，`Callable` 不适用 |
| `background(ctx -> { … })` | `Work<T>` | 1 参，仅 `Work` 适用 |

### 4.3 EDT 调度

- 所有回调经 `util/Edt.run(...)` 派发（EDT 上则内联执行，非 EDT 则 `invokeLater`）。
- 终态只做**一次** EDT 跳转：`onSuccess`/`onError`/`onCancel` 与 `onFinally` 在同一个
  Runnable 内按序执行 —— 保证 `onFinally` 一定在终态回调之后，且只发生一次。
- `ctx.progress(...)` 每次单独一次 EDT 跳转；因与终态回调同队列（同一工作线程投递），
  **进度一定先于终态到达**。

### 4.4 错误语义

- 工作体抛出的异常**原样**进入 `future`（已剥离 `ExecutionException`/`CompletionException` 包装）。
- 设置了 `onError` → 回调收到**原始 cause**（不是包装异常）。
- **未设置 `onError`** → 静默：不弹窗、不在 EDT 重抛、不上报；异常仅保留在 `future()` 中。
- `onSuccess` 自身抛出的异常不被吞掉：在 EDT 上自然冒泡到 AWT 未捕获异常处理器
  （可被 `ErrorHandler` 捕获）；`onFinally` 仍然执行。

### 4.5 取消

- `cancel()`：置取消标志 → 中断工作线程 → `future.cancel(false)`；任务已结束时返回 `false`。
- 触发 `onCancel` + `onFinally`；**不触发** `onError`。
- 工作线程因中断抛出的 `InterruptedException` 不会把任务变成「失败」：取消状态优先。

### 4.6 线程池

- `BackgroundTask` 内部持有一个共享 `Executors.newCachedThreadPool`，线程为**守护线程**，
  名 `swinglet-bg-<序号>`；`name("加载用户")` 后缀为 `swinglet-bg-<序号>-加载用户`。
- 与 `ThumbnailStrip` 的 `swinglet-thumbnails` 命名风格一致。

### 4.7 其他约定

- `start()` 幂等：重复调用只有第一次生效（`AtomicBoolean` CAS）。
- 回调字段声明为 `volatile`，允许在 `start()` 之后追加设置（虽然推荐 start 前配置）。
- `progress(...)` 在 `start()` 之前调用是安全的空操作（不抛异常）。

---

## 5. 测试与截图

- `BackgroundTaskTest`（17 个用例）：
  - 成功/失败回调在 EDT 上执行；失败回调收到原始 cause。
  - 未设 `onError` 时静默：不向未捕获异常处理器上报，异常保留在 `future` 中。
  - `onFinally` 在成功、失败、取消三种终态后各执行一次且顺序正确。
  - 取消触发 `onCancel` 且不触发 `onError`；`cancel()` 早于 `start()` 时任务不执行。
  - 进度在 EDT 上按序到达，且先于终态回调。
  - `ctx.ui(...)` 回切 EDT；`start()` 幂等；`name(...)` 生效。
  - 静态类型探针：链式调用能推断出任务体的结果类型。
- `SwingletBackgroundTaskTest`（swinglet-all，3 个用例）：门面三个重载的委托与 EDT 回调。

```bash
./gradlew :swinglet-demo:backgroundTaskSnapshot   # build/background-task.png
./gradlew :swinglet-demo:backgroundTaskDemo       # 交互 demo
```

截图产物：`docs/images/background-task.png`。

---

## 6. 边界与失败模式

| 场景 | 行为 |
| :--- | :--- |
| 工作体抛异常 | 原样进入 `future`；设了 `onError` 则回调原始 cause，否则静默 |
| `onError` 未设置 | 静默忽略，不弹窗、不上报（**容易遗漏问题**，需要自行设置回调或检查 `future()`） |
| 工作体被取消 | `onCancel` + `onFinally`，不触发 `onError` |
| `onSuccess` 自身抛异常 | 不被吞掉，在 EDT 冒泡到 AWT 未捕获异常处理器；`onFinally` 仍然执行 |
| 未调用 `start()` | 任务不执行，无任何副作用（`start()` 是必选的终态调用） |
| `start()` 重复调用 | 只有第一次生效 |
| `progress()` 在 start 前调用 | 空操作，不抛异常 |
| EDT 队列积压 | 每次进度一次 `invokeLater`；本版本不做节流/合并 |
| 线程池 | 缓存池无上界；短任务场景合适，长时间阻塞需自行控制并发 |
| 任务体里直接改 UI | 仍在工作线程上执行，**不会**自动切线程 —— 必须用 `ctx.ui(...)` |
| `cancel()` 早于 `start()` | 任务置为已取消，`start()` 后工作体不会执行，`future` 为取消态 |
| 关闭对话框/窗口时任务仍在跑 | 任务不随 UI 生命周期自动取消，需调用方自行 `cancel()` |

---

## 7. 已知限制

- 进度载荷固定为「文本 + 百分比」，不支持自定义进度类型。
- 回调配置约定在 `start()` 之前完成（实现上用 `volatile` 允许事后追加，但不作为契约）。
- 不提供「任务随组件生命周期自动取消」的绑定机制。
- 不提供进度节流 / 合并，长任务高频进度仍会逐条进入 EDT 队列。
- 不引入新的第三方依赖；仅用 JDK（`CompletableFuture`、`ExecutorService`、`AtomicXxx`）
  与现有 `util.Edt`。
