package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 锚定在某个组件旁的确认 Popover。
 *
 * <p>现代确认弹层的共同特征：小尺寸、带箭头、标题 + 说明、取消/确认按钮、危险操作红色、
 * 支持同步/异步确认、加载态、Esc 取消、点击外部关闭。通常通过
 * {@code SwingNext.confirmPopover()} 创建。</p>
 *
 * <p>Popover 不创建原生窗口，而是叠加到锚点所在窗口的 {@link JLayeredPane} 上。
 * 这样可以避免 macOS 等平台给弹出窗口附加的矩形面板和系统阴影，只保留自绘的圆角卡片。</p>
 */
public final class JConfirmPopover extends JPanel {

    private static final Color DEFAULT_ACCENT = new Color(0x2563EB);
    private static final Color DANGER = new Color(0xDC2626);
    private static final int ARROW = 8;
    private static final int PADDING = 8;
    private static final KeyStroke ESCAPE_KEY = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
    private static final String CANCEL_KEY = "swingnext.cancelPopover";

    private final PopoverSurface surface;
    private final JLabel iconLabel;
    private final JLabel titleLabel;
    private final JLabel messageLabel;
    private final JLabel errorLabel;
    private final JButton cancelButton;
    private final JButton confirmButton;
    private final JProgressBar busyBar;

    private String title = "确认操作？";
    private String message = "";
    private String confirmText = "确定";
    private String cancelText = "取消";
    private boolean danger;
    private boolean showIcon = true;
    private Icon icon;
    private Color accent = DEFAULT_ACCENT;
    private int maxWidth = 320;
    private PopoverPlacement placement = PopoverPlacement.AUTO;
    private boolean closeOnConfirm = true;

    private Runnable onConfirm;
    private Supplier<CompletionStage<Void>> onConfirmAsync;
    private Runnable onCancel;
    private Consumer<Boolean> onOpenChange;

    private boolean busy;
    private boolean notifyingOpen;
    private boolean cancelHandled;
    private int asyncGeneration;

    private final AbstractAction cancelAction = new AbstractAction() {
        @Override
        public void actionPerformed(ActionEvent event) {
            if (isShowing()) {
                cancel();
            }
        }
    };

