package buddha.swingnext.component;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;

/**
 * 消息类型图标。
 */
final class MessageIcons {

    private MessageIcons() {
    }

    static Icon icon(MessageType type) {
        return type == MessageType.LOADING ? new SpinnerIcon() : new TypeIcon(type);
    }

    private record TypeIcon(MessageType type) implements Icon {

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int size = getIconWidth();
                Color color = type.getColor();
                g.setColor(color);
                g.fillOval(1, 1, size - 2, size - 2);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(Math.max(1.4f, size * 0.10f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (type) {
                    case SUCCESS -> {
                        Path2D check = new Path2D.Double();
                        check.moveTo(size * 0.28, size * 0.52);
                        check.lineTo(size * 0.44, size * 0.68);
                        check.lineTo(size * 0.74, size * 0.34);
                        g.draw(check);
                    }
                    case ERROR -> {
                        g.drawLine((int) (size * 0.34), (int) (size * 0.34),
                                (int) (size * 0.66), (int) (size * 0.66));
                        g.drawLine((int) (size * 0.66), (int) (size * 0.34),
                                (int) (size * 0.34), (int) (size * 0.66));
                    }
                    case WARNING -> {
                        g.fillRoundRect((int) (size * 0.455), (int) (size * 0.25),
                                Math.max(2, (int) (size * 0.09)), (int) (size * 0.32),
                                (int) (size * 0.09), (int) (size * 0.09));
                        g.fillOval((int) (size * 0.45), (int) (size * 0.66),
                                Math.max(2, (int) (size * 0.10)),
                                Math.max(2, (int) (size * 0.10)));
                    }
                    default -> {
                        g.fillRoundRect((int) (size * 0.465), (int) (size * 0.27),
                                Math.max(2, (int) (size * 0.08)), (int) (size * 0.34),
                                (int) (size * 0.08), (int) (size * 0.08));
                        g.fillOval((int) (size * 0.455), (int) (size * 0.68),
                                Math.max(2, (int) (size * 0.09)),
                                Math.max(2, (int) (size * 0.09)));
                    }
                }
            } finally {
                g.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }

    static final class SpinnerIcon implements Icon {

        private int phase;

        void advance() {
            phase = (phase + 30) % 360;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int size = getIconWidth();
                g.setColor(new Color(0xDBEAFE));
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g.draw(new Arc2D.Double(2, 2, size - 4, size - 4, 0, 360, Arc2D.OPEN));
                g.setColor(MessageType.LOADING.getColor());
                g.draw(new Arc2D.Double(2, 2, size - 4, size - 4, phase, 100, Arc2D.OPEN));
            } finally {
                g.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }
}
