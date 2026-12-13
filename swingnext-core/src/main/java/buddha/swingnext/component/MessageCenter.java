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
 * JMessage 的窗口内堆叠布局。
 */
final class MessageCenter {

    private static final int MARGIN = 16;
    private static final int GAP = 8;
    private static final int LAYER = JLayeredPane.DRAG_LAYER - 2;

    private static final Map<JLayeredPane, Host> HOSTS = new HashMap<>();

    private MessageCenter() {
    }

    static void show(JMessage message, Window window) {
        if (window == null || !window.isShowing()
                || !(window instanceof RootPaneContainer container)) {
            throw new IllegalStateException("没有可用的窗口显示消息");
        }
        JRootPane root = container.getRootPane();
        JLayeredPane layered = root != null ? root.getLayeredPane() : null;
        if (layered == null) {
            throw new IllegalStateException("窗口没有可用的 LayeredPane");
        }
        HOSTS.computeIfAbsent(layered, Host::new).add(message);
    }

    static void remove(JMessage message) {
        Container parent = message.getParent();
        if (parent instanceof JLayeredPane layered) {
            Host host = HOSTS.get(layered);
            if (host != null) {
                host.remove(message);
            }
        }
    }

    private static final class Host {

        private final JLayeredPane layered;
        private final List<JMessage> messages = new ArrayList<>();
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

        private void add(JMessage message) {
            messages.add(message);
            layered.add(message, Integer.valueOf(LAYER));
            reflow();
            message.start();
            layered.repaint();
        }

        private void remove(JMessage message) {
            if (!messages.remove(message)) {
                return;
            }
            Rectangle dirty = new Rectangle(message.getBounds());
            layered.remove(message);
            reflow();
            if (!dirty.isEmpty()) {
                Component parent = layered.getParent();
                if (parent != null) {
                    parent.repaint(dirty.x, dirty.y, dirty.width, dirty.height);
                }
                layered.repaint(dirty);
                SwingUtilities.invokeLater(() -> {
                    layered.repaint(dirty);
                    if (layered.isShowing()) {
                        layered.paintImmediately(dirty);
                    }
                });
            }
            if (messages.isEmpty()) {
                layered.removeComponentListener(resizeListener);
                HOSTS.remove(layered);
            }
        }

        private void reflow() {
            int y = MARGIN;
            for (JMessage message : messages) {
                Dimension size = message.getPreferredSize();
                int x = Math.max(MARGIN,
                        (layered.getWidth() - size.width) / 2);
                message.setBounds(x, y, size.width, size.height);
                y += size.height + GAP;
            }
            layered.repaint();
        }
    }
}