    private JLayeredPane layeredPane;
    private JRootPane rootPane;
    private JPanel overlay;
    private Component anchor;
    private final ComponentAdapter layeredResizeListener = new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent event) {
            hidePopover();
        }
    };
    private final ComponentAdapter anchorMoveListener = new ComponentAdapter() {
        @Override
        public void componentMoved(ComponentEvent event) {
            hidePopover();
        }

        @Override
        public void componentResized(ComponentEvent event) {
            hidePopover();
        }
    };

    /**
     * 通常通过 {@code SwingNext.confirmPopover()} 创建。
     */
    public JConfirmPopover() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());
        setFocusable(true);

        iconLabel = new JLabel();
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setVerticalAlignment(SwingConstants.CENTER);
        iconLabel.setFocusable(false);

        titleLabel = new JLabel();
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD,
                titleLabel.getFont().getSize2D() + 1f));

        messageLabel = new JLabel();
        errorLabel = new JLabel();
        errorLabel.setForeground(UIManager.getColor("Component.error.focusedBorderColor"));
        errorLabel.setVisible(false);

        cancelButton = new JButton(cancelText);
        cancelButton.setFocusable(true);
        cancelButton.putClientProperty(
                FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        cancelButton.addActionListener(event -> cancel());

        confirmButton = new JButton(confirmText);
        confirmButton.setFocusable(true);
        confirmButton.addActionListener(event -> confirm());

        busyBar = new JProgressBar();
        busyBar.setIndeterminate(true);
        busyBar.setBorderPainted(false);
        busyBar.setOpaque(false);
        busyBar.setVisible(false);
        busyBar.setPreferredSize(new Dimension(0, UIScale.scale(3)));

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx, hidemode 3", "[]8[grow,fill]", "[]"));
        header.setOpaque(false);
        int iconSize = UIScale.scale(24);
        header.add(iconLabel, "w " + iconSize + "!, h " + iconSize + "!");
        header.add(titleLabel, "growx");

        JPanel buttons = new JPanel(new MigLayout(
                "insets 0, fillx", "[grow]8[]8[]", "[]"));
        buttons.setOpaque(false);
        buttons.add(new JLabel(), "growx");
        buttons.add(cancelButton, "wmin " + UIScale.scale(64)
                + ", h " + UIScale.scale(30) + "!");
        buttons.add(confirmButton, "wmin " + UIScale.scale(84)
                + ", h " + UIScale.scale(30) + "!");

        JPanel content = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, hidemode 3", "[grow,fill]",
                "[]4[]4[]4[]4[]"));
        content.setOpaque(false);
        content.add(header, "growx");
        content.add(messageLabel, "growx");
        content.add(errorLabel, "growx");
        content.add(buttons, "growx");
        content.add(busyBar, "growx, h " + UIScale.scale(3) + "!");

        surface = new PopoverSurface();
        surface.add(content, BorderLayout.CENTER);
        add(surface);

        surface.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(ESCAPE_KEY, CANCEL_KEY);
        surface.getActionMap().put(CANCEL_KEY, cancelAction);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(ESCAPE_KEY, CANCEL_KEY);
        getActionMap().put(CANCEL_KEY, cancelAction);

        applyContent();
        applyStyle();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        // 窗口叠加层完全透明，只由 PopoverSurface 绘制圆角卡片、阴影和箭头。
    }

    @Override
    protected void paintBorder(Graphics graphics) {
        // 边框由 PopoverSurface 负责。
    }

    // ------------------------------------------------------------------
    // 公开 API
    // ------------------------------------------------------------------

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
        applyContent();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message == null ? "" : message;
        applyContent();
    }

    public String getConfirmText() {
        return confirmText;
    }

    public void setConfirmText(String confirmText) {
        this.confirmText = confirmText == null ? "" : confirmText;
        if (!busy) {
            confirmButton.setText(this.confirmText);
        }
    }

    public String getCancelText() {
        return cancelText;
    }

    public void setCancelText(String cancelText) {
        this.cancelText = cancelText == null ? "" : cancelText;
        cancelButton.setText(this.cancelText);
    }

    public boolean isDanger() {
        return danger;
    }

    public void setDanger(boolean danger) {
        this.danger = danger;
        applyStyle();
    }

    public boolean isShowIcon() {
        return showIcon;
    }

    public void setShowIcon(boolean showIcon) {
        this.showIcon = showIcon;
        applyStyle();
        applyContent();
    }

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
        applyStyle();
    }

    public Color getAccent() {
        return accent;
    }

    public void setAccent(Color accent) {
        this.accent = accent != null ? accent : DEFAULT_ACCENT;
        applyStyle();
    }

    public int getMaxWidth() {
        return maxWidth;
    }

    public void setMaxWidth(int maxWidth) {
        this.maxWidth = Math.max(180, maxWidth);
        applyContent();
    }

    public PopoverPlacement getPlacement() {
        return placement;
    }

    public void setPlacement(PopoverPlacement placement) {
        this.placement = placement != null ? placement : PopoverPlacement.AUTO;
    }

    public boolean isCloseOnConfirm() {
        return closeOnConfirm;
    }

    public void setCloseOnConfirm(boolean closeOnConfirm) {
        this.closeOnConfirm = closeOnConfirm;
    }

    public boolean isBusy() {
        return busy;
    }

    public void setOnConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
        this.onConfirmAsync = null;
    }

    public void setOnConfirmAsync(Supplier<CompletionStage<Void>> onConfirmAsync) {
        this.onConfirmAsync = onConfirmAsync;
        this.onConfirm = null;
    }

    public void setOnCancel(Runnable onCancel) {
        this.onCancel = onCancel;
    }

    public void setOnOpenChange(Consumer<Boolean> onOpenChange) {
        this.onOpenChange = onOpenChange;
    }

    /**
     * 相对锚点显示。
     *
     * @param anchor 锚点组件
     */
    public void show(Component anchor) {
        Objects.requireNonNull(anchor, "anchor");
        if (!anchor.isShowing()) {
            return;
        }
        JRootPane root = SwingUtilities.getRootPane(anchor);
        JLayeredPane layered = root != null ? root.getLayeredPane() : null;
        if (layered == null || layered.getWidth() <= 0 || layered.getHeight() <= 0) {
            return;
        }
        if (isShowing()) {
            hidePopover();
        }
        resetState();
        this.anchor = anchor;

        int gap = UIScale.scale(6);
        surface.setArrow(PopoverSurface.Arrow.TOP);
        Dimension size = getPreferredSize();
        Point anchorInLayer = SwingUtilities.convertPoint(anchor, 0, 0, layered);

        int below = layered.getHeight()
                - (anchorInLayer.y + anchor.getHeight()) - gap;
        int above = anchorInLayer.y - gap;
        PopoverPlacement actual = placement;
        if (actual == PopoverPlacement.AUTO) {
            if (below >= size.height) {
                actual = PopoverPlacement.BOTTOM;
            } else if (above >= size.height) {
                actual = PopoverPlacement.TOP;
            } else {
                actual = below >= above
                        ? PopoverPlacement.BOTTOM
                        : PopoverPlacement.TOP;
            }
        } else if (actual == PopoverPlacement.TOP
                && above < size.height && below >= size.height) {
            // 指定上方但空间不足时翻转，避免与锚点重叠
            actual = PopoverPlacement.BOTTOM;
        } else if (actual == PopoverPlacement.BOTTOM
                && below < size.height && above >= size.height) {
            actual = PopoverPlacement.TOP;
        }
        surface.setArrow(actual == PopoverPlacement.TOP
                ? PopoverSurface.Arrow.BOTTOM
                : PopoverSurface.Arrow.TOP);

        size = getPreferredSize();
        int x = anchorInLayer.x + (anchor.getWidth() - size.width) / 2;
        int y = actual == PopoverPlacement.BOTTOM
                ? anchorInLayer.y + anchor.getHeight() + gap
                : anchorInLayer.y - size.height - gap;

        x = Math.max(4, Math.min(x, layered.getWidth() - size.width - 4));
        y = Math.max(4, Math.min(y, layered.getHeight() - size.height - 4));

        surface.setArrowX(anchorInLayer.x + anchor.getWidth() / 2 - x);
        setBounds(x, y, size.width, size.height);

        ensureOverlay();
        overlay.setBounds(0, 0, layered.getWidth(), layered.getHeight());
        layered.add(overlay, Integer.valueOf(JLayeredPane.POPUP_LAYER - 1));
        layered.add(this, Integer.valueOf(JLayeredPane.POPUP_LAYER));
        layeredPane = layered;
        rootPane = root;
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(ESCAPE_KEY, CANCEL_KEY);
        rootPane.getActionMap().put(CANCEL_KEY, cancelAction);

        layered.addComponentListener(layeredResizeListener);
        anchor.addComponentListener(anchorMoveListener);

        super.setVisible(true);
        notifyOpen(true);
        revalidate();
        repaint();

        SwingUtilities.invokeLater(() -> {
            if (!isShowing()) {
                return;
            }
            if (danger) {
                cancelButton.requestFocusInWindow();
            } else {
                confirmButton.requestFocusInWindow();
            }
        });
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            if (layeredPane != null) {
                super.setVisible(true);
            }
        } else {
            hidePopover();
        }
    }

    private void hidePopover() {
        if (layeredPane == null && !isVisible()) {
            return;
        }
        JLayeredPane layered = layeredPane;
        Rectangle dirty = new Rectangle(getBounds());
        if (layered != null) {
            layered.remove(this);
            if (overlay != null) {
                layered.remove(overlay);
            }
            layered.removeComponentListener(layeredResizeListener);
            layered.revalidate();
        }
        if (anchor != null) {
            anchor.removeComponentListener(anchorMoveListener);
        }
        if (rootPane != null) {
            rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .remove(ESCAPE_KEY);
            rootPane.getActionMap().remove(CANCEL_KEY);
            rootPane = null;
        }
        layeredPane = null;
        super.setVisible(false);
        notifyOpen(false);
        Component invoker = anchor;
        anchor = null;
        if (invoker != null && invoker.isShowing()) {
            invoker.requestFocusInWindow();
        }

        if (layered != null && !dirty.isEmpty()) {
            // remove() 不一定会立即重绘被 Popover 覆盖的区域，某些 LAF 下会留下
            // 卡片/箭头的残影，直到窗口 resize 或其它重绘发生。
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
        if (invoker != null) {
            invoker.repaint();
        }
        repaint();
    }

    private void ensureOverlay() {
        if (overlay != null) {
            return;
        }
        overlay = new JPanel(null);
        overlay.setOpaque(false);
        overlay.setFocusable(false);
        overlay.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                hidePopover();
            }
        });
    }

    /**
     * 测试/截图用：准备内容但不真正弹出。
     */
    String errorTextForTest() {
        return errorLabel.getText();
    }

    void prepareForSnapshot() {
        resetState();
        surface.setArrow(PopoverSurface.Arrow.TOP);
        setSize(getPreferredSize());
        surface.setArrowX(getWidth() / 2);
    }

    // ------------------------------------------------------------------
    // 确认 / 取消
    // ------------------------------------------------------------------

    void confirm() {
        if (busy) {
            return;
        }
        hideError();
        if (onConfirmAsync != null) {
            startAsyncConfirm();
            return;
        }
        try {
            if (onConfirm != null) {
                onConfirm.run();
            }
            if (closeOnConfirm) {
                hidePopover();
            }
        } catch (RuntimeException ex) {
            showError(messageOf(ex));
        }
    }

    void cancel() {
        if (busy) {
            return;
        }
        fireCancel();
        hidePopover();
    }

    private void fireCancel() {
        if (cancelHandled) {
            return;
        }
        cancelHandled = true;
        if (onCancel != null) {
            onCancel.run();
        }
    }

    private void startAsyncConfirm() {
        int generation = ++asyncGeneration;
        busy = true;
        updateBusy();
        CompletionStage<Void> stage;
        try {
            stage = onConfirmAsync.get();
        } catch (RuntimeException ex) {
            busy = false;
            updateBusy();
            showError(messageOf(ex));
            return;
        }
        if (stage == null) {
            busy = false;
            updateBusy();
            showError("操作没有返回结果");
            return;
        }
        stage.whenComplete((ignored, error) -> SwingUtilities.invokeLater(() -> {
            if (generation != asyncGeneration) {
                return;
            }
            busy = false;
            updateBusy();
            if (error != null) {
                showError(messageOf(error));
            } else if (closeOnConfirm) {
                hidePopover();
            }
        }));
    }

    // ------------------------------------------------------------------
    // UI
    // ------------------------------------------------------------------

    private void resetState() {
        asyncGeneration++;
        busy = false;
        cancelHandled = false;
        hideError();
        cancelButton.setEnabled(true);
        confirmButton.setEnabled(true);
        confirmButton.setText(confirmText);
        busyBar.setVisible(false);
        applyContent();
        applyStyle();
        revalidate();
        repaint();
    }

    private void applyContent() {
        int textWidth = Math.max(100, maxWidth - (showIcon ? 44 : 0));
        titleLabel.setText(wrapHtml(title, textWidth, titleLabel, true));
        messageLabel.setText(message.isBlank() ? "" : wrapHtml(message, textWidth, messageLabel, false));
        messageLabel.setVisible(!message.isBlank());
        messageLabel.setForeground(UIManager.getColor("Label.foreground"));
        messageLabel.getAccessibleContext().setAccessibleName(message);
        getAccessibleContext().setAccessibleName(title);
        revalidate();
        repaint();
        if (isShowing()) {
            setSize(getPreferredSize());
        }
    }

    private void applyStyle() {
        Color color = danger ? DANGER : accent;
        Color hover = color.darker();
        confirmButton.putClientProperty(FlatClientProperties.STYLE,
                "background: " + hex(color)
                        + "; foreground: #ffffff"
                        + "; hoverBackground: " + hex(hover)
                        + "; pressedBackground: " + hex(hover.darker()));
        iconLabel.setVisible(showIcon);
        if (showIcon) {
            iconLabel.setForeground(color);
            iconLabel.setIcon(icon != null ? icon
                    : PopoverIcons.alert(UIScale.scale(22)));
        }
        getAccessibleContext().setAccessibleDescription(danger ? "危险操作确认" : "确认操作");
        revalidate();
        repaint();
    }

    private void updateBusy() {
        cancelButton.setEnabled(!busy);
        confirmButton.setEnabled(!busy);
        confirmButton.setText(busy ? "处理中…" : confirmText);
        busyBar.setVisible(busy);
        revalidate();
        repaint();
        if (isShowing()) {
            setSize(getPreferredSize());
        }
    }

    private void showError(String text) {
        int textWidth = Math.max(100, maxWidth - (showIcon ? 44 : 0));
        errorLabel.setText(text == null || text.isBlank()
                ? ""
                : wrapHtml(text, textWidth, errorLabel, false));
        errorLabel.setVisible(text != null && !text.isBlank());
        revalidate();
        repaint();
        if (isShowing()) {
            setSize(getPreferredSize());
        }
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }

    private void notifyOpen(boolean open) {
        if (notifyingOpen) {
            return;
        }
        notifyingOpen = true;
        try {
            if (onOpenChange != null) {
                onOpenChange.accept(open);
            }
        } finally {
            notifyingOpen = false;
        }
    }

    private static String wrapHtml(String text, int maxWidth, JLabel label, boolean bold) {
        if (text == null || text.isBlank()) {
            return "";
        }
        java.awt.FontMetrics metrics = label.getFontMetrics(label.getFont());
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            int lastSpace = -1;
            for (int i = 0; i < paragraph.length(); i++) {
                char c = paragraph.charAt(i);
                boolean closingPunctuation = isClosingPunctuation(c);
                if (!closingPunctuation && metrics.stringWidth(line.toString() + c) > maxWidth
                        && line.length() > 0) {
                    int breakAt = lastSpace > 0 ? lastSpace : line.length();
                    lines.add(line.substring(0, breakAt).stripTrailing());
                    String rest = line.substring(breakAt).stripLeading() + c;
                    line = new StringBuilder(rest);
                    lastSpace = -1;
                } else {
                    line.append(c);
                    if (c == ' ') {
                        lastSpace = line.length() - 1;
                    }
                }
            }
            if (line.length() > 0) {
                lines.add(line.toString());
            }
        }
        StringBuilder html = new StringBuilder("<html><body>");
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                html.append("<br>");
            }
            String escaped = lines.get(i).replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");
            html.append(bold ? "<b>" : "").append(escaped).append(bold ? "</b>" : "");
        }
        return html.append("</body></html>").toString();
    }

    private static boolean isClosingPunctuation(char c) {
        return "。，、；：！？）》】」』”’".indexOf(c) >= 0;
    }

    private static String messageOf(Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        String message = cause.getMessage();
        return message == null || message.isBlank()
                ? "操作失败"
                : "操作失败：" + message;
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }

    // ------------------------------------------------------------------
    // 表面绘制
    // ------------------------------------------------------------------

    private static final class PopoverSurface extends JPanel {

        enum Arrow {
            TOP, BOTTOM
        }

        private Arrow arrow = Arrow.TOP;
        private int arrowX;

        private PopoverSurface() {
            super(new BorderLayout());
            setOpaque(false);
            updateBorder();
        }

        void setArrow(Arrow arrow) {
            this.arrow = arrow;
            updateBorder();
        }

        void setArrowX(int arrowX) {
            this.arrowX = arrowX;
            repaint();
        }

        private void updateBorder() {
            setBorder(BorderFactory.createEmptyBorder(
                    PADDING + (arrow == Arrow.TOP ? ARROW : 0),
                    PADDING, PADDING + (arrow == Arrow.BOTTOM ? ARROW : 0), PADDING));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                int cardX = 2;
                int cardY = arrow == Arrow.TOP ? ARROW + 2 : 2;
                int cardWidth = width - 4;
                int cardHeight = height - cardY
                        - (arrow == Arrow.BOTTOM ? ARROW + 2 : 2);

                Color background = UIManager.getColor("Popup.background");
                if (background == null) {
                    background = UIManager.getColor("Panel.background");
                }
                if (background == null) {
                    background = Color.WHITE;
                }
                Color border = UIManager.getColor("Component.borderColor");
                if (border == null) {
                    border = new Color(0xCCCCCC);
                }

                g.setColor(new Color(0, 0, 0, 26));
                g.fill(new RoundRectangle2D.Double(
                        cardX + 1, cardY + 3, cardWidth, cardHeight, 12, 12));

                g.setColor(background);
                g.fill(new RoundRectangle2D.Double(
                        cardX, cardY, cardWidth, cardHeight, 12, 12));

                int arrowCenter = Math.max(cardX + 14,
                        Math.min(width - cardX - 14, arrowX));
                Path2D arrowShape = new Path2D.Double();
                if (arrow == Arrow.TOP) {
                    arrowShape.moveTo(arrowCenter - 6, cardY + 1);
                    arrowShape.lineTo(arrowCenter, 2);
                    arrowShape.lineTo(arrowCenter + 6, cardY + 1);
                } else {
                    arrowShape.moveTo(arrowCenter - 6, cardY + cardHeight - 1);
                    arrowShape.lineTo(arrowCenter, height - 2);
                    arrowShape.lineTo(arrowCenter + 6, cardY + cardHeight - 1);
                }
                arrowShape.closePath();
                g.setColor(background);
                g.fill(arrowShape);

                g.setColor(border);
                g.setStroke(new BasicStroke(1f));
                g.draw(new RoundRectangle2D.Double(
                        cardX + 0.5, cardY + 0.5, cardWidth - 1, cardHeight - 1, 12, 12));
                if (arrow == Arrow.TOP) {
                    g.drawLine(arrowCenter - 6, cardY, arrowCenter, 1);
                    g.drawLine(arrowCenter, 1, arrowCenter + 6, cardY);
                } else {
                    g.drawLine(arrowCenter - 6, cardY + cardHeight,
                            arrowCenter, height - 1);
                    g.drawLine(arrowCenter, height - 1,
                            arrowCenter + 6, cardY + cardHeight);
                }
            } finally {
                g.dispose();
            }
            super.paintComponent(graphics);
        }
    }
}
