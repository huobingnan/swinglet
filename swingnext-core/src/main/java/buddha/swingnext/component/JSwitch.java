package buddha.swingnext.component;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.accessibility.AccessibleAction;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.accessibility.AccessibleStateSet;
import javax.swing.AbstractAction;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 开关控件。
 *
 * <p>左侧可放图标，中间是标题和提示文字，右侧是开关轨道。点击整行、开关本身，
 * 或聚焦后按 Space / Enter 都可以切换。开关带短动画，状态变化通过
 * {@link ChangeListener} 和 {@link ActionListener} 通知。</p>
 *
 * <p>通常通过 {@code SwingNext.switchButton(...)} 创建：</p>
 * <pre>{@code
 * JSwitch notifications = SwingNext.switchButton("通知")
 *         .hint("接收桌面通知和声音提醒")
 *         .icon(bellIcon)
 *         .selected(true)
 *         .onChange(on -> status.setText(on ? "已开启" : "已关闭"))
 *         .build();
 * }</pre>
 */
public final class JSwitch extends JPanel {

    private static final Color DEFAULT_ACCENT = new Color(0x2563EB);
    private static final int TRACK_WIDTH = 42;
    private static final int TRACK_HEIGHT = 24;
    private static final int THUMB_INSET = 3;
    private static final int ANIMATION_MS = 150;

    private final JLabel iconLabel;
    private final JLabel titleLabel;
    private final JLabel hintLabel;
    private final JPanel textPanel;
    private final JPanel labelHolder;
    private final SwitchTrack track;
    private final List<ChangeListener> changeListeners = new CopyOnWriteArrayList<>();
    private final List<ActionListener> actionListeners = new CopyOnWriteArrayList<>();

    private String text;
    private String hint = "";
    private Font titleFont;
    private Font hintFont;
    private Icon icon;
    private Icon selectedIcon;
    private JComponent labelComponent;
    private boolean showLabel = true;
    private boolean showIcon = true;
    private Color accent = DEFAULT_ACCENT;
    private boolean selected;
    private float progress;
    private Timer animationTimer;
    private long animationStartNanos;
    private float animationFrom;
    private float animationTo;

