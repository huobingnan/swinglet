package buddha.swingnext.component;

import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知的窗口内布局管理器。
 */
final class NotificationCenter {

    private static final int MARGIN = 16;
    private static final int GAP = 10;
    private static final int LAYER = JLayeredPane.DRAG_LAYER - 1;

    private static final Map<JLayeredPane, Host> HOSTS = new HashMap<>();

    private NotificationCenter() {
    }

    static void show(JNotification notification, Window window) {
        if (window == null || !window.isShowing()
                || !(window instanceof RootPaneContainer container)) {
            throw new IllegalStateException("没有可用的窗口显示通知");
        }
        JRootPane root = container.getRootPane();
        JLayeredPane layered = root != null ? root.getLayeredPane() : null;
        if (layered == null) {
            throw new IllegalStateException("窗口没有可用的 LayeredPane");
        }
        Host host = HOSTS.computeIfAbsent(layered, Host::new);
        host.add(notification);
    }

    static void remove(JNotification notification) {
        Container parent = notification.getParent();
        if (!(parent instanceof JLayeredPane layered)) {
            return;
        }
        Host host = HOSTS.get(layered);
        if (host != null) {
            host.remove(notification);
        }
    }

    private static final class Host {

        private final JLayeredPane layered;
        private final List<JNotification> notifications = new ArrayList<>();
        private final ComponentAdapter resizeListener = new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                reflow();
            }
        };

        private Host(JLayeredPane layered) {
            this.layered = layered;
            layered.addComponentListener(resizeListener);
        }

        private void add(JNotification notification) {
            if (notifications.contains(notification)) {
                return;
            }
            notifications.add(0, notification);
            layered.add(notification, Integer.valueOf(LAYER));
            reflow();
            notification.start();
            layered.repaint();
        }

        private void remove(JNotification notification) {
            if (!notifications.remove(notification)) {
                return;
            }
            Rectangle old = new Rectangle(notification.getBounds());
            layered.remove(notification);
            reflow();
            repaintArea(old);
            if (notifications.isEmpty()) {
                layered.removeComponentListener(resizeListener);
                HOSTS.remove(layered);
            }
        }

        private void reflow() {
            int y = MARGIN;
            for (JNotification notification : notifications) {
                Dimension size = notification.getPreferredSize();
                int x = Math.max(MARGIN, layered.getWidth() - size.width - MARGIN);
                notification.setBounds(x, y, size.width, size.height);
                y += size.height + GAP;
            }
            layered.repaint();
        }

        private void repaintArea(Rectangle bounds) {
            if (bounds.isEmpty()) {
                return;
            }
            Component parent = layered.getParent();
            if (parent != null) {
                parent.repaint(bounds.x, bounds.y, bounds.width, bounds.height);
            }
            layered.repaint(bounds.x, bounds.y, bounds.width, bounds.height);
            SwingUtilities.invokeLater(() -> {
                layered.repaint(bounds);
                if (layered.isShowing()) {
                    layered.paintImmediately(bounds);
                }
            });
        }
    }
}
