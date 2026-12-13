package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;

/**
 * 抽屉。
 *
 * <p>从窗口的上、右、下、左侧滑入，带遮罩、Esc 关闭、遮罩点击关闭和焦点恢复。
 * 内容可以是任意 {@link JComponent}，支持标题、描述和底部操作区。</p>
 *
 * <pre>{@code
 * JDrawer drawer = SwingNext.drawer()
 *         .title("订单详情")
 *         .description("右侧抽屉")
 *         .placement(DrawerPlacement.RIGHT)
 *         .size(380)
 *         .content(detailPanel)
 *         .footer(actions)
 *         .build();
 *
 * drawer.open(frame);
 * drawer.close();
 * }</pre>
 */
public final class JDrawer extends JPanel {

    private static final int MASK_LAYER = JLayeredPane.POPUP_LAYER + 50;
    private static final int DRAWER_LAYER = MASK_LAYER + 1;
    private static final int ANIMATION_MS = 180;

    private final JPanel header;
    private final JLabel titleLabel;
    private final JLabel descriptionLabel;
    private final JButton closeButton;
    private final JPanel body;
    private final JPanel footerHolder;
    private final JScrollPane contentScroll;

    private String title = "";
    private String description = "";
    private JComponent footer;
    private DrawerPlacement placement = DrawerPlacement.RIGHT;
    private int drawerSize = 380;
    private boolean closeOnMaskClick = true;
    private boolean closeOnEscape = true;
    private boolean animated = true;
    private Runnable onOpen;
    private Runnable onClose;

    private JComponent content;
    private Mask mask;
    private JLayeredPane layeredPane;
    private JRootPane rootPane;
    private Window window;
    private boolean open;
    private boolean closing;
    private Component previousFocusOwner;
    private PropertyChangeListener focusListener;
    private ComponentAdapter resizeListener;
    private Timer animationTimer;
    private Rectangle targetBounds;
    private Runnable animationDone;

    public JDrawer() {
        super(new BorderLayout());
        setOpaque(true);
        setBackground(background());
        setFocusable(true);

        titleLabel = new JLabel();
        titleLabel.setFont(titleFont());
        titleLabel.setForeground(foreground());

        descriptionLabel = new JLabel();
        descriptionLabel.setFont(captionFont());
        descriptionLabel.setForeground(muted());
        descriptionLabel.setVisible(false);

        closeButton = new JButton("×");
        closeButton.setFont(captionFont().deriveFont(Font.PLAIN,
                captionFont().getSize2D() + 4f));
        closeButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
        closeButton.setToolTipText("关闭");
        closeButton.putClientProperty(
                FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        closeButton.addActionListener(event -> close());

        JPanel titlePanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1", "[grow,fill]", "[]2[]"));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel, "growx");
        titlePanel.add(descriptionLabel, "growx");

        header = new JPanel(new MigLayout("insets 16, fillx", "[grow,fill]8[]", "[]"));
        header.setOpaque(false);
        header.setBorder(new MatteBorder(0, 0, 1, 0, borderColor()));
        header.add(titlePanel, "growx");
        header.add(closeButton, "w 28!, h 28!, aligny top");

        contentScroll = new JScrollPane(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        contentScroll.setBorder(null);
        contentScroll.setOpaque(false);
        contentScroll.getViewport().setOpaque(false);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);

        body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 16, 16, 16));
        body.add(contentScroll, BorderLayout.CENTER);

