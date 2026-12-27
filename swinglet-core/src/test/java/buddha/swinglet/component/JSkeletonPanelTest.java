package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JSkeletonPanelTest {

    @Test
    void showsContentByDefault() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        JLabel content = new JLabel("内容");
        onEdt(() -> panel.setContent(content));

        assertFalse(panel.isSkeletonVisible());
        assertTrue(panel.getContentCard().isVisible());
        assertFalse(panel.getSkeletonCard().isVisible());
        assertSame(content, panel.getContent());
    }

    @Test
    void showSkeletonSwapsCardsAndKeepsContent() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        JLabel content = new JLabel("内容");
        onEdt(() -> {
            panel.setContent(content);
            panel.showSkeleton();
        });

        assertTrue(panel.isSkeletonVisible());
        assertFalse(panel.getContentCard().isVisible());
        assertTrue(panel.getSkeletonCard().isVisible());
        assertSame(content, panel.getContent(), "显隐切换不应替换内容实例");
    }

    @Test
    void hideSkeletonRestoresContent() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        JLabel content = new JLabel("内容");
        onEdt(() -> {
            panel.setContent(content);
            panel.showSkeleton();
            panel.hideSkeleton();
        });

        assertFalse(panel.isSkeletonVisible());
        assertTrue(panel.getContentCard().isVisible());
        assertFalse(panel.getSkeletonCard().isVisible());
        assertSame(content, panel.getContent());
    }

    @Test
    void loadingPanelStartsWithSkeleton() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton(), null, true);

        assertTrue(panel.isSkeletonVisible());
        assertTrue(panel.getSkeletonCard().isVisible());
        assertFalse(panel.getContentCard().isVisible());
    }

    @Test
    void skeletonInstanceDrivesThePanel() {
        JSkeleton skeleton = new JSkeleton();
        JSkeletonPanel panel = new JSkeletonPanel(skeleton);

        onEdt(() -> skeleton.showSkeleton());
        assertTrue(panel.isSkeletonVisible());
        assertTrue(skeleton.isSkeletonVisible());

        onEdt(() -> skeleton.hideSkeleton());
        assertFalse(panel.isSkeletonVisible());
    }

    @Test
    void replacingSkeletonKeepsVisibilityState() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        JSkeleton replacement = new JSkeleton();

        onEdt(() -> {
            panel.showSkeleton();
            panel.setSkeleton(replacement);
        });

        assertSame(replacement, panel.getSkeleton());
        assertTrue(panel.isSkeletonVisible());
        assertTrue(panel.getSkeletonCard().isVisible());
    }

    @Test
    void replacingSkeletonKeepsContentVisibleState() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        JSkeleton replacement = new JSkeleton();

        onEdt(() -> panel.setSkeleton(replacement));

        assertSame(replacement, panel.getSkeleton());
        assertFalse(panel.isSkeletonVisible());
        assertTrue(panel.getContentCard().isVisible());
    }

    @Test
    void settingContentKeepsVisibilityState() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        JLabel content = new JLabel("新内容");

        onEdt(() -> {
            panel.showSkeleton();
            panel.setContent(content);
        });

        assertSame(content, panel.getContent());
        assertTrue(panel.isSkeletonVisible());
    }

    @Test
    void offEdtCallIsMarshalledToEdt() throws Exception {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        CountDownLatch edtBusy = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        Thread blocker = new Thread(() -> invokeOnEdt(() -> {
            edtBusy.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }));
        blocker.start();
        assertTrue(edtBusy.await(5, TimeUnit.SECONDS), "EDT 应当被占用");

        Thread caller = new Thread(() -> panel.showSkeleton());
        caller.start();
        caller.join();

        assertFalse(panel.isSkeletonVisible(), "非 EDT 调用应当异步派发");

        release.countDown();
        blocker.join();
        SwingUtilities.invokeAndWait(() -> {
        });

        assertTrue(panel.isSkeletonVisible(), "EDT 处理队列后应当完成切换");
    }

    @Test
    void disposedPanelIgnoresFurtherCalls() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());

        panel.dispose();
        onEdt(() -> panel.showSkeleton());

        assertTrue(panel.isDisposed());
        assertFalse(panel.isSkeletonVisible());
    }

    @Test
    void preferredSizeFollowsContentNotSkeleton() {
        JSkeletonPanel panel = new JSkeletonPanel(new JSkeleton());
        JLabel content = new JLabel("内容");
        content.setPreferredSize(new Dimension(320, 120));
        onEdt(() -> panel.setContent(content));

        Dimension preferred = panel.getPreferredSize();

        assertEquals(320, preferred.width, "推荐宽度应由内容决定");
        assertEquals(120, preferred.height, "推荐高度应由内容决定");
    }

    private static void onEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void invokeOnEdt(Runnable action) {
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
