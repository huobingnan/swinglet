package buddha.swinglet.util;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * 后台任务：在后台线程执行耗时工作，并把结果与状态回送到 EDT。
 *
 * <p>所有回调（{@code onSuccess} / {@code onError} / {@code onCancel} /
 * {@code onFinally} / {@code onProgress}）都在 EDT 上执行，因此可以直接在里面
 * 更新界面。任务体运行在工作线程上，若要在执行途中更新界面，请用
 * {@link #progress(String)} 或 {@link #ui(Runnable)} 显式回切 EDT。</p>
 *
 * <p>通常通过 {@code Swinglet.background(...)} 创建：</p>
 *
 * <pre>{@code
 * Swinglet.background(() -> repository.loadUsers())
 *         .onSuccess(users -> table.setModel(toModel(users)))
 *         .onError(ex -> Swinglet.errorDialog(ex).showAndWait())
 *         .onFinally(() -> Swinglet.loading().close())
 *         .start();
 * }</pre>
 *
 * <p>需要进度或取消感知时使用带上下文的任务体：</p>
 *
 * <pre>{@code
 * Swinglet.background(ctx -> {
 *             for (File file : files) {
 *                 process(file);
 *                 ctx.progress("已处理 " + file.getName());
 *             }
 *             return files.size();
 *         })
 *         .onProgress(progress -> status.setText(progress.message()))
 *         .onSuccess(count -> status.setText("完成 " + count + " 项"))
 *         .start();
 * }</pre>
 *
 * <p>上下文刻意不携带结果类型，因此任务体的结果类型可以由返回值直接推断，
 * 链式调用上的 {@code onSuccess} 也能拿到正确的类型。</p>
 *
 * <p>未设置 {@code onError} 时，失败会被静默忽略：异常只保留在 {@link #future()} 中，
 * 不会弹窗，也不会在 EDT 上重新抛出。</p>
 */
public final class BackgroundTask<T> {

    private static final AtomicInteger THREAD_SEQUENCE = new AtomicInteger();
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "swinglet-bg-" + THREAD_SEQUENCE.incrementAndGet());
        thread.setDaemon(true);
        return thread;
    });

    /**
     * 进度载荷：文本 + 可选百分比。
     *
     * @param message 进度文本
     * @param percent 百分比，取值 0–100；{@code -1} 表示未知
     */
    public record Progress(String message, int percent) {

        /**
         * 只带文本的进度。
         *
         * @param message 进度文本
         */
        public Progress(String message) {
            this(message, -1);
        }

        /**
         * 是否带百分比。
         *
         * @return true 表示百分比已知
         */
        public boolean hasPercent() {
            return percent >= 0;
        }
    }

    /**
     * 任务上下文：任务体用来发布进度、查询取消状态、回切 EDT。
     *
     * <p>刻意不携带结果类型 —— 这样任务体的结果类型可以由返回值直接推断，
     * 无需在链式调用上额外声明类型。</p>
     */
    public interface Context {

        /**
         * 发布一条进度文本，{@code onProgress} 会在 EDT 上收到它。
         *
         * @param message 进度文本
         */
        void progress(String message);

        /**
         * 发布一条带百分比的进度，{@code onProgress} 会在 EDT 上收到它。
         *
         * @param message 进度文本
         * @param percent 百分比，取值 0–100
         */
        void progress(String message, int percent);

        /**
         * 把一段更新切到 EDT 执行，用于任务执行途中的即时反馈。
         *
         * @param action 更新动作
         */
        void ui(Runnable action);

        /**
         * 任务是否已被取消。
         *
         * @return true 表示已取消
         */
        boolean isCancelled();

        /**
         * 任务是否已经结束（成功、失败或取消）。
         *
         * @return true 表示已结束
         */
        boolean isDone();
    }

    /**
     * 需要访问任务能力的任务体：进度发布、取消感知、EDT 回切。
     *
     * @param <T> 结果类型
     */
    @FunctionalInterface
    public interface Work<T> {

        /**
         * 执行任务体。
         *
         * @param context 当前任务的上下文，用于发布进度与回切 EDT
         * @return 任务结果
         * @throws Exception 任务失败时抛出
         */
        T run(Context context) throws Exception;
    }

    /**
     * 内部工作体：接收任务实例，允许抛检查异常。
     *
     * @param <T> 结果类型
     */
    @FunctionalInterface
    private interface Body<T> {
        T apply(Context context) throws Exception;
    }

    private final CompletableFuture<T> future = new CompletableFuture<>();
    private final Body<T> body;
    private final Context context = new Context() {

        @Override
        public void progress(String message) {
            BackgroundTask.this.progress(message);
        }

        @Override
        public void progress(String message, int percent) {
            BackgroundTask.this.progress(message, percent);
        }

        @Override
        public void ui(Runnable action) {
            BackgroundTask.this.ui(action);
        }

        @Override
        public boolean isCancelled() {
            return BackgroundTask.this.isCancelled();
        }

        @Override
        public boolean isDone() {
            return BackgroundTask.this.isDone();
        }
    };
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final AtomicReference<Thread> worker = new AtomicReference<>();

    private volatile Consumer<T> onSuccess;
    private volatile Consumer<Throwable> onError;
    private volatile Runnable onCancel;
    private volatile Runnable onFinally;
    private volatile Consumer<Progress> onProgress;
    private volatile String name;

    private BackgroundTask(Body<T> body) {
        this.body = Objects.requireNonNull(body, "body");
        future.whenComplete((value, error) -> Edt.run(() -> dispatch(value, error)));
    }

    /**
     * 创建无上下文的后台任务。
     *
     * <p>通常通过 {@code Swinglet.background(...)} 创建。</p>
     *
     * @param work 工作体
     * @param <T>  结果类型
     * @return 任务句柄
     */
    public static <T> BackgroundTask<T> create(Callable<T> work) {
        Objects.requireNonNull(work, "work");
        return new BackgroundTask<>(task -> work.call());
    }

    /**
     * 创建带上下文的后台任务，任务体可以发布进度与回切 EDT。
     *
     * <p>通常通过 {@code Swinglet.background(...)} 创建。</p>
     *
     * @param work 工作体
     * @param <T>  结果类型
     * @return 任务句柄
     */
    public static <T> BackgroundTask<T> create(Work<T> work) {
        Objects.requireNonNull(work, "work");
        return new BackgroundTask<>(context -> work.run(context));
    }

    /**
     * 创建无返回值的后台任务。
     *
     * <p>通常通过 {@code Swinglet.background(...)} 创建。</p>
     *
     * @param work 工作体
     * @return 任务句柄
     */
    public static BackgroundTask<Void> create(Runnable work) {
        Objects.requireNonNull(work, "work");
        return new BackgroundTask<>(task -> {
            work.run();
            return null;
        });
    }

    // ------------------------------------------------------------------
    // 回调配置
    // ------------------------------------------------------------------

    /**
     * 成功回调，在 EDT 上执行。
     *
     * @param action 回调
     * @return {@code this}
     */
    public BackgroundTask<T> onSuccess(Consumer<T> action) {
        this.onSuccess = action;
        return this;
    }

    /**
     * 失败回调，在 EDT 上执行，收到的是原始异常而不是包装异常。
     *
     * <p>不设置该回调时，失败会被静默忽略。</p>
     *
     * @param action 回调
     * @return {@code this}
     */
    public BackgroundTask<T> onError(Consumer<Throwable> action) {
        this.onError = action;
        return this;
    }

    /**
     * 取消回调，在 EDT 上执行；取消不会触发 {@code onError}。
     *
     * @param action 回调
     * @return {@code this}
     */
    public BackgroundTask<T> onCancel(Runnable action) {
        this.onCancel = action;
        return this;
    }

    /**
     * 终态回调，在 EDT 上执行；成功、失败、取消之后都会执行，且只执行一次。
     *
     * @param action 回调
     * @return {@code this}
     */
    public BackgroundTask<T> onFinally(Runnable action) {
        this.onFinally = action;
        return this;
    }

    /**
     * 进度回调，在 EDT 上执行；进度先于终态回调到达。
     *
     * @param action 回调
     * @return {@code this}
     */
    public BackgroundTask<T> onProgress(Consumer<Progress> action) {
        this.onProgress = action;
        return this;
    }

    /**
     * 设置线程名后缀，便于在线程转储中识别任务。
     *
     * @param name 名称，null 表示使用默认名
     * @return {@code this}
     */
    public BackgroundTask<T> name(String name) {
        this.name = name;
        return this;
    }

    // ------------------------------------------------------------------
    // 任务能力
    // ------------------------------------------------------------------

    /**
     * 发布一条进度文本，{@code onProgress} 会在 EDT 上收到它。
     *
     * @param message 进度文本
     */
    /**
     * 发布一条进度文本，{@code onProgress} 会在 EDT 上收到它。
     *
     * @param message 进度文本
     */
    public void progress(String message) {
        progress(message, -1);
    }

    /**
     * 发布一条带百分比的进度，{@code onProgress} 会在 EDT 上收到它。
     *
     * @param message 进度文本
     * @param percent 百分比，取值 0–100
     */
    public void progress(String message, int percent) {
        if (message == null) {
            return;
        }
        Progress payload = new Progress(message, percent);
        Edt.run(() -> {
            Consumer<Progress> action = onProgress;
            if (action != null) {
                action.accept(payload);
            }
        });
    }

    /**
     * 把一段更新切到 EDT 执行，用于任务执行途中的即时反馈。
     *
     * @param action 更新动作
     */
    public void ui(Runnable action) {
        if (action == null) {
            return;
        }
        Edt.run(action);
    }

    /**
     * 任务是否已被取消。
     *
     * @return true 表示已取消
     */
    public boolean isCancelled() {
        return cancelled.get();
    }

    /**
     * 任务是否已经结束（成功、失败或取消）。
     *
     * @return true 表示已结束
     */
    public boolean isDone() {
        return future.isDone();
    }

    // ------------------------------------------------------------------
    // 生命周期
    // ------------------------------------------------------------------

    /**
     * 启动任务。工作体在后台线程执行；重复调用只有第一次生效。
     */
    public void start() {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        EXECUTOR.execute(() -> run());
    }

    /**
     * 取消任务：中断工作线程并把任务置为取消态。
     *
     * <p>取消会触发 {@code onCancel} 与 {@code onFinally}，不会触发 {@code onError}。</p>
     *
     * @return true 表示本次调用取消了任务
     */
    public boolean cancel() {
        if (future.isDone()) {
            return false;
        }
        if (!cancelled.compareAndSet(false, true)) {
            return false;
        }
        Thread thread = worker.get();
        if (thread != null) {
            thread.interrupt();
        }
        future.cancel(false);
        return true;
    }

    /**
     * 任务结果。任务未结束前该 future 尚未完成；失败时以原始异常异常完成。
     *
     * @return 完成信号
     */
    public CompletableFuture<T> future() {
        return future;
    }

    // ------------------------------------------------------------------
    // 内部
    // ------------------------------------------------------------------

    private void run() {
        Thread thread = Thread.currentThread();
        worker.set(thread);
        applyThreadName(thread);
        if (cancelled.get()) {
            future.cancel(false);
            return;
        }
        T value;
        try {
            value = body.apply(context);
        } catch (Throwable ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            if (cancelled.get()) {
                // 取消优先于失败：被中断抛出的异常不应变成失败结果
                future.cancel(false);
                return;
            }
            if (!future.isDone()) {
                future.completeExceptionally(ex);
            }
            return;
        }
        if (cancelled.get()) {
            future.cancel(false);
        } else {
            future.complete(value);
        }
    }

    private void applyThreadName(Thread thread) {
        String suffix = name;
        if (suffix == null || suffix.isBlank()) {
            return;
        }
        String current = thread.getName();
        int separator = current.lastIndexOf('-');
        String base = separator > 0 ? current.substring(0, separator) : current;
        thread.setName(base + "-" + suffix);
    }

    private void dispatch(T value, Throwable error) {
        try {
            if (error == null) {
                Consumer<T> action = onSuccess;
                if (action != null) {
                    action.accept(value);
                }
            } else if (isCancellation(error)) {
                Runnable action = onCancel;
                if (action != null) {
                    action.run();
                }
            } else {
                Consumer<Throwable> action = onError;
                if (action != null) {
                    action.accept(unwrap(error));
                }
                // 未设置 onError 时静默忽略，异常只保留在 future 中
            }
        } finally {
            Runnable action = onFinally;
            if (action != null) {
                action.run();
            }
        }
    }

    private static boolean isCancellation(Throwable error) {
        return error instanceof CancellationException;
    }

    private static Throwable unwrap(Throwable error) {
        if (error instanceof CompletionException || error instanceof ExecutionException) {
            Throwable cause = error.getCause();
            if (cause != null) {
                return cause;
            }
        }
        return error;
    }
}