    private final MouseAdapter mouseHandler = new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent event) {
            if (isEnabled()) {
                track.setHovered(true);
            }
        }

        @Override
        public void mouseExited(MouseEvent event) {
            track.setHovered(false);
        }

        @Override
        public void mousePressed(MouseEvent event) {
            if (isEnabled() && SwingUtilities.isLeftMouseButton(event)) {
                requestFocusInWindow();
            }
        }

        @Override
        public void mouseClicked(MouseEvent event) {
            if (isEnabled() && SwingUtilities.isLeftMouseButton(event)) {
                doClick();
            }
        }
    };

    /**
     * 创建无文字的开关。
     */
    public JSwitch() {
        this("");
    }

    /**
     * @param text 标题文字，可为空
     */
    public JSwitch(String text) {
        super(new MigLayout("insets 0, fillx, hidemode 3",
                "[]8[grow,fill]12[]", "[]"));
        this.text = text == null ? "" : text;

        setOpaque(false);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        titleFont = base != null ? base.deriveFont(Font.BOLD) : null;
        hintFont = base != null
                ? base.deriveFont(Math.max(1f, base.getSize2D() - 1f))
                : null;

        iconLabel = new JLabel();
        iconLabel.setHorizontalAlignment(JLabel.CENTER);
        iconLabel.setVerticalAlignment(JLabel.CENTER);
        iconLabel.setFocusable(false);

        titleLabel = new JLabel(this.text);
        if (titleFont != null) {
            titleLabel.setFont(titleFont);
        }
        titleLabel.setFocusable(false);

        hintLabel = new JLabel(hint);
        if (hintFont != null) {
            hintLabel.setFont(hintFont);
        }
        Color muted = UIManager.getColor("Label.disabledForeground");
        if (muted != null) {
            hintLabel.setForeground(muted);
        }
        hintLabel.setFocusable(false);

        textPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, hidemode 3", "[grow,fill]", "[]2[]"));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, "growx");
        textPanel.add(hintLabel, "growx");

        labelHolder = new JPanel(new BorderLayout());
        labelHolder.setOpaque(false);
        labelHolder.add(textPanel, BorderLayout.CENTER);

        track = new SwitchTrack();
        track.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        add(iconLabel, "w " + UIScale.scale(20) + "!, h " + UIScale.scale(20) + "!");
        add(labelHolder, "growx");
        add(track, "w " + UIScale.scale(TRACK_WIDTH) + "!, h "
                + UIScale.scale(TRACK_HEIGHT) + "!");

        setChildCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        installMouseHandlers();
        installKeyboardHandlers();
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                track.repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                track.repaint();
            }
        });

        updateTextVisibility();
        updateIcon();
    }

    // ------------------------------------------------------------------
    // 状态与文字
    // ------------------------------------------------------------------

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text == null ? "" : text;
        titleLabel.setText(this.text);
        updateTextVisibility();
        updateAccessibleText();
        revalidate();
        repaint();
    }

    public String getHint() {
        return hint;
    }

    /**
     * 设置标题下方的提示文字。
     *
     * @param hint 提示文字，空字符串表示隐藏
     */
    public void setHint(String hint) {
        this.hint = hint == null ? "" : hint;
        hintLabel.setText(this.hint);
        updateTextVisibility();
        updateAccessibleText();
        revalidate();
        repaint();
    }

    /**
     * 自定义前置标签组件，替代内建的标题/提示文字区域。
     *
     * @param labelComponent 自定义组件；null 恢复内建标题/提示
     */
    public void setLabelComponent(JComponent labelComponent) {
        if (this.labelComponent != null) {
            labelHolder.remove(this.labelComponent);
        }
        this.labelComponent = labelComponent;
        labelHolder.removeAll();
        if (labelComponent != null) {
            labelHolder.add(labelComponent, BorderLayout.CENTER);
            labelComponent.setEnabled(isEnabled());
            setChildCursor(labelComponent, getCursor());
            installMouseHandler(labelComponent);
        } else {
            labelHolder.add(textPanel, BorderLayout.CENTER);
        }
        updateTextVisibility();
        revalidate();
        repaint();
    }

    public JComponent getLabelComponent() {
        return labelComponent;
    }

    /**
     * 是否显示前置标签（内建标题/提示或自定义组件）。表单内可以关闭，
     * 由表单自身的字段标签承担标题。
     *
     * @param showLabel 是否显示
     */
    public void setShowLabel(boolean showLabel) {
        this.showLabel = showLabel;
        updateTextVisibility();
        revalidate();
        repaint();
    }

    public boolean isShowLabel() {
        return showLabel;
    }

    public boolean isShowIcon() {
        return showIcon;
    }

    public void setShowIcon(boolean showIcon) {
        this.showIcon = showIcon;
        updateIcon();
    }

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
        updateIcon();
    }

    public Icon getSelectedIcon() {
        return selectedIcon;
    }

    /**
     * 选中时替换左侧图标，可用于“铃铛/静音”这类状态图标。
     *
     * @param selectedIcon 选中态图标
     */
    public void setSelectedIcon(Icon selectedIcon) {
        this.selectedIcon = selectedIcon;
        updateIcon();
    }

    public Color getAccent() {
        return accent;
    }

    public void setAccent(Color accent) {
        this.accent = accent != null ? accent : DEFAULT_ACCENT;
        track.repaint();
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        if (this.selected == selected) {
            return;
        }
        this.selected = selected;
        updateIcon();
        animateTo(selected);
        fireChange();
    }

    /**
     * 切换选中状态；禁用时不生效。
     */
    public void toggle() {
        if (isEnabled()) {
            setSelected(!selected);
        }
    }

    /**
     * 模拟一次点击：切换状态并触发 ActionListener。
     */
    public void doClick() {
        if (!isEnabled()) {
            return;
        }
        setSelected(!selected);
        fireAction();
    }

    /**
     * 当前动画进度，0 表示完全关闭，1 表示完全打开。
     */
    float getProgress() {
        return progress;
    }

    // ------------------------------------------------------------------
    // 监听器
    // ------------------------------------------------------------------

    public void addChangeListener(ChangeListener listener) {
        changeListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeChangeListener(ChangeListener listener) {
        changeListeners.remove(listener);
    }

    public void addActionListener(ActionListener listener) {
        actionListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeActionListener(ActionListener listener) {
        actionListeners.remove(listener);
    }

    /**
     * 状态变化回调。参数为新状态。
     *
     * @param handler 回调
     */
    public void addChangeConsumer(Consumer<Boolean> handler) {
        Objects.requireNonNull(handler, "handler");
        addChangeListener(event -> handler.accept(isSelected()));
    }

    private void fireChange() {
        ChangeEvent event = new ChangeEvent(this);
        for (ChangeListener listener : changeListeners) {
            listener.stateChanged(event);
        }
    }

    private void fireAction() {
        ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "toggle");
        for (ActionListener listener : actionListeners) {
            listener.actionPerformed(event);
        }
    }

    // ------------------------------------------------------------------
    // 组件行为
    // ------------------------------------------------------------------

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        Cursor cursor = enabled
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor();
        setCursor(cursor);
        if (iconLabel != null) {
            setChildCursor(cursor);
            iconLabel.setEnabled(enabled);
            titleLabel.setEnabled(enabled);
            hintLabel.setEnabled(enabled);
            textPanel.setEnabled(enabled);
            labelHolder.setEnabled(enabled);
            if (labelComponent != null) {
                setEnabledRecursive(labelComponent, enabled);
            }
            track.setEnabled(enabled);
            Color muted = UIManager.getColor("Label.disabledForeground");
            titleLabel.setForeground(enabled ? getForeground() : muted);
            hintLabel.setForeground(muted);
            track.repaint();
        }
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (titleLabel != null && font != null) {
            titleFont = font.deriveFont(Font.BOLD);
            hintFont = font.deriveFont(Math.max(1f, font.getSize2D() - 1f));
            titleLabel.setFont(titleFont);
            hintLabel.setFont(text.isBlank() ? titleFont : hintFont);
            revalidate();
        }
    }

    @Override
    public void setForeground(Color foreground) {
        super.setForeground(foreground);
        if (titleLabel != null) {
            titleLabel.setForeground(foreground);
        }
    }

    @Override
    public void removeNotify() {
        stopAnimation();
        super.removeNotify();
    }

    private void setChildCursor(Cursor cursor) {
        if (iconLabel == null) {
            return;
        }
        iconLabel.setCursor(cursor);
        titleLabel.setCursor(cursor);
        hintLabel.setCursor(cursor);
        textPanel.setCursor(cursor);
        labelHolder.setCursor(cursor);
        if (labelComponent != null) {
            setChildCursor(labelComponent, cursor);
        }
        track.setCursor(cursor);
    }

    private static void setChildCursor(Component component, Cursor cursor) {
        component.setCursor(cursor);
        if (component instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                setChildCursor(child, cursor);
            }
        }
    }

    private static void setEnabledRecursive(Component component, boolean enabled) {
        component.setEnabled(enabled);
        if (component instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                setEnabledRecursive(child, enabled);
            }
        }
    }

    private void installMouseHandlers() {
        addMouseListener(mouseHandler);
        iconLabel.addMouseListener(mouseHandler);
        titleLabel.addMouseListener(mouseHandler);
        hintLabel.addMouseListener(mouseHandler);
        textPanel.addMouseListener(mouseHandler);
        labelHolder.addMouseListener(mouseHandler);
        track.addMouseListener(mouseHandler);
    }

    private void installMouseHandler(Component component) {
        component.addMouseListener(mouseHandler);
        if (component instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                installMouseHandler(child);
            }
        }
    }

    private void installKeyboardHandlers() {
        getInputMap(WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggleSwitch");
        getInputMap(WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "toggleSwitch");
        getActionMap().put("toggleSwitch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                doClick();
            }
        });
    }

    private void updateTextVisibility() {
        titleLabel.setVisible(!text.isBlank());
        hintLabel.setVisible(!hint.isBlank());
        boolean builtInVisible = labelComponent == null
                && (!text.isBlank() || !hint.isBlank());
        textPanel.setVisible(builtInVisible);
        if (labelComponent != null) {
            labelComponent.setVisible(showLabel);
        }
        labelHolder.setVisible(showLabel && (labelComponent != null || builtInVisible));
        if (hintFont != null) {
            hintLabel.setFont(text.isBlank() ? titleFont : hintFont);
        }
        updateAccessibleText();
    }

    private void updateIcon() {
        Icon activeIcon = selected && selectedIcon != null ? selectedIcon : icon;
        iconLabel.setIcon(activeIcon);
        iconLabel.setVisible(showIcon && activeIcon != null);
        revalidate();
    }

    private void updateAccessibleText() {
        getAccessibleContext().setAccessibleName(text.isBlank() ? "开关" : text);
        getAccessibleContext().setAccessibleDescription(hint.isBlank() ? null : hint);
    }

    private void animateTo(boolean on) {
        float target = on ? 1f : 0f;
        if (!isShowing() || !isDisplayable()) {
            stopAnimation();
            progress = target;
            track.repaint();
            return;
        }
        animationFrom = progress;
        animationTo = target;
        animationStartNanos = System.nanoTime();
        if (animationTimer == null) {
            animationTimer = new Timer(16, event -> tickAnimation());
        }
        animationTimer.start();
    }

    private void tickAnimation() {
        long elapsed = System.nanoTime() - animationStartNanos;
        float ratio = Math.min(1f, elapsed / (ANIMATION_MS * 1_000_000f));
        float eased = easeOut(ratio);
        progress = animationFrom + (animationTo - animationFrom) * eased;
        track.repaint();
        if (ratio >= 1f) {
            progress = animationTo;
            stopAnimation();
            track.repaint();
        }
    }

    private static float easeOut(float value) {
        float inverse = 1f - value;
        return 1f - inverse * inverse * inverse;
    }

    private void stopAnimation() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
    }

    // ------------------------------------------------------------------
    // 可访问性
    // ------------------------------------------------------------------

    private AccessibleContext accessibleContext;

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJSwitch();
        }
        return accessibleContext;
    }

    protected class AccessibleJSwitch extends AccessibleJPanel implements AccessibleAction {

        @Override
        public AccessibleRole getAccessibleRole() {
            return AccessibleRole.CHECK_BOX;
        }

        @Override
        public AccessibleStateSet getAccessibleStateSet() {
            AccessibleStateSet states = super.getAccessibleStateSet();
            if (selected) {
                states.add(AccessibleState.CHECKED);
            }
            return states;
        }

        @Override
        public AccessibleAction getAccessibleAction() {
            return this;
        }

        @Override
        public int getAccessibleActionCount() {
            return 1;
        }

        @Override
        public String getAccessibleActionDescription(int index) {
            return index == 0 ? "切换" : null;
        }

        @Override
        public boolean doAccessibleAction(int index) {
            if (index != 0 || !isEnabled()) {
                return false;
            }
            doClick();
            return true;
        }
    }

    // ------------------------------------------------------------------
    // 轨道绘制
    // ------------------------------------------------------------------

    private final class SwitchTrack extends JComponent {

        private boolean hovered;

        private SwitchTrack() {
            setOpaque(false);
            setFocusable(false);
        }

        void setHovered(boolean hovered) {
            this.hovered = hovered;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(UIScale.scale(TRACK_WIDTH), UIScale.scale(TRACK_HEIGHT));
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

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
                int trackHeight = Math.min(height, UIScale.scale(TRACK_HEIGHT));
                int trackY = (height - trackHeight) / 2;

                boolean dark = FlatLaf.isLafDark();
                Color offColor = dark ? new Color(0x4B5563) : new Color(0xD1D5DB);
                Color onColor = isEnabled() ? accent : blend(accent, background(), 0.45f);
                Color color = blend(offColor, onColor, progress);
                if (hovered && isEnabled()) {
                    color = dark ? brighten(color, 0.08f) : darken(color, 0.08f);
                }
                if (!isEnabled()) {
                    color = dark ? new Color(0x374151) : new Color(0xE5E7EB);
                }

                int arc = trackHeight;
                g.setColor(color);
                g.fill(new RoundRectangle2D.Double(
                        1, trackY, width - 2, trackHeight, arc, arc));

                if (JSwitch.this.isFocusOwner()) {
                    g.setColor(new Color(accent.getRed(), accent.getGreen(),
                            accent.getBlue(), 110));
                    g.setStroke(new BasicStroke(UIScale.scale(2f)));
                    g.draw(new RoundRectangle2D.Double(
                            1, trackY + 1, width - 3, trackHeight - 2,
                            arc, arc));
                }

                int inset = UIScale.scale(THUMB_INSET);
                int thumbSize = trackHeight - inset * 2;
                int travel = width - inset * 2 - thumbSize;
                double thumbX = inset + travel * Math.max(0f, Math.min(1f, progress));
                double thumbY = trackY + (trackHeight - thumbSize) / 2.0;

                g.setColor(new Color(0, 0, 0, 32));
                g.fill(new Ellipse2D.Double(
                        thumbX, thumbY + 1, thumbSize, thumbSize));

                Color thumbColor = isEnabled()
                        ? Color.WHITE
                        : (dark ? new Color(0x9CA3AF) : new Color(0xF9FAFB));
                g.setColor(thumbColor);
                g.fill(new Ellipse2D.Double(thumbX, thumbY, thumbSize, thumbSize));
            } finally {
                g.dispose();
            }
        }

        private Color background() {
            Color background = getBackground();
            return background != null ? background : Color.WHITE;
        }
    }

    private static Color blend(Color from, Color to, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        int red = Math.round(from.getRed() + (to.getRed() - from.getRed()) * r);
        int green = Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * r);
        int blue = Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * r);
        return new Color(red, green, blue);
    }

    private static Color darken(Color color, float amount) {
        return blend(color, Color.BLACK, amount);
    }

    private static Color brighten(Color color, float amount) {
        return blend(color, Color.WHITE, amount);
    }
}
