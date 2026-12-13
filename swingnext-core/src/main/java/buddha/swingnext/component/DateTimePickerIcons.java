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
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 日期时间选择器的矢量图标。
 */
final class DateTimePickerIcons {

    private DateTimePickerIcons() {
    }

    static Icon chevronLeft(int size) {
        return new VectorIcon(size, (g, w, h) -> chevron(g, w, h, true));
    }

    static Icon chevronRight(int size) {
        return new VectorIcon(size, (g, w, h) -> chevron(g, w, h, false));
    }

    static Icon calendar(int size) {
        return new VectorIcon(size, DateTimePickerIcons::calendar);
    }

    static Icon clock(int size) {
        return new VectorIcon(size, DateTimePickerIcons::clock);
    }

    private static void chevron(Graphics2D g, int width, int height, boolean left) {
        g.setStroke(new BasicStroke(Math.max(1.5f, width * 0.12f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D path = new Path2D.Double();
        if (left) {
            path.moveTo(width * 0.62, height * 0.25);
            path.lineTo(width * 0.38, height * 0.50);
            path.lineTo(width * 0.62, height * 0.75);
        } else {
            path.moveTo(width * 0.38, height * 0.25);
            path.lineTo(width * 0.62, height * 0.50);
            path.lineTo(width * 0.38, height * 0.75);
        }
        g.draw(path);
    }

    private static void calendar(Graphics2D g, int width, int height) {
        g.setStroke(new BasicStroke(Math.max(1.2f, width * 0.08f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new RoundRectangle2D.Double(width * 0.15, height * 0.20,
                width * 0.70, height * 0.65, width * 0.10, width * 0.10));
        g.drawLine((int) (width * 0.15), (int) (height * 0.38),
                (int) (width * 0.85), (int) (height * 0.38));
        g.drawLine((int) (width * 0.34), (int) (height * 0.12),
                (int) (width * 0.34), (int) (height * 0.28));
        g.drawLine((int) (width * 0.66), (int) (height * 0.12),
                (int) (width * 0.66), (int) (height * 0.28));
        g.fill(new Ellipse2D.Double(width * 0.32, height * 0.48, width * 0.08, height * 0.08));
        g.fill(new Ellipse2D.Double(width * 0.58, height * 0.48, width * 0.08, height * 0.08));
    }

    private static void clock(Graphics2D g, int width, int height) {
        g.setStroke(new BasicStroke(Math.max(1.2f, width * 0.08f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(width * 0.15, height * 0.15,
                width * 0.70, height * 0.70));
        g.drawLine((int) (width * 0.50), (int) (height * 0.50),
                (int) (width * 0.50), (int) (height * 0.28));
        g.drawLine((int) (width * 0.50), (int) (height * 0.50),
                (int) (width * 0.68), (int) (height * 0.58));
    }

    private interface Painter {
        void paint(Graphics2D graphics, int width, int height);
    }

    private static final class VectorIcon implements Icon {

        private final int size;
        private final Painter painter;

        private VectorIcon(int size, Painter painter) {
            this.size = size;
            this.painter = painter;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color color;
                if (component != null) {
                    color = component.isEnabled()
                            ? component.getForeground()
                            : UIManager.getColor("Label.disabledForeground");
                } else {
                    color = UIManager.getColor("Label.foreground");
                }
                g.setColor(color != null ? color : Color.DARK_GRAY);
                painter.paint(g, size, size);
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
