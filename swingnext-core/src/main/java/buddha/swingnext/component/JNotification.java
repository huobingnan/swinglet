package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 通知卡片。
 *
 * <p>支持类型图标、标题、正文、关闭按钮、可选操作按钮、自动关闭进度和手动关闭。
 * 通常通过 {@code SwingNext.notification(...)} 创建：</p>
 *
 * <pre>{@code
 * JNotification notification = SwingNext.notification("保存成功")
 *         .message("用户资料已更新")
 *         .success()
 *         .timeout(Duration.ofSeconds(4))
 *         .show(frame);
 *
 * notification.close();
 * }</pre>
 */
public final class JNotification extends JPanel {

    private final NotificationType type;
    private final String title;
    private final String message;
    private final int width;
    private final long timeoutMillis;
    private final String actionText;
    private final Runnable action;
    private final boolean closeOnAction;
    private final Runnable onClose;

    private final JLabel iconLabel;
    private final JLabel titleLabel;
    private final JLabel messageLabel;
    private final JButton actionButton;
    private final JButton closeButton;

    private long remainingMillis;
    private long lastTickNanos;
    private Timer timeoutTimer;
    private boolean closed;

    /**
     * 通常通过 {@code SwingNext.notification(...)} 创建。
     */
    public JNotification(NotificationType type, String title, String message, int width,
                         long timeoutMillis, String actionText, Runnable action,
                         boolean closeOnAction, Runnable onClose) {
        super(new MigLayout("insets 16, fillx, wrap 3",
                "[24!]10[grow,fill]8[24!]", "[]6[]6[]"));
        this.type = type != null ? type : NotificationType.INFO;
        this.title = title == null ? "" : title;
        this.message = message == null ? "" : message;
        this.width = Math.max(260, width);
        this.timeoutMillis = Math.max(0, timeoutMillis);
        this.actionText = actionText == null ? "" : actionText;
        this.action = action;
        this.closeOnAction = closeOnAction;
        this.onClose = onClose;
        this.remainingMillis = this.timeoutMillis;

        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());

        iconLabel = new JLabel(NotificationIcons.icon(this.type));
        iconLabel.setVerticalAlignment(JLabel.TOP);
        iconLabel.setFocusable(false);

        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        Font titleFont = base.deriveFont(Font.BOLD, base.getSize2D() + 1f);
        Color muted = UIManager.getColor("Label.disabledForeground");
        if (muted == null) {
            muted = new Color(0x6B7280);
        }

        titleLabel = new JLabel();
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(UIManager.getColor("Label.foreground"));
        titleLabel.setFocusable(false);

        messageLabel = new JLabel();
        messageLabel.setFont(base);
        messageLabel.setForeground(muted);
        messageLabel.setFocusable(false);

