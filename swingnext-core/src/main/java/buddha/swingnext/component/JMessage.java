package buddha.swingnext.component;

import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.Icon;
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
 * 轻量全局消息。
 *
 * <p>窗口顶部居中显示，图标 + 单行/自动换行文字，默认 3 秒自动消失；
 * 不阻塞操作，不包含标题和操作按钮。通常通过 {@code SwingNext.message(...)} 创建：</p>
 *
 * <pre>{@code
 * JMessage message = SwingNext.message("This is a success message")
 *         .success()
 *         .duration(Duration.ofSeconds(3))
 *         .show(frame);
 *
 * message.close();
 * }</pre>
 */
public final class JMessage extends JPanel {

    private final MessageType type;
    private final String text;
    private final long durationMillis;
    private final Runnable onClose;
    private final JLabel iconLabel;
    private final JLabel textLabel;
    private final MessageIcons.SpinnerIcon spinnerIcon;
    private Timer durationTimer;
    private Timer spinnerTimer;
    private boolean closed;

    /**
     * 通常通过 {@code SwingNext.message(...)} 创建。
     */
    public JMessage(MessageType type, String text, long durationMillis, Runnable onClose) {
        super(new MigLayout("insets 10 14, fillx", "[18!]8[grow,fill]", "[]"));
        this.type = type != null ? type : MessageType.INFO;
        this.text = text == null ? "" : text;
        this.durationMillis = Math.max(0, durationMillis);
        this.onClose = onClose;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());

        Icon icon = MessageIcons.icon(this.type);
        spinnerIcon = icon instanceof MessageIcons.SpinnerIcon spinner ? spinner : null;
        iconLabel = new JLabel(icon);
        iconLabel.setVerticalAlignment(JLabel.CENTER);
        iconLabel.setFocusable(false);

        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        textLabel = new JLabel();
        textLabel.setFont(base);
        textLabel.setForeground(UIManager.getColor("Label.foreground"));
        textLabel.setFocusable(false);
        textLabel.setText(wrapHtml(this.text, 420, textLabel));

        add(iconLabel, "aligny center");
        add(textLabel, "growx, aligny center");

        getAccessibleContext().setAccessibleName(this.text);
    }

    // ------------------------------------------------------------------
    // API
    // ------------------------------------------------------------------

    public MessageType getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public long getDurationMillis() {
        return durationMillis;
    }

    public boolean isClosed() {
        return closed;
    }

    public JMessage show(Window window) {
        MessageCenter.show(this, window);
        return this;
    }

    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        if (durationTimer != null) {
            durationTimer.stop();
        }
        if (spinnerTimer != null) {
            spinnerTimer.stop();
        }
        if (onClose != null) {
            onClose.run();
        }
        MessageCenter.remove(this);
    }

    void start() {
        if (closed) {
            return;
        }
        if (durationMillis > 0) {
            int delay = (int) Math.min(Integer.MAX_VALUE, durationMillis);
            durationTimer = new Timer(delay, event -> close());
            durationTimer.setRepeats(false);
            durationTimer.start();
        }
        if (spinnerIcon != null) {
            spinnerTimer = new Timer(50, event -> {
                spinnerIcon.advance();
                iconLabel.repaint();
            });
            spinnerTimer.start();
        }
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
            g.setColor(new Color(0, 0, 0, 24));
            g.fill(new RoundRectangle2D.Double(2, 3, width - 4, height - 5, 10, 10));
            g.setColor(background);
            g.fill(new RoundRectangle2D.Double(1, 1, width - 2, height - 4, 10, 10));
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(1.5, 1.5, width - 3, height - 5, 10, 10));
        } finally {
            g.dispose();
        }
    }

    private static String wrapHtml(String text, int maxWidth, JLabel label) {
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
            html.append(escaped);
        }
        return html.append("</body></html>").toString();
    }

    private static boolean isClosingPunctuation(char c) {
        return "。，、；：！？）》】」』”’".indexOf(c) >= 0;
    }
}