        footerHolder = new JPanel(new BorderLayout());
        footerHolder.setOpaque(false);
        footerHolder.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, borderColor()),
                new EmptyBorder(12, 16, 16, 16)));
        footerHolder.setVisible(false);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        add(footerHolder, BorderLayout.SOUTH);
        updateBorder();
        updateHeader();
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
        updateHeader();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description;
        descriptionLabel.setText(this.description);
        descriptionLabel.setVisible(!this.description.isBlank());
        updateHeader();
    }

    public JComponent getContent() {
        return content;
    }

    public void setContent(JComponent content) {
        this.content = content;
        if (content == null) {
            contentScroll.setViewportView(new JLabel());
        } else {
            contentScroll.setViewportView(content);
        }
        revalidate();
        repaint();
    }

    public JComponent getFooter() {
        return footer;
    }

    public void setFooter(JComponent footer) {
        if (this.footer != null) {
            footerHolder.remove(this.footer);
        }
        this.footer = footer;
        if (footer != null) {
            footerHolder.add(footer, BorderLayout.CENTER);
        }
        footerHolder.setVisible(footer != null);
        revalidate();
        repaint();
    }

    public DrawerPlacement getPlacement() {
        return placement;
    }

    public void setPlacement(DrawerPlacement placement) {
        this.placement = placement != null ? placement : DrawerPlacement.RIGHT;
        updateBorder();
    }

    public int getDrawerSize() {
        return drawerSize;
    }

    /**
     * 左右抽屉设置宽度，上下抽屉设置高度。
     *
     * @param drawerSize 尺寸
     */
    public void setDrawerSize(int drawerSize) {
        this.drawerSize = Math.max(200, drawerSize);
    }

    public boolean isCloseOnMaskClick() {
        return closeOnMaskClick;
    }

    public void setCloseOnMaskClick(boolean closeOnMaskClick) {
        this.closeOnMaskClick = closeOnMaskClick;
    }

    public boolean isCloseOnEscape() {
        return closeOnEscape;
    }

    public void setCloseOnEscape(boolean closeOnEscape) {
        this.closeOnEscape = closeOnEscape;
    }

    public boolean isAnimated() {
        return animated;
    }

    public void setAnimated(boolean animated) {
        this.animated = animated;
    }

    public void setOnOpen(Runnable onOpen) {
        this.onOpen = onOpen;
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public boolean isOpen() {
        return open;
    }

    // ------------------------------------------------------------------
    // 打开 / 关闭
    // ------------------------------------------------------------------

    public JDrawer open() {
        Window active = keyboardManager().getActiveWindow();
        if (active == null) {
            for (Window candidate : Window.getWindows()) {
                if (candidate.isShowing()) {
                    active = candidate;
                    break;
                }
            }
        }
        if (active == null) {
            throw new IllegalStateException("没有可用的活动窗口");
        }
        return open(active);
    }

    public JDrawer open(Component owner) {
        Window ownerWindow = owner instanceof Window value
                ? value
                : SwingUtilities.getWindowAncestor(owner);
        if (ownerWindow == null) {
            throw new IllegalStateException("组件不属于任何窗口");
        }
        return open(ownerWindow);
    }

    public JDrawer open(Window window) {
        if (open) {
            return this;
        }
        if (window == null || !window.isShowing()
                || !(window instanceof RootPaneContainer container)) {
            throw new IllegalStateException("没有可用的窗口显示抽屉");
        }
        JRootPane root = container.getRootPane();
        JLayeredPane layered = root != null ? root.getLayeredPane() : null;
        if (layered == null) {
            throw new IllegalStateException("窗口没有可用的 LayeredPane");
        }

        this.window = window;
        this.rootPane = root;
        this.layeredPane = layered;
        this.previousFocusOwner = keyboardManager().getFocusOwner();
        this.open = true;
        this.closing = false;
        this.targetBounds = targetBounds();

        mask = new Mask();
        mask.setBounds(0, 0, layered.getWidth(), layered.getHeight());
        layered.add(mask, Integer.valueOf(MASK_LAYER));
        layered.add(this, Integer.valueOf(DRAWER_LAYER));

        Rectangle offscreen = offscreenBounds(targetBounds);
        setBounds(animated ? offscreen : targetBounds);
        revalidate();
        setVisible(true);
        installFocusTrap();
        installEscape();
        installResizeListener();
        focusFirst();

        if (animated) {
            animateTo(targetBounds, () -> {
            });
        } else {
            setBounds(targetBounds);
        }
        if (onOpen != null) {
            onOpen.run();
        }
        return this;
    }

    /**
     * 关闭抽屉；有动画时先滑出，再移除遮罩。
     */
    public void close() {
        if (!open || closing) {
            return;
        }
        if (!animated) {
            finishClose();
            return;
        }
        closing = true;
        Rectangle target = offscreenBounds(targetBounds);
        animateTo(target, this::finishClose);
    }

    private void finishClose() {
        stopAnimation();
        uninstallFocusTrap();
        uninstallEscape();
        uninstallResizeListener();
        Rectangle dirty = new Rectangle(getBounds());
        if (mask != null) {
            dirty = dirty.union(mask.getBounds());
        }
        Rectangle repaintBounds = dirty;
        JLayeredPane layered = layeredPane;
        if (layered != null) {
            layered.remove(this);
            if (mask != null) {
                layered.remove(mask);
            }
        }
        setVisible(false);
        mask = null;
        layeredPane = null;
        rootPane = null;
        window = null;
        open = false;
        closing = false;
        Component previous = previousFocusOwner;
        previousFocusOwner = null;
        if (previous != null && previous.isShowing()) {
            previous.requestFocusInWindow();
        }
        if (onClose != null) {
            onClose.run();
        }
        if (layered != null && !repaintBounds.isEmpty()) {
            layered.repaint(repaintBounds);
            SwingUtilities.invokeLater(() -> {
                layered.repaint(repaintBounds);
                if (layered.isShowing()) {
                    layered.paintImmediately(repaintBounds);
                }
            });
        }
        repaint();
    }

    private Rectangle targetBounds() {
        if (layeredPane == null) {
            return new Rectangle();
        }
        int width = layeredPane.getWidth();
        int height = layeredPane.getHeight();
        int size = Math.min(drawerSize, placement == DrawerPlacement.TOP
                || placement == DrawerPlacement.BOTTOM ? height : width);
        return switch (placement) {
            case RIGHT -> new Rectangle(width - size, 0, size, height);
            case LEFT -> new Rectangle(0, 0, size, height);
            case TOP -> new Rectangle(0, 0, width, size);
            case BOTTOM -> new Rectangle(0, height - size, width, size);
        };
    }

    private Rectangle offscreenBounds(Rectangle target) {
        return switch (placement) {
            case RIGHT -> new Rectangle(target.x + target.width, target.y,
                    target.width, target.height);
            case LEFT -> new Rectangle(-target.width, target.y,
                    target.width, target.height);
            case TOP -> new Rectangle(target.x, -target.height,
                    target.width, target.height);
            case BOTTOM -> new Rectangle(target.x, target.y + target.height,
                    target.width, target.height);
        };
    }

    private void animateTo(Rectangle target, Runnable done) {
        stopAnimation();
        Rectangle from = getBounds();
        long start = System.nanoTime();
        animationDone = done;
        animationTimer = new Timer(16, event -> {
            float ratio = Math.min(1f,
                    (System.nanoTime() - start) / (ANIMATION_MS * 1_000_000f));
            float eased = 1f - (1f - ratio) * (1f - ratio) * (1f - ratio);
            int x = Math.round(from.x + (target.x - from.x) * eased);
            int y = Math.round(from.y + (target.y - from.y) * eased);
            int width = Math.round(from.width + (target.width - from.width) * eased);
            int height = Math.round(from.height + (target.height - from.height) * eased);
            setBounds(x, y, width, height);
            revalidate();
            if (ratio >= 1f) {
                stopAnimation();
                if (animationDone != null) {
                    Runnable finish = animationDone;
                    animationDone = null;
                    finish.run();
                }
            }
        });
        animationTimer.start();
    }

    private void stopAnimation() {
        if (animationTimer != null) {
            animationTimer.stop();
            animationTimer = null;
        }
    }

    // ------------------------------------------------------------------
    // 遮罩 / 焦点 / 键盘
    // ------------------------------------------------------------------

    private final class Mask extends JPanel {

        private Mask() {
            setOpaque(false);
            setFocusable(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    if (closeOnMaskClick) {
                        close();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(0, 0, 0, 80));
                g.fillRect(0, 0, getWidth(), getHeight());
            } finally {
                g.dispose();
            }
        }
    }

    private void installFocusTrap() {
        focusListener = event -> {
            if (!open || closing) {
                return;
            }
            Object value = event.getNewValue();
            if (value instanceof Component component
                    && !SwingUtilities.isDescendingFrom(component, this)
                    && component != this
                    && SwingUtilities.getWindowAncestor(component) == window) {
                SwingUtilities.invokeLater(() -> {
                    if (open && !closing) {
                        focusFirst();
                    }
                });
            }
        };
        keyboardManager().addPropertyChangeListener("focusOwner", focusListener);
    }

    private void uninstallFocusTrap() {
        if (focusListener != null) {
            keyboardManager().removePropertyChangeListener("focusOwner", focusListener);
            focusListener = null;
        }
    }

    private void focusFirst() {
        Component first = firstFocusable(content);
        if (first != null) {
            first.requestFocusInWindow();
        } else {
            closeButton.requestFocusInWindow();
        }
    }

    private static Component firstFocusable(Component component) {
        if (component == null) {
            return null;
        }
        if (component.isVisible() && component.isEnabled() && component.isFocusable()) {
            return component;
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                Component result = firstFocusable(child);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private void installEscape() {
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "drawerClose");
        rootPane.getActionMap().put("drawerClose", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (closeOnEscape) {
                    close();
                }
            }
        });
    }

    private void uninstallEscape() {
        if (rootPane != null) {
            rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .remove(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));
            rootPane.getActionMap().remove("drawerClose");
        }
    }

    private void installResizeListener() {
        resizeListener = new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                if (!open || closing || layeredPane == null) {
                    return;
                }
                if (mask != null) {
                    mask.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
                }
                targetBounds = targetBounds();
                if (!closing) {
                    stopAnimation();
                    setBounds(targetBounds);
                    revalidate();
                }
            }
        };
        layeredPane.addComponentListener(resizeListener);
    }

    private void uninstallResizeListener() {
        if (layeredPane != null && resizeListener != null) {
            layeredPane.removeComponentListener(resizeListener);
            resizeListener = null;
        }
    }

    private static java.awt.KeyboardFocusManager keyboardManager() {
        return java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager();
    }

    // ------------------------------------------------------------------
    // 外观
    // ------------------------------------------------------------------

    private void updateHeader() {
        titleLabel.setText(title == null ? "" : title);
        titleLabel.setVisible(!title.isBlank());
        descriptionLabel.setText(description == null ? "" : description);
        descriptionLabel.setVisible(!description.isBlank());
        header.setVisible(!title.isBlank() || !description.isBlank()
                || closeButton.isVisible());
        getAccessibleContext().setAccessibleName(title.isBlank() ? "抽屉" : title);
        revalidate();
        repaint();
    }

    private void updateBorder() {
        Border inner = switch (placement) {
            case RIGHT -> new MatteBorder(0, 1, 0, 0, borderColor());
            case LEFT -> new MatteBorder(0, 0, 0, 1, borderColor());
            case TOP -> new MatteBorder(0, 0, 1, 0, borderColor());
            case BOTTOM -> new MatteBorder(1, 0, 0, 0, borderColor());
        };
        setBorder(inner);
        revalidate();
        repaint();
    }

    private static Color background() {
        Color color = UIManager.getColor("Panel.background");
        return color != null ? color : Color.WHITE;
    }

    private static Color foreground() {
        Color color = UIManager.getColor("Label.foreground");
        return color != null ? color : Color.BLACK;
    }

    private static Color muted() {
        Color color = UIManager.getColor("Label.disabledForeground");
        return color != null ? color : new Color(0x6B7280);
    }

    private static Color borderColor() {
        return FlatLaf.isLafDark() ? new Color(0x3F3F46) : new Color(0xE5E7EB);
    }

    private static Font titleFont() {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.BOLD, 14);
        }
        return base.deriveFont(Font.BOLD, base.getSize2D() + 2f);
    }

    private static Font captionFont() {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        }
        return base.deriveFont(Math.max(1f, base.getSize2D() - 1f));
    }
}
