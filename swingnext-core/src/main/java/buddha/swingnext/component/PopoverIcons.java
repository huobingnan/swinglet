package buddha.swingnext.component;

import javax.swing.Icon;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/**
 * Popover 使用的矢量图标。
 */
final class PopoverIcons {

    private PopoverIcons() {
    }

    static Icon alert(int size) {
        return new AlertIcon(size);
    }

    private record AlertIcon(int size) implements Icon {

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color color = component != null && component.isEnabled()
                        ? component.getForeground()
                        : UIManager.getColor("Label.disabledForeground");
                if (color == null) {
                    color = Color.GRAY;
                }
                g.setColor(color);
                g.setStroke(new BasicStroke(Math.max(1.4f, size * 0.09f)));
                double inset = size * 0.10;
                g.draw(new Ellipse2D.Double(inset, inset,
                        size - inset * 2, size - inset * 2));
                g.fill(new java.awt.geom.RoundRectangle2D.Double(
                        size * 0.465, size * 0.27, size * 0.07, size * 0.32,
                        size * 0.07, size * 0.07));
                g.fill(new Ellipse2D.Double(
                        size * 0.455, size * 0.67, size * 0.09, size * 0.09));
            } finally {
                g.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