        closeButton = new JButton("×");
        closeButton.setFont(base.deriveFont(Font.PLAIN, base.getSize2D() + 4f));
        closeButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
        closeButton.setToolTipText("关闭");
        closeButton.putClientProperty(
                FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        closeButton.addActionListener(event -> close());

        actionButton = new JButton();
        actionButton.setFont(base);
        actionButton.setForeground(this.type.getColor());
        actionButton.setHorizontalAlignment(JButton.LEFT);
        actionButton.putClientProperty(
                FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        actionButton.putClientProperty(FlatClientProperties.STYLE,
                "foreground: " + hex(this.type.getColor()));
        actionButton.addActionListener(event -> {
            if (action != null) {
                action.run();
            }
            if (closeOnAction) {
                close();
            }
        });

        add(iconLabel, "aligny top");
        add(titleLabel, "growx, aligny top");
        add(closeButton, "w 24!, h 24!, aligny top");
        if (!this.message.isBlank()) {
            add(messageLabel, "span 3, growx");
        }
        if (action != null && !this.actionText.isBlank()) {
            actionButton.setText(this.actionText);
            add(actionButton, "span 3, growx, alignx left");
        } else {
            actionButton.setVisible(false);
        }

        titleLabel.setText(wrapHtml(this.title,
                Math.max(80, this.width - 96), titleLabel, true));
        messageLabel.setText(wrapHtml(this.message,
                Math.max(80, this.width - 32), messageLabel, false));
        titleLabel.setVisible(!this.title.isBlank());
        messageLabel.setVisible(!this.message.isBlank());

        Dimension preferred = super.getPreferredSize();
        setPreferredSize(new Dimension(this.width, preferred.height));
        getAccessibleContext().setAccessibleName(
                this.title.isBlank() ? this.message : this.title);
        getAccessibleContext().setAccessibleDescription(this.message);
    }

    // ------------------------------------------------------------------
    // API
    // ------------------------------------------------------------------

    public NotificationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public int getWidthValue() {
        return width;
    }

    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    public boolean isClosed() {
        return closed;
    }

    /**
     * 在指定窗口显示当前通知。
     *
     * @param window 窗口
     * @return {@code this}
     */
    public JNotification show(Window window) {
        NotificationCenter.show(this, window);
        return this;
    }

    /**
     * 关闭通知并触发 onClose。
     */
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        if (timeoutTimer != null) {
            timeoutTimer.stop();
        }
        if (onClose != null) {
            onClose.run();
        }
        NotificationCenter.remove(this);
    }

    void start() {
        if (closed || timeoutMillis <= 0) {
            return;
        }
        remainingMillis = timeoutMillis;
        lastTickNanos = System.nanoTime();
        timeoutTimer = new Timer(50, event -> tick());
        timeoutTimer.start();
        repaint();
    }

    private void tick() {
        if (closed) {
            return;
        }
        long now = System.nanoTime();
        long elapsed = Math.max(0, (now - lastTickNanos) / 1_000_000L);
        lastTickNanos = now;
        remainingMillis -= elapsed;
        if (remainingMillis <= 0) {
            close();
            return;
        }
        repaint();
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

            Color background = UIManager.getColor("Panel.background");
            if (background == null) {
                background = Color.WHITE;
            }
            Color border = FlatLaf.isLafDark()
                    ? new Color(0x3F3F46)
                    : new Color(0xE5E7EB);

            g.setColor(new Color(0, 0, 0, 26));
            g.fill(new RoundRectangle2D.Double(2, 3, width - 4, height - 5, 12, 12));
            g.setColor(background);
            g.fill(new RoundRectangle2D.Double(1, 1, width - 2, height - 4, 12, 12));
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(1.5, 1.5, width - 3, height - 5, 12, 12));

            if (timeoutMillis > 0 && !closed) {
                int progress = (int) Math.round((width - 4)
                        * Math.max(0.0, Math.min(1.0,
                        remainingMillis / (double) timeoutMillis)));
                if (progress > 0) {
                    g.setColor(type.getColor());
                    g.fillRoundRect(2, height - 6, progress, 3, 3, 3);
                }
            }
        } finally {
            g.dispose();
        }
    }

    private static String wrapHtml(String text, int maxWidth, JLabel label, boolean bold) {
        if (text == null || text.isBlank()) {
            return "";
        }
        FontMetrics metrics = label.getFontMetrics(label.getFont());
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\\n", -1)) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            int lastSpace = -1;
            for (int i = 0; i < paragraph.length(); i++) {
                char c = paragraph.charAt(i);
                if (metrics.stringWidth(line.toString() + c) > maxWidth
                        && line.length() > 0 && !isClosingPunctuation(c)) {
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
            html.append(bold ? "<b>" : "").append(escaped)
                    .append(bold ? "</b>" : "");
        }
        return html.append("</body></html>").toString();
    }

    private static boolean isClosingPunctuation(char c) {
        return "。，、；：！？）》】」』”’".indexOf(c) >= 0;
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }
}
