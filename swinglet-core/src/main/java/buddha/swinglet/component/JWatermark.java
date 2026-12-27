package buddha.swinglet.component;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.util.UIScale;

import javax.swing.JComponent;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 水印：把一段文字平铺绘制在指定区域上。
 *
 * <p>既可以作为独立组件放进任意容器（放进 {@code JLayeredPane} 的覆盖层即可覆盖整个
 * 窗口），也可以交给 {@code PanelBuilder#watermark(...)} 挂到面板上：</p>
 *
 * <pre>{@code
 * JWatermark mark = Swinglet.watermark("内部资料")
 *         .direction(WatermarkDirection.DIAGONAL)
 *         .density(WatermarkDensity.DENSE)
 *         .build();
 *
 * JPanel panel = Swinglet.panel("fill").watermark(mark).build();
 *
 * // 运行时调节，立即重绘
 * mark.setText("张三 · 2026-12-27");
 * mark.setDensity(WatermarkDensity.SPARSE);
 * }</pre>
 *
 * <p>水印不参与布局、不接收鼠标事件（{@link #contains(int, int)} 恒为 {@code false}），
 * 所有配置变更都会广播属性变更事件，宿主组件据此重绘。方法应在 EDT 上调用。</p>
 */
public class JWatermark extends JComponent {

    private static final int DEFAULT_ROTATE = -22;
    private static final float DEFAULT_OPACITY = 0.15f;
    private static final int DEFAULT_FONT_SIZE = 14;

    private String text = "";
    private int rotate = DEFAULT_ROTATE;
    private int gapX = WatermarkDensity.NORMAL.gapX();
    private int gapY = WatermarkDensity.NORMAL.gapY();
    private Color color;
    private float opacity = DEFAULT_OPACITY;
    private int fontSize = DEFAULT_FONT_SIZE;
    private int offsetX;
    private int offsetY;

    /**
     * 创建水印。
     */
    public JWatermark() {
        setOpaque(false);
        setFont(defaultFont());
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    /**
     * 水印文字。
     *
     * @return 文字
     */
    public String getText() {
        return text;
    }

    /**
     * 设置水印文字，支持换行符分行。空白文字表示不绘制。
     *
     * @param text 文字
     */
    public void setText(String text) {
        String next = text == null ? "" : text;
        String previous = this.text;
        if (next.equals(previous)) {
            return;
        }
        this.text = next;
        firePropertyChange("text", previous, next);
        repaint();
    }

    /**
     * 旋转角度，单位为度，正角度为顺时针。
     *
     * @return 角度
     */
    public int getRotate() {
        return rotate;
    }

    /**
     * 设置旋转角度，单位为度，正角度为顺时针。
     *
     * @param degrees 角度
     */
    public void setRotate(int degrees) {
        if (degrees == rotate) {
            return;
        }
        int previous = rotate;
        rotate = degrees;
        firePropertyChange("rotate", previous, degrees);
        repaint();
    }

    /**
     * 按方向枚举设置角度。
     *
     * @param direction 方向，传 {@code null} 时忽略
     */
    public void setDirection(WatermarkDirection direction) {
        if (direction != null) {
            setRotate(direction.angle());
        }
    }

    /**
     * 水平间距，单位为像素。
     *
     * @return 水平间距
     */
    public int getGapX() {
        return gapX;
    }

    /**
     * 设置水平间距，单位为像素。间距越小水印越稠密。
     *
     * @param gap 间距
     */
    public void setGapX(int gap) {
        int next = Math.max(0, gap);
        if (next == gapX) {
            return;
        }
        int previous = gapX;
        gapX = next;
        firePropertyChange("gap", previous, next);
        repaint();
    }

    /**
     * 垂直间距，单位为像素。
     *
     * @return 垂直间距
     */
    public int getGapY() {
        return gapY;
    }

    /**
     * 设置垂直间距，单位为像素。间距越小水印越稠密。
     *
     * @param gap 间距
     */
    public void setGapY(int gap) {
        int next = Math.max(0, gap);
        if (next == gapY) {
            return;
        }
        int previous = gapY;
        gapY = next;
        firePropertyChange("gap", previous, next);
        repaint();
    }

    /**
     * 同时设置水平与垂直间距。
     *
     * @param gapX 水平间距
     * @param gapY 垂直间距
     */
    public void setGap(int gapX, int gapY) {
        setGapX(gapX);
        setGapY(gapY);
    }

    /**
     * 按密度档位设置间距。
     *
     * @param density 密度，传 {@code null} 时忽略
     */
    public void setDensity(WatermarkDensity density) {
        if (density != null) {
            setGap(density.gapX(), density.gapY());
        }
    }

    /**
     * 水印颜色，{@code null} 表示跟随亮暗主题。
     *
     * @return 颜色
     */
    public Color getColor() {
        return color;
    }

    /**
     * 设置水印颜色，{@code null} 表示跟随亮暗主题（亮色主题为黑色，暗色主题为白色）。
     *
     * @param color 颜色
     */
    public void setColor(Color color) {
        Color previous = this.color;
        this.color = color;
        firePropertyChange("color", previous, color);
        repaint();
    }

    /**
     * 不透明度，取值 0 ~ 1。
     *
     * @return 不透明度
     */
    public float getOpacity() {
        return opacity;
    }

    /**
     * 设置不透明度，取值 0 ~ 1。最终 alpha 为颜色自带 alpha 与该值的乘积。
     *
     * @param opacity 不透明度，超出范围会被截断
     */
    public void setOpacity(float opacity) {
        float next = Math.max(0f, Math.min(1f, opacity));
        if (next == this.opacity) {
            return;
        }
        float previous = this.opacity;
        this.opacity = next;
        firePropertyChange("opacity", previous, next);
        repaint();
    }

    /**
     * 字号。
     *
     * @return 字号
     */
    public int getFontSize() {
        return fontSize;
    }

    /**
     * 设置字号，保留当前字族与字形。
     *
     * @param size 字号
     */
    public void setFontSize(int size) {
        int next = Math.max(1, size);
        if (next == fontSize) {
            return;
        }
        int previous = fontSize;
        fontSize = next;
        Font current = getFont();
        String family = current != null ? current.getFamily() : Font.SANS_SERIF;
        int style = current != null ? current.getStyle() : Font.PLAIN;
        setFont(new Font(family, style, UIScale.scale(fontSize)));
        firePropertyChange("fontSize", previous, next);
        repaint();
    }

    /**
     * 设置平铺起点偏移，用于错位排布。
     *
     * @param offsetX 水平偏移
     * @param offsetY 垂直偏移
     */
    public void setOffset(int offsetX, int offsetY) {
        if (offsetX == this.offsetX && offsetY == this.offsetY) {
            return;
        }
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        firePropertyChange("offset", null, null);
        repaint();
    }

    // ------------------------------------------------------------------
    // 绘制
    // ------------------------------------------------------------------

    /**
     * 在指定尺寸内平铺绘制水印。
     *
     * <p>绘制前会旋转画布，并按对角线覆盖整个区域，因此旋转后四角也不会留白。
     * 本方法不改变传入 {@link Graphics2D} 的状态。</p>
     *
     * @param g      画笔
     * @param width  绘制区域宽度
     * @param height 绘制区域高度
     */
    public void render(Graphics2D g, int width, int height) {
        if (g == null || width <= 0 || height <= 0) {
            return;
        }
        String[] lines = splitLines(text);
        if (lines.length == 0) {
            return;
        }
        Color paint = effectiveColor();
        if (paint == null) {
            return;
        }

        Font font = resolveFont();
        Graphics2D graphics = (Graphics2D) g.create();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setFont(font);
            graphics.setColor(paint);

            FontMetrics metrics = graphics.getFontMetrics(font);
            int lineHeight = metrics.getHeight();
            int blockHeight = lineHeight * lines.length;
            int blockWidth = 0;
            for (String line : lines) {
                blockWidth = Math.max(blockWidth, metrics.stringWidth(line));
            }

            int cellWidth = Math.max(1, blockWidth + gapX);
            int cellHeight = Math.max(1, blockHeight + gapY);

            double centerX = width / 2.0;
            double centerY = height / 2.0;
            graphics.rotate(Math.toRadians(rotate), centerX, centerY);

            double diagonal = Math.hypot(width, height);
            double startX = centerX - diagonal / 2.0 + offsetX;
            double startY = centerY - diagonal / 2.0 + offsetY;
            double endX = startX + diagonal;
            double endY = startY + diagonal;

            for (double y = startY; y <= endY; y += cellHeight) {
                for (double x = startX; x <= endX; x += cellWidth) {
                    drawLines(graphics, metrics, lines, lineHeight, blockHeight,
                            x + cellWidth / 2.0, y + cellHeight / 2.0);
                }
            }
        } finally {
            graphics.dispose();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (g instanceof Graphics2D graphics) {
            render(graphics, getWidth(), getHeight());
        }
    }

    /**
     * 水印不参与命中测试，避免覆盖层吃掉鼠标事件。
     *
     * @param x 横坐标
     * @param y 纵坐标
     * @return 恒为 {@code false}
     */
    @Override
    public boolean contains(int x, int y) {
        return false;
    }

    private void drawLines(Graphics2D g, FontMetrics metrics, String[] lines, int lineHeight,
                           int blockHeight, double centerX, double centerY) {
        double top = centerY - blockHeight / 2.0;
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index];
            if (line.isEmpty()) {
                continue;
            }
            float x = (float) (centerX - metrics.stringWidth(line) / 2.0);
            float y = (float) (top + index * lineHeight + metrics.getAscent());
            g.drawString(line, x, y);
        }
    }

    private Font resolveFont() {
        Font font = getFont();
        if (font != null) {
            return font;
        }
        return defaultFont();
    }

    private Color effectiveColor() {
        Color base = color != null ? color : (FlatLaf.isLafDark() ? Color.WHITE : Color.BLACK);
        int alpha = Math.round(base.getAlpha() * opacity);
        alpha = Math.max(0, Math.min(255, alpha));
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
    }

    private static String[] splitLines(String content) {
        if (content == null || content.isBlank()) {
            return new String[0];
        }
        String[] parts = content.split("\r?\n", -1);
        int end = parts.length;
        while (end > 0 && parts[end - 1].isBlank()) {
            end--;
        }
        if (end == 0) {
            return new String[0];
        }
        String[] lines = new String[end];
        System.arraycopy(parts, 0, lines, 0, end);
        return lines;
    }

    private static Font defaultFont() {
        Font base = UIManager.getFont("Label.font");
        String family = base != null ? base.getFamily() : Font.SANS_SERIF;
        int style = base != null ? base.getStyle() : Font.PLAIN;
        return new Font(family, style, UIScale.scale(DEFAULT_FONT_SIZE));
    }
}
