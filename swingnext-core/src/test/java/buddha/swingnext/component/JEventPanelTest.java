package buddha.swingnext.component;

import buddha.swingnext.event.Events;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JEventPanelTest {

    public interface Tagged {
    }

    public record MessageEvent(String text) implements Tagged {
    }

    @Test
    void registrationFollowsAddRemoveNotify() {
        JEventPanel panel = new JEventPanel();
        try {
            assertFalse(panel.isRegistered());

            panel.addNotify();
            assertTrue(panel.isRegistered());

            panel.removeNotify();
            assertFalse(panel.isRegistered());

            panel.addNotify();
            assertTrue(panel.isRegistered());

            panel.removeNotify();
            assertFalse(panel.isRegistered());
        } finally {
            panel.dispose();
        }
    }

    @Test
    void handlerRunsOnEdt() throws Exception {
        JEventPanel panel = new JEventPanel();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean onEdt = new AtomicBoolean();
        AtomicReference<String> text = new AtomicReference<>();
        try {
            panel.on(MessageEvent.class, event -> {
                onEdt.set(SwingUtilities.isEventDispatchThread());
                text.set(event.text());
                latch.countDown();
            });
            panel.addNotify();

            panel.post(new MessageEvent("hello"));

            assertTrue(latch.await(2, TimeUnit.SECONDS));
            assertTrue(onEdt.get());
            assertEquals("hello", text.get());
        } finally {
            panel.dispose();
        }
    }

    @Test
    void handlerRunsOnlyWhileRegistered() throws Exception {
        JEventPanel panel = new JEventPanel();
        AtomicInteger count = new AtomicInteger();
        try {
            panel.on(MessageEvent.class, event -> count.incrementAndGet());
            panel.addNotify();
            panel.removeNotify();

            panel.post(new MessageEvent("ignored"));
            SwingUtilities.invokeAndWait(() -> {
            });

            assertEquals(0, count.get());
        } finally {
            panel.dispose();
        }
    }

    @Test
    void disposeIsIdempotentAndPreventsReRegistration() {
        JEventPanel panel = new JEventPanel();
        panel.addNotify();
        assertTrue(panel.isRegistered());

        panel.dispose();
        panel.dispose();

        assertTrue(panel.isDisposed());
        assertFalse(panel.isRegistered());

        panel.addNotify();
        assertFalse(panel.isRegistered());
        panel.removeNotify();
    }

    @Test
    void baseTypeHandlerReceivesChildEvent() throws Exception {
        JEventPanel panel = new JEventPanel();
        CountDownLatch latch = new CountDownLatch(1);
        try {
            panel.on(Tagged.class, event -> latch.countDown());
            panel.addNotify();
            panel.post(new MessageEvent("child"));
            assertTrue(latch.await(2, TimeUnit.SECONDS));
        } finally {
            panel.dispose();
        }
    }

    @Test
    void offRemovesHandler() throws Exception {
        JEventPanel panel = new JEventPanel();
        AtomicInteger count = new AtomicInteger();
        Consumer<MessageEvent> handler = event -> count.incrementAndGet();
        try {
            panel.on(MessageEvent.class, handler);
            panel.off(MessageEvent.class, handler);
            panel.addNotify();
            panel.post(new MessageEvent("ignored"));
            SwingUtilities.invokeAndWait(() -> {
            });
            assertEquals(0, count.get());
        } finally {
            panel.dispose();
        }
    }

    @Test
    void stickyEventIsDeliveredOnMount() throws Exception {
        Events.removeAllSticky();
        Events.postSticky(new MessageEvent("sticky"));
        JEventPanel panel = new JEventPanel();
        CountDownLatch latch = new CountDownLatch(1);
        try {
            panel.on(MessageEvent.class, event -> latch.countDown());
            panel.addNotify();
            assertTrue(latch.await(2, TimeUnit.SECONDS));
        } finally {
            panel.dispose();
            Events.removeAllSticky();
        }
    }

    @Test
    void mountHooksFollowLifecycle() {
        class HookPanel extends JEventPanel {
            private int mounts;
            private int unmounts;
            private int disposes;

            @Override
            protected void onMount() {
                mounts++;
            }

            @Override
            protected void onUnmount() {
                unmounts++;
            }

            @Override
            protected void onDispose() {
                disposes++;
            }
        }

        HookPanel panel = new HookPanel();
        panel.addNotify();
        panel.removeNotify();
        panel.addNotify();
        panel.removeNotify();

        assertEquals(2, panel.mounts);
        assertEquals(2, panel.unmounts);

        panel.dispose();
        assertEquals(1, panel.disposes);
    }
}
