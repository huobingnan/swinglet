package buddha.swingnext.component;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.UIManager;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * 音频播放器的矢量图标与封面占位图。
 *
 * <p>图标在绘制时读取组件前景色，因此亮暗主题和禁用态会自动跟随，不依赖固定 PNG。</p>
 */
final class AudioIcons {

    private AudioIcons() {
    }

    static Icon play(int size) {
        return new VectorIcon(size, AudioIcons::paintPlay);
    }

    static Icon pause(int size) {
        return new VectorIcon(size, AudioIcons::paintPause);
    }

    static Icon stop(int size) {
        return new VectorIcon(size, AudioIcons::paintStop);
    }

    static Icon volume(int size) {
        return new VectorIcon(size, AudioIcons::paintVolume);
    }

    static Icon mute(int size) {
        return new VectorIcon(size, AudioIcons::paintMute);
    }

    static Icon retry(int size) {
        return new VectorIcon(size, AudioIcons::paintRetry);
    }

    static Icon repeat(int size) {
        return new VectorIcon(size, AudioIcons::paintRepeat);
    }

    /**
     * 封面占位图：圆角浅色块 + 音符。
     *
     * @param size 边长
     * @param arc  圆角
     * @return 图标
     */
    static Icon artworkPlaceholder(int size, int arc) {
        return new Icon() {
            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g = (Graphics2D) graphics.create();
                try {
                    g.translate(x, y);
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    Color border = UIManager.getColor("Component.borderColor");
                    if (border == null) {
                        border = new Color(0xCCCCCC);
                    }
                    g.setColor(new Color(border.getRed(), border.getGreen(), border.getBlue(), 60));
                    g.fill(new RoundRectangle2D.Double(0, 0, size, size, arc, arc));

                    Color foreground = component == null
                            ? UIManager.getColor("Label.disabledForeground")
                            : component.getForeground();
                    if (foreground == null) {
                        foreground = Color.GRAY;
                    }
                    g.setColor(foreground);
                    paintMusicNote(g, size);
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
        };
    }

    /**
     * 把封面缩放/裁切为圆角正方形。
     *
     * @param image 图片，可为 {@code null}
     * @param size  边长
     * @param arc   圆角
     * @return 图标
     */
    static Icon artwork(Image image, int size, int arc) {
        if (image == null) {
            return artworkPlaceholder(size, arc);
        }
        int width = image.getWidth(null);
        int height = image.getHeight(null);
        if (width <= 0 || height <= 0) {
            return artworkPlaceholder(size, arc);
        }

        BufferedImage buffered = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = buffered.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setComposite(AlphaComposite.Src);
            g.setClip(new RoundRectangle2D.Double(0, 0, size, size, arc, arc));
            double scale = Math.max(size / (double) width, size / (double) height);
            int drawWidth = (int) Math.ceil(width * scale);
            int drawHeight = (int) Math.ceil(height * scale);
            g.drawImage(image, (size - drawWidth) / 2, (size - drawHeight) / 2,
                    drawWidth, drawHeight, null);
        } finally {
            g.dispose();
        }
        return new ImageIcon(buffered);
    }

    private static void paintPlay(Graphics2D g, int width, int height) {
        Path2D path = new Path2D.Double();
        path.moveTo(width * 0.30, height * 0.19);
        path.lineTo(width * 0.30, height * 0.81);
        path.lineTo(width * 0.79, height * 0.50);
        path.closePath();
        g.fill(path);
    }

    private static void paintPause(Graphics2D g, int width, int height) {
        double barWidth = width * 0.17;
        double barHeight = height * 0.60;
        double y = (height - barHeight) / 2;
        g.fill(new RoundRectangle2D.Double(width * 0.29, y, barWidth, barHeight,
                barWidth * 0.5, barWidth * 0.5));
        g.fill(new RoundRectangle2D.Double(width * 0.56, y, barWidth, barHeight,
                barWidth * 0.5, barWidth * 0.5));
    }

