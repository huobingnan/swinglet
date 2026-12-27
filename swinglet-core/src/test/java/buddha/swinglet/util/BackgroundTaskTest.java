package buddha.swinglet.util;

import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackgroundTaskTest {

    private static final long TIMEOUT_SECONDS = 5;

    @Test
    void successCallbackRunsOnEdtWithValue() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Object> received = new AtomicReference<>();
        AtomicBoolean onEdt = new AtomicBoolean();

        BackgroundTask<String> task = BackgroundTask.create(() -> "value");
        task.onSuccess(value -> {
            received.set(value);
            onEdt.set(SwingUtilities.isEventDispatchThread());
            latch.countDown();
        });
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertEquals("value", received.get());
        assertTrue(onEdt.get());
    }

    @Test
    void errorCallbackReceivesRawCause() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> received = new AtomicReference<>();
        AtomicBoolean onEdt = new AtomicBoolean();

        BackgroundTask<String> task = BackgroundTask.create(() -> {
            throw new IllegalStateException("boom");
        });
        task.onError(error -> {
            received.set(error);
            onEdt.set(SwingUtilities.isEventDispatchThread());
            latch.countDown();
        });
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertInstanceOf(IllegalStateException.class, received.get());
        assertEquals("boom", received.get().getMessage());
        assertTrue(onEdt.get());
    }

    @Test
    void unhandledErrorIsSilent() throws Exception {
        AtomicReference<Throwable> reported = new AtomicReference<>();
        Thread.UncaughtExceptionHandler original = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> reported.set(error));
        try {
            BackgroundTask<String> task = BackgroundTask.create(() -> {
                throw new IllegalStateException("boom");
            });
            task.start();

            Throwable cause = task.future().handle((value, error) -> error).join();
            assertInstanceOf(IllegalStateException.class, cause);

            Thread.sleep(200);
            assertNull(reported.get(), "未设置 onError 时不应向未捕获异常处理器上报");
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(original);
        }
    }

    @Test
    void finallyRunsAfterSuccess() throws Exception {
        List<String> order = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create(() -> "value");
        task.onSuccess(value -> order.add("success"))
                .onFinally(() -> {
                    order.add("finally");
                    latch.countDown();
                });
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertEquals(List.of("success", "finally"), order);
    }

    @Test
    void finallyRunsAfterError() throws Exception {
        List<String> order = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create(() -> {
            throw new IllegalStateException("boom");
        });
        task.onError(error -> order.add("error"))
                .onFinally(() -> {
                    order.add("finally");
                    latch.countDown();
                });
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertEquals(List.of("error", "finally"), order);
    }

    @Test
    void finallyRunsAfterCancel() throws Exception {
        List<String> order = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create((BackgroundTask.Work<String>) ctx -> {
            while (!ctx.isCancelled()) {
                Thread.sleep(10);
            }
            return "never";
        });
        task.onCancel(() -> order.add("cancel"))
                .onFinally(() -> {
                    order.add("finally");
                    latch.countDown();
                });
        task.start();

        Thread.sleep(50);
        assertTrue(task.cancel());

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertEquals(List.of("cancel", "finally"), order);
    }

    @Test
    void cancelTriggersOnCancelAndNotOnError() throws Exception {
        CountDownLatch running = new CountDownLatch(1);
        CountDownLatch cancelled = new CountDownLatch(1);
        AtomicBoolean errorCalled = new AtomicBoolean();

        BackgroundTask<String> task = BackgroundTask.create((BackgroundTask.Work<String>) ctx -> {
            running.countDown();
            while (!ctx.isCancelled()) {
                Thread.sleep(10);
            }
            throw new IllegalStateException("interrupted");
        });
        task.onCancel(cancelled::countDown)
                .onError(error -> errorCalled.set(true));

        task.start();
        assertTrue(running.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertTrue(task.cancel());

        assertTrue(cancelled.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        Thread.sleep(200);
        assertFalse(errorCalled.get(), "取消不应触发 onError");
        assertTrue(task.future().isCancelled());
        assertTrue(task.isCancelled());
    }

    @Test
    void cancelBeforeStartPreventsExecution() throws Exception {
        AtomicBoolean executed = new AtomicBoolean();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create(() -> {
            executed.set(true);
            return "value";
        });
        task.onFinally(latch::countDown);

        assertTrue(task.cancel());
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertFalse(executed.get());
        assertTrue(task.future().isCancelled());
    }

    @Test
    void progressIsDeliveredOnEdtInOrder() throws Exception {
        List<String> events = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create((BackgroundTask.Work<String>) ctx -> {
            ctx.progress("一");
            ctx.progress("二", 50);
            return "done";
        });
        task.onProgress(progress -> {
            assertTrue(SwingUtilities.isEventDispatchThread());
            events.add(progress.message());
        }).onSuccess(value -> {
            events.add(value);
            latch.countDown();
        });
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertEquals(List.of("一", "二", "done"), events);
    }

    @Test
    void progressCarriesPercent() throws Exception {
        AtomicReference<BackgroundTask.Progress> received = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create((BackgroundTask.Work<String>) ctx -> {
            ctx.progress("处理中", 42);
            return "done";
        });
        task.onProgress(progress -> {
            received.set(progress);
            latch.countDown();
        });
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertEquals("处理中", received.get().message());
        assertEquals(42, received.get().percent());
        assertTrue(received.get().hasPercent());
        assertFalse(new BackgroundTask.Progress("未知").hasPercent());
    }

    @Test
    void uiHopsToEdt() throws Exception {
        AtomicBoolean onEdt = new AtomicBoolean();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create((BackgroundTask.Work<String>) ctx -> {
            ctx.ui(() -> {
                onEdt.set(SwingUtilities.isEventDispatchThread());
                latch.countDown();
            });
            return "done";
        });
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertTrue(onEdt.get());
    }

    @Test
    void startIsIdempotent() throws Exception {
        AtomicInteger executions = new AtomicInteger();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create(() -> {
            executions.incrementAndGet();
            return "value";
        });
        task.onSuccess(value -> latch.countDown());

        task.start();
        task.start();
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        Thread.sleep(200);
        assertEquals(1, executions.get());
    }

    @Test
    void threadNameUsesConfiguredName() throws Exception {
        AtomicReference<String> threadName = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create(() -> {
            threadName.set(Thread.currentThread().getName());
            return "value";
        });
        task.name("加载用户").onSuccess(value -> latch.countDown());
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertTrue(threadName.get().startsWith("swinglet-bg-"), threadName.get());
        assertTrue(threadName.get().endsWith("加载用户"), threadName.get());
    }

    @Test
    void progressBeforeStartIsSafe() {
        BackgroundTask<String> task = BackgroundTask.create(() -> "value");

        assertDoesNotThrowNoException(() -> task.progress("提前发布"));
        assertDoesNotThrowNoException(() -> task.ui(() -> {
        }));
    }

    @Test
    void workVariantReceivesTaskContext() throws Exception {
        AtomicReference<BackgroundTask.Context> context = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        BackgroundTask<String> task = BackgroundTask.create((BackgroundTask.Work<String>) ctx -> {
            context.set(ctx);
            return "value";
        });
        task.onSuccess(value -> latch.countDown());
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertNotNull(context.get());
        assertFalse(context.get().isCancelled());
        assertTrue(context.get().isDone());
    }

    @Test
    void workVariantInfersResultTypeFromBody() {
        // 静态类型探针：链式调用没有目标类型，结果类型必须由任务体返回值推断
        BackgroundTask.create(ctx -> {
            ctx.progress("准备中");
            return "共 3 项";
        }).onSuccess(result -> assertEquals(3, result.length()));
    }

    @Test
    void futureIsExposedAndCompletesWithValue() throws Exception {
        BackgroundTask<String> task = BackgroundTask.create(() -> "value");
        task.start();

        assertEquals("value", task.future().get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertTrue(task.isDone());
    }

    private static void assertDoesNotThrowNoException(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            throw new AssertionError("不应抛出异常", ex);
        }
    }
}
