package buddha.swingnext.component;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.util.UIScale;

import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.time.Duration;

/**
 * 全局 loading 遮罩。
 *
 * <p>同一个实例可以作用于某个目标组件，也可以作用于当前活动窗口。遮罩显示期间会：
 * 覆盖目标区域、拦截鼠标/滚轮、把焦点拉到遮罩上、拦截键盘事件，从而让目标组件
 * 不再响应点击和键盘操作。</p>
 *
 * <p>通过 {@code SwingNext.loading()} 获取全局单例：</p>
 * <pre>{@code
 * SwingNext.loading()
 *         .text("Loading")
 *         .timeout(Duration.ofSeconds(10))
 *         .onTimeout(() -> status.setText("加载超时"))
 *         .show(panel);
 *
 * // 作用于当前活动窗口
 * SwingNext.loading().showGlobal();
 *
 * SwingNext.loading().close();
 * }</pre>
 *
 * <p>方法应在 EDT 上调用。全局模式作用于当前活动窗口；如果需要指定窗口，
 * 使用 {@link #showGlobal(Window)}。</p>
 */
public final class JLoading extends JPanel {

    private static final Color DEFAULT_ACCENT = new Color(0x2563EB);
    private static final int ANIMATION_DELAY = 40;

    private String text = "Loading";
    private Color accent = DEFAULT_ACCENT;
    private Color scrimColor;
    private long timeoutMillis;
    private Runnable onTimeout;

    private JLayeredPane layeredPane;
    private Window window;
    private Component target;
    private boolean global;
    private boolean active;

    private Timer animationTimer;
    private Timer timeoutTimer;
    private KeyEventDispatcher keyDispatcher;
    private PropertyChangeListener focusListener;
    private Component previousFocusOwner;
    private double phase;

    private AccessibleContext accessibleContext;

