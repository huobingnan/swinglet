package buddha.swingnext.util;

import javax.swing.SwingUtilities;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Swing EDT 调度工具。
 *
 * <p>独立于 {@code SwingNext} 门面，避免 builder 反向依赖根包。</p>
 */
public final class Edt {

    private Edt() {
    }

    /**
     * 在 EDT 上异步执行任务；如果当前已经是 EDT，则直接执行。
     *
     * @param task 任务
     */
    public static void run(Runnable task) {
        Objects.requireNonNull(task, "task");
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    /**
     * 在 EDT 上同步执行任务并返回结果；如果当前已经是 EDT，则直接执行。
     *
     * @param task 任务
     * @param <T>  结果类型
     * @return 任务结果
     */
    public static <T> T call(Callable<T> task) {
        Objects.requireNonNull(task, "task");
        if (SwingUtilities.isEventDispatchThread()) {
            try {
                return task.call();
            } catch (Exception ex) {
                throw new IllegalStateException("EDT task failed", ex);
            }
        }

        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Exception> failure = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    result.set(task.call());
                } catch (Exception ex) {
                    failure.set(ex);
                }
            });
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for EDT", ex);
        } catch (InvocationTargetException ex) {
            throw new IllegalStateException("EDT task failed", ex.getCause());
        }

        if (failure.get() != null) {
            throw new IllegalStateException("EDT task failed", failure.get());
        }
        return result.get();
    }
}
