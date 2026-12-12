package buddha.swingnext.component;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;

/**
 * 宽度不足时用省略号截断文本的标签。
 *
 * <p>只处理纯文本；文本完整内容仍保留在 {@link #getText()} 中，便于 tooltip 和读屏使用。</p>
 */
final class EllipsisLabel extends JLabel {

    EllipsisLabel(String text) {
        super(text);
        setMinimumSize(new java.awt.Dimension(0, 0));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        String text = getText();
        if (text == null || text.isEmpty()) {
            super.paintComponent(graphics);
            return;
        }

        FontMetrics metrics = graphics.getFontMetrics(getFont());
        int available = getWidth() - getInsets().left - getInsets().right;
        if (metrics.stringWidth(text) <= available) {
            super.paintComponent(graphics);
            return;
        }

        String displayed = ellipsize(text, metrics, available);
        Color color = isEnabled()
                ? getForeground()
                : UIManager.getColor("Label.disabledForeground");
        graphics.setColor(color != null ? color : Color.DARK_GRAY);
        graphics.setFont(getFont());

        int textWidth = metrics.stringWidth(displayed);
        int x = getInsets().left;
        if (getHorizontalAlignment() == SwingConstants.CENTER) {
            x = (getWidth() - textWidth) / 2;
        } else if (getHorizontalAlignment() == SwingConstants.RIGHT) {
            x = getWidth() - getInsets().right - textWidth;
        }
        int y = getInsets().top
                + (getHeight() - getInsets().top - getInsets().bottom - metrics.getHeight()) / 2
                + metrics.getAscent();
        graphics.drawString(displayed, x, y);
    }

    private static String ellipsize(String text, FontMetrics metrics, int available) {
        String ellipsis = "...";
        int ellipsisWidth = metrics.stringWidth(ellipsis);
        if (available <= ellipsisWidth) {
            return "";
        }
        int end = text.length();
        while (end > 0 && metrics.stringWidth(text.substring(0, end)) + ellipsisWidth > available) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }
}