    /**
     * 通常通过 {@code SwingNext.loading()} 获取全局实例。
     */
    public JLoading() {
        setOpaque(false);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        setLayout(null);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
            }
        });
        addMouseWheelListener(MouseEvent::consume);
        updateAccessibleName();
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public String getText() {
        return text;
    }

    public JLoading text(String text) {
        this.text = text == null ? "" : text;
        updateAccessibleName();
        repaint();
        return this;
    }

    public Color getAccent() {
        return accent;
    }

    public JLoading accent(Color accent) {
        this.accent = accent != null ? accent : DEFAULT_ACCENT;
        repaint();
        return this;
    }

    public Color getScrimColor() {
        return scrimColor;
    }

    /**
     * 自定义遮罩颜色；null 表示跟随亮暗主题。
     *
     * @param scrimColor 遮罩颜色
     * @return {@code this}
     */
    public JLoading scrimColor(Color scrimColor) {
        this.scrimColor = scrimColor;
        repaint();
        return this;
    }

    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    /**
     * 设置自动关闭超时时间；0 表示不超时。
     *
     * @param timeout 超时时间
     * @return {@code this}
     */
    public JLoading timeout(Duration timeout) {
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            return timeoutMillis(0);
        }
        long millis;
        try {
            millis = timeout.toMillis();
        } catch (ArithmeticException ex) {
            millis = Long.MAX_VALUE;
        }
        return timeoutMillis(millis);
    }

    public JLoading timeoutMillis(long timeoutMillis) {
        this.timeoutMillis = Math.max(0, timeoutMillis);
        return this;
    }

    /**
     * 超时自动关闭后的回调。
     *
     * @param onTimeout 回调
     * @return {@code this}
     */
    public JLoading onTimeout(Runnable onTimeout) {
        this.onTimeout = onTimeout;
        return this;
    }

    // ------------------------------------------------------------------
    // 显示 / 关闭
    // ------------------------------------------------------------------

    /**
     * 在目标组件上显示 loading。
     *
     * @param target 目标组件；传入 Window 时等同于全局模式
     * @return {@code this}
     */
    public JLoading show(Component target) {
        if (target == null) {
            return showGlobal();
        }
        if (target instanceof Window window) {
            return showGlobal(window);
        }
        if (!target.isShowing()) {
            return this;
        }
        JRootPane root = SwingUtilities.getRootPane(target);
        JLayeredPane layered = root != null ? root.getLayeredPane() : null;
        if (layered == null) {
            return this;
        }
        begin(layered, target, SwingUtilities.getWindowAncestor(target), false);
        return this;
    }

    /**
     * 在当前活动窗口上显示全局 loading。
     *
     * @return {@code this}
     */
    public JLoading showGlobal() {
        Window activeWindow = KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .getActiveWindow();
        if (activeWindow == null) {
            activeWindow = findVisibleWindow();
        }
        return activeWindow != null ? showGlobal(activeWindow) : this;
    }

    /**
     * 在指定窗口上显示全局 loading。
     *
     * @param window 窗口
     * @return {@code this}
     */
    public JLoading showGlobal(Window window) {
        if (window == null || !window.isShowing()
                || !(window instanceof RootPaneContainer container)) {
            return this;
        }
        JRootPane root = container.getRootPane();
        JLayeredPane layered = root != null ? root.getLayeredPane() : null;
        if (layered == null) {
            return this;
        }
        begin(layered, null, window, true);
        return this;
    }

    /**
     * 关闭 loading；可从任意时刻安全调用。
     */
    public void close() {
        closeInternal(true);
    }

    public boolean isLoading() {
        return active;
    }

    public boolean isGlobal() {
        return global;
    }

    public Component getTarget() {
        return target;
    }

    // ------------------------------------------------------------------
    // 生命周期
    // ------------------------------------------------------------------

    private void begin(JLayeredPane layered, Component target, Window window, boolean global) {
        if (active) {
            closeInternal(false);
        }
        Rectangle bounds = global
                ? new Rectangle(0, 0, layered.getWidth(), layered.getHeight())
                : targetBounds(layered, target);
        if (bounds.width <= 0 || bounds.height <= 0) {
            return;
        }

        previousFocusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .getFocusOwner();
        this.layeredPane = layered;
        this.window = window;
        this.target = target;
        this.global = global;
        this.phase = 0;
        setBounds(bounds);

        layered.add(this, Integer.valueOf(JLayeredPane.DRAG_LAYER));
        setVisible(true);
        active = true;

        installBlockers();
        startAnimation();
        startTimeout();
        SwingUtilities.invokeLater(() -> {
            if (active) {
                requestFocusInWindow();
            }
        });
        repaint();
    }

    private void closeInternal(boolean restoreFocus) {
        if (!active && layeredPane == null) {
            return;
        }
        boolean wasActive = active;
        active = false;
        stopAnimation();
        stopTimeout();
        uninstallBlockers();

        JLayeredPane layered = layeredPane;
        Rectangle dirty = new Rectangle(getBounds());
        Component oldTarget = target;
        if (layered != null) {
            layered.remove(this);
            layered.revalidate();
        }
        setVisible(false);
        layeredPane = null;
        window = null;
        target = null;
        global = false;

        if (layered != null && !dirty.isEmpty()) {
            // remove() 只让父容器失效，某些 LAF/层级组合不会立即重绘被遮罩区域，
            // 会留下 dots/text 的残影。这里主动把旧区域标脏并强制绘制一次。
            Component parent = layered.getParent();
            if (parent != null) {
                parent.repaint(dirty.x, dirty.y, dirty.width, dirty.height);
            }
            layered.repaint(dirty.x, dirty.y, dirty.width, dirty.height);
            SwingUtilities.invokeLater(() -> {
                layered.repaint(dirty);
                if (layered.isShowing()) {
                    layered.paintImmediately(dirty);
                }
            });
        }
        if (oldTarget instanceof JComponent component) {
            component.repaint();
        }

        Component previous = previousFocusOwner;
        previousFocusOwner = null;
        if (restoreFocus && wasActive && previous != null && previous.isShowing()) {
            previous.requestFocusInWindow();
        }
        repaint();
    }

    private void updateBounds() {
        if (!active || layeredPane == null) {
            return;
        }
        if (global) {
            if (window == null || !window.isShowing()) {
                closeInternal(true);
                return;
            }
            setOverlayBounds(new Rectangle(0, 0,
                    layeredPane.getWidth(), layeredPane.getHeight()));
        } else {
            if (target == null || !target.isShowing()) {
                closeInternal(true);
                return;
            }
            Rectangle bounds = targetBounds(layeredPane, target);
            if (bounds.width <= 0 || bounds.height <= 0) {
                closeInternal(true);
                return;
            }
            setOverlayBounds(bounds);
        }
    }

    private void setOverlayBounds(Rectangle bounds) {
        Rectangle old = getBounds();
        if (old.equals(bounds)) {
            return;
        }
        setBounds(bounds);
        if (layeredPane != null && !old.isEmpty()) {
            layeredPane.repaint(old.x, old.y, old.width, old.height);
        }
    }

    private Rectangle targetBounds(JLayeredPane layered, Component target) {
        if (target == null || !target.isShowing()) {
            return new Rectangle();
        }
        Rectangle visible = target instanceof JComponent component
                ? component.getVisibleRect()
                : target.getBounds();
        if (visible.isEmpty()) {
            return new Rectangle();
        }
        Rectangle bounds = SwingUtilities.convertRectangle(target, visible, layered);
        return bounds.intersection(new Rectangle(
                0, 0, layered.getWidth(), layered.getHeight()));
    }

    private static Window findVisibleWindow() {
        Window fallback = null;
        for (Window candidate : Window.getWindows()) {
            if (!candidate.isShowing()) {
                continue;
            }
            if (candidate instanceof Frame || candidate instanceof Dialog) {
                return candidate;
            }
            if (fallback == null && candidate instanceof RootPaneContainer) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    // ------------------------------------------------------------------
    // 动画与超时
    // ------------------------------------------------------------------

    private void startAnimation() {
        stopAnimation();
        animationTimer = new Timer(ANIMATION_DELAY, event -> {
            if (!active) {
                return;
            }
            phase = (phase + 0.18) % (Math.PI * 2);
            updateBounds();
            repaint();
        });
        animationTimer.start();
    }

    private void stopAnimation() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
    }

    private void startTimeout() {
        stopTimeout();
        if (timeoutMillis <= 0) {
            return;
        }
        int delay = (int) Math.min(Integer.MAX_VALUE, timeoutMillis);
        timeoutTimer = new Timer(delay, event -> {
            if (!active) {
                return;
            }
            closeInternal(true);
            if (onTimeout != null) {
                onTimeout.run();
            }
        });
        timeoutTimer.setRepeats(false);
        timeoutTimer.start();
    }

    private void stopTimeout() {
        if (timeoutTimer != null) {
            timeoutTimer.stop();
        }
    }

    // ------------------------------------------------------------------
    // 焦点与事件拦截
    // ------------------------------------------------------------------

    private void installBlockers() {
        KeyboardFocusManager manager = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        keyDispatcher = event -> {
            if (!active) {
                return false;
            }
            Component owner = event.getComponent();
            if (owner == null) {
                owner = manager.getFocusOwner();
            }
            return shouldBlock(owner);
        };
        manager.addKeyEventDispatcher(keyDispatcher);

        focusListener = event -> {
            if (!active) {
                return;
            }
            Object value = event.getNewValue();
            if (!(value instanceof Component owner) || owner == this) {
                return;
            }
            if (shouldBlock(owner)) {
                SwingUtilities.invokeLater(() -> {
                    if (active) {
                        requestFocusInWindow();
                    }
                });
            }
        };
        manager.addPropertyChangeListener("focusOwner", focusListener);
    }

    private void uninstallBlockers() {
        KeyboardFocusManager manager = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        if (keyDispatcher != null) {
            manager.removeKeyEventDispatcher(keyDispatcher);
            keyDispatcher = null;
        }
        if (focusListener != null) {
            manager.removePropertyChangeListener("focusOwner", focusListener);
            focusListener = null;
        }
    }

    private boolean shouldBlock(Component owner) {
        if (owner == null) {
            return false;
        }
        if (owner == this || SwingUtilities.isDescendingFrom(owner, this)) {
            return true;
        }
        if (global) {
            return window != null && SwingUtilities.getWindowAncestor(owner) == window;
        }
        return target != null
                && (owner == target || SwingUtilities.isDescendingFrom(owner, target));
    }

    // ------------------------------------------------------------------
    // 绘制
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            g.setColor(scrimColor != null ? scrimColor : defaultScrim());
            g.fillRect(0, 0, width, height);

            if (width < 24 || height < 24) {
                return;
            }

            Font font = UIManager.getFont("Label.font");
            if (font == null) {
                font = getFont();
            }
            if (font == null) {
                font = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
            }
            FontMetrics metrics = getFontMetrics(font);
            int dotSize = Math.max(6, UIScale.scale(7));
            int gap = Math.max(3, UIScale.scale(4));
            int grid = dotSize * 2 + gap;
            String label = text == null ? "" : text;
            int textWidth = label.isBlank() ? 0 : metrics.stringWidth(label);
            int textHeight = label.isBlank() ? 0 : metrics.getHeight();
            int textGap = label.isBlank() ? 0 : UIScale.scale(8);
            boolean showText = textWidth > 0
                    && width >= textWidth + 16
                    && height >= grid + textGap + textHeight + 8;

            int totalHeight = grid + (showText ? textGap + textHeight : 0);
            int left = (width - grid) / 2;
            int top = Math.max(0, (height - totalHeight) / 2);

            for (int index = 0; index < 4; index++) {
                int column = index % 2;
                int row = index / 2;
                double wave = 0.5 + 0.5 * Math.sin(phase + index * Math.PI / 2);
                int alpha = (int) (70 + 185 * wave);
                int grow = (int) (UIScale.scale(2f) * wave);
                int x = left + column * (dotSize + gap);
                int y = top + row * (dotSize + gap);
                g.setColor(new Color(accent.getRed(), accent.getGreen(),
                        accent.getBlue(), Math.min(255, Math.max(0, alpha))));
                g.fillOval(x - grow / 2, y - grow / 2, dotSize + grow, dotSize + grow);
            }

            if (showText) {
                g.setFont(font);
                g.setColor(accent);
                int textX = (width - textWidth) / 2;
                int textY = top + grid + textGap + metrics.getAscent();
                g.drawString(label, textX, textY);
            }
        } finally {
            g.dispose();
        }
    }

    private Color defaultScrim() {
        return FlatLaf.isLafDark()
                ? new Color(0, 0, 0, 100)
                : new Color(255, 255, 255, 160);
    }

    // ------------------------------------------------------------------
    // 可访问性
    // ------------------------------------------------------------------

    private void updateAccessibleName() {
        getAccessibleContext().setAccessibleName(text == null || text.isBlank()
                ? "Loading"
                : text);
        getAccessibleContext().setAccessibleDescription("内容加载中");
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJLoading();
        }
        return accessibleContext;
    }

    protected class AccessibleJLoading extends AccessibleJPanel {

        @Override
        public AccessibleRole getAccessibleRole() {
            return AccessibleRole.PROGRESS_BAR;
        }
    }
}
