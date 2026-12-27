package buddha.swinglet;

import buddha.swinglet.util.BackgroundTask;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingletBackgroundTaskTest {

    private static final long TIMEOUT_SECONDS = 5;

    @Test
    void callableFactoryDeliversResultOnEdt() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Object> received = new AtomicReference<>();
        AtomicBoolean onEdt = new AtomicBoolean();

        BackgroundTask<String> task = Swinglet.background(() -> "value");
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
    void runnableFactoryRunsWithoutResult() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean executed = new AtomicBoolean();

        BackgroundTask<Void> task = Swinglet.background(() -> executed.set(true));
        task.onFinally(latch::countDown);
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertTrue(executed.get());
    }

    @Test
    void workFactoryExposesContext() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean onEdt = new AtomicBoolean();

        BackgroundTask<String> task = Swinglet.background(ctx -> {
            ctx.progress("进行中");
            ctx.ui(() -> onEdt.set(SwingUtilities.isEventDispatchThread()));
            return "done";
        });
        task.onSuccess(value -> latch.countDown());
        task.start();

        assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        assertTrue(onEdt.get());
    }
}