    private static void paintStop(Graphics2D g, int width, int height) {
        double size = width * 0.48;
        double offset = (width - size) / 2;
        g.fill(new RoundRectangle2D.Double(offset, offset, size, size,
                width * 0.12, width * 0.12));
    }

    private static void paintVolume(Graphics2D g, int width, int height) {
        paintSpeaker(g, width, height);
        g.setStroke(new BasicStroke(Math.max(1f, width * 0.075f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(width * 0.38, height * 0.31, width * 0.28, height * 0.38,
                -48, 96, Arc2D.OPEN));
        g.draw(new Arc2D.Double(width * 0.35, height * 0.20, width * 0.42, height * 0.60,
                -48, 96, Arc2D.OPEN));
    }

    private static void paintMute(Graphics2D g, int width, int height) {
        paintSpeaker(g, width, height);
        g.setStroke(new BasicStroke(Math.max(1f, width * 0.085f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) (width * 0.58), (int) (height * 0.38),
                (int) (width * 0.82), (int) (height * 0.62));
        g.drawLine((int) (width * 0.82), (int) (height * 0.38),
                (int) (width * 0.58), (int) (height * 0.62));
    }

    private static void paintSpeaker(Graphics2D g, int width, int height) {
        Path2D speaker = new Path2D.Double();
        speaker.moveTo(width * 0.10, height * 0.42);
        speaker.lineTo(width * 0.24, height * 0.42);
        speaker.lineTo(width * 0.42, height * 0.25);
        speaker.lineTo(width * 0.42, height * 0.75);
        speaker.lineTo(width * 0.24, height * 0.58);
        speaker.lineTo(width * 0.10, height * 0.58);
        speaker.closePath();
        g.fill(speaker);
    }

    private static void paintRepeat(Graphics2D g, int width, int height) {
        g.setStroke(new BasicStroke(Math.max(1.2f, width * 0.085f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(width * 0.20, height * 0.24, width * 0.60, height * 0.52,
                35, 130, Arc2D.OPEN));
        g.draw(new Arc2D.Double(width * 0.20, height * 0.24, width * 0.60, height * 0.52,
                215, 130, Arc2D.OPEN));

        Path2D topArrow = new Path2D.Double();
        topArrow.moveTo(width * 0.66, height * 0.16);
        topArrow.lineTo(width * 0.84, height * 0.27);
        topArrow.lineTo(width * 0.65, height * 0.36);
        topArrow.closePath();
        g.fill(topArrow);

        Path2D bottomArrow = new Path2D.Double();
        bottomArrow.moveTo(width * 0.34, height * 0.84);
        bottomArrow.lineTo(width * 0.16, height * 0.73);
        bottomArrow.lineTo(width * 0.35, height * 0.64);
        bottomArrow.closePath();
        g.fill(bottomArrow);
    }

    private static void paintRetry(Graphics2D g, int width, int height) {
        g.setStroke(new BasicStroke(Math.max(1.5f, width * 0.10f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(width * 0.22, height * 0.22, width * 0.56, height * 0.56,
                40, 280, Arc2D.OPEN));
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(width * 0.56, height * 0.12);
        arrow.lineTo(width * 0.80, height * 0.22);
        arrow.lineTo(width * 0.60, height * 0.39);
        arrow.closePath();
        g.fill(arrow);
    }

    private static void paintMusicNote(Graphics2D g, int size) {
        g.setStroke(new BasicStroke(Math.max(1.2f, size * 0.07f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(size * 0.30, size * 0.56, size * 0.20, size * 0.16));
        g.draw(new Ellipse2D.Double(size * 0.56, size * 0.48, size * 0.20, size * 0.16));
        g.drawLine((int) (size * 0.48), (int) (size * 0.62), (int) (size * 0.48),
                (int) (size * 0.28));
        g.drawLine((int) (size * 0.74), (int) (size * 0.54), (int) (size * 0.74),
                (int) (size * 0.24));
        g.drawLine((int) (size * 0.48), (int) (size * 0.28), (int) (size * 0.74),
                (int) (size * 0.24));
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
