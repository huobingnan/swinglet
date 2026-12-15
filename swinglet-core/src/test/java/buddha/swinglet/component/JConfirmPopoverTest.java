package buddha.swinglet.component;

import buddha.swinglet.builder.ConfirmPopoverBuilder;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JConfirmPopoverTest {

    @Test
    void synchronousConfirmRunsCallback() {
        AtomicInteger confirmed = new AtomicInteger();
        JConfirmPopover popover = new JConfirmPopover();
        popover.setOnConfirm(confirmed::incrementAndGet);

        popover.confirm();

        assertEquals(1, confirmed.get());
    }

    @Test
    void builderSyncConfirmHandlerIsApplied() {
        AtomicInteger confirmed = new AtomicInteger();
        JConfirmPopover popover = new ConfirmPopoverBuilder()
                .onConfirm(confirmed::incrementAndGet)
                .build();

        popover.confirm();

        assertEquals(1, confirmed.get());
    }

    @Test
    void synchronousConfirmFailureKeepsOpenAndShowsError() {
        JConfirmPopover popover = new JConfirmPopover();
        popover.setOnConfirm(() -> {
            throw new IllegalStateException("network down");
        });

        popover.confirm();

        assertFalse(popover.isBusy());
        assertTrue(popover.errorTextForTest().contains("network down"));
    }

    @Test
    void asyncConfirmShowsBusyUntilCompletion() throws Exception {
        CompletableFuture<Void> future = new CompletableFuture<>();
        JConfirmPopover popover = new JConfirmPopover();
        popover.setOnConfirmAsync(() -> future);

        popover.confirm();
        assertTrue(popover.isBusy());

        future.complete(null);
        SwingUtilities.invokeAndWait(() -> {
        });

        assertFalse(popover.isBusy());
        assertEquals("", popover.errorTextForTest());
    }

    @Test
    void asyncConfirmFailureShowsError() throws Exception {
        CompletableFuture<Void> future = new CompletableFuture<>();
        JConfirmPopover popover = new JConfirmPopover();
        popover.setOnConfirmAsync(() -> future);

        popover.confirm();
        future.completeExceptionally(new IllegalStateException("timeout"));
        SwingUtilities.invokeAndWait(() -> {
        });

        assertFalse(popover.isBusy());
        assertTrue(popover.errorTextForTest().contains("timeout"));
    }

    @Test
    void cancelRunsCallback() {
        AtomicInteger cancelled = new AtomicInteger();
        JConfirmPopover popover = new JConfirmPopover();
        popover.setOnCancel(cancelled::incrementAndGet);

        popover.cancel();

        assertEquals(1, cancelled.get());
    }

    @Test
    void busyCancelIsIgnored() {
        CompletableFuture<Void> future = new CompletableFuture<>();
        JConfirmPopover popover = new JConfirmPopover();
        popover.setOnConfirmAsync(() -> future);
        AtomicInteger cancelled = new AtomicInteger();
        popover.setOnCancel(cancelled::incrementAndGet);

        popover.confirm();
        popover.cancel();

        assertEquals(0, cancelled.get());
        assertTrue(popover.isBusy());
    }
}
