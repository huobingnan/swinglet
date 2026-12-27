package buddha.swinglet.builder;

import buddha.swinglet.component.JWatermark;
import buddha.swinglet.component.WatermarkDensity;
import buddha.swinglet.component.WatermarkDirection;

import java.awt.Color;

/**
 * {@link JWatermark} 的链式 Builder。
 *
 * <p>通常通过 {@code Swinglet.watermark(...)} 创建，构建结果可以直接交给面板：</p>
 *
 * <pre>{@code
 * JPanel panel = Swinglet.panel("fill")
 *         .watermark(Swinglet.watermark("内部资料")
 *                 .direction(WatermarkDirection.DIAGONAL)
 *                 .density(WatermarkDensity.DENSE)
 *                 .opacity(0.12f)
 *                 .build())
 *         .build();
 * }</pre>
 *
 * <p>密度就是相邻水印之间的额外间距，方向就是旋转角度：两者都提供了枚举快捷入口，
 * 也允许用 {@link #gap(int, int)} 与 {@link #rotate(int)} 精确控制。同一属性多次设置时，
 * 后一次生效。</p>
 */
public final class WatermarkBuilder extends ComponentBuilder<JWatermark, WatermarkBuilder> {

    private String text = "";
    private int rotate = -22;
    private int gapX = WatermarkDensity.NORMAL.gapX();
    private int gapY = WatermarkDensity.NORMAL.gapY();
    private Color color;
    private Float opacity;
    private Integer fontSize;
    private int offsetX;
    private int offsetY;

    /**
     * 通常通过 {@code Swinglet.watermark(...)} 创建。
     */
    public WatermarkBuilder() {
    }

    /**
     * 设置水印文字，支持换行符分行。
     *
     * @param text 文字
     * @return {@code this}
     */
    public WatermarkBuilder text(String text) {
        this.text = text == null ? "" : text;
        return this;
    }

    /**
     * 设置旋转角度，单位为度，正角度为顺时针。
     *
     * @param degrees 角度
     * @return {@code this}
     */
    public WatermarkBuilder rotate(int degrees) {
        this.rotate = degrees;
        return this;
    }

    /**
     * 按方向枚举设置旋转角度。
     *
     * @param direction 方向，传 {@code null} 时忽略
     * @return {@code this}
     */
    public WatermarkBuilder direction(WatermarkDirection direction) {
        if (direction != null) {
            this.rotate = direction.angle();
        }
        return this;
    }

    /**
     * 按密度档位设置水印间距。
     *
     * @param density 密度，传 {@code null} 时忽略
     * @return {@code this}
     */
    public WatermarkBuilder density(WatermarkDensity density) {
        if (density != null) {
            this.gapX = density.gapX();
            this.gapY = density.gapY();
        }
        return this;
    }

    /**
     * 同时设置水平与垂直间距，单位为像素。
     *
     * @param gapX 水平间距
     * @param gapY 垂直间距
     * @return {@code this}
     */
    public WatermarkBuilder gap(int gapX, int gapY) {
        this.gapX = Math.max(0, gapX);
        this.gapY = Math.max(0, gapY);
        return this;
    }

    /**
     * 设置水平间距，单位为像素。
     *
     * @param gap 间距
     * @return {@code this}
     */
    public WatermarkBuilder gapX(int gap) {
        this.gapX = Math.max(0, gap);
        return this;
    }

    /**
     * 设置垂直间距，单位为像素。
     *
     * @param gap 间距
     * @return {@code this}
     */
    public WatermarkBuilder gapY(int gap) {
        this.gapY = Math.max(0, gap);
        return this;
    }

    /**
     * 设置水印颜色，{@code null} 表示跟随亮暗主题。
     *
     * @param color 颜色
     * @return {@code this}
     */
    public WatermarkBuilder color(Color color) {
        this.color = color;
        return this;
    }

    /**
     * 设置不透明度，取值 0 ~ 1。
     *
     * @param opacity 不透明度
     * @return {@code this}
     */
    public WatermarkBuilder opacity(float opacity) {
        this.opacity = opacity;
        return this;
    }

    /**
     * 设置字号，保留当前字族与字形。
     *
     * @param size 字号
     * @return {@code this}
     */
    public WatermarkBuilder fontSize(int size) {
        this.fontSize = size;
        return this;
    }

    /**
     * 设置平铺起点偏移，用于错位排布。
     *
     * @param offsetX 水平偏移
     * @param offsetY 垂直偏移
     * @return {@code this}
     */
    public WatermarkBuilder offset(int offsetX, int offsetY) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        return this;
    }

    @Override
    protected JWatermark create() {
        return new JWatermark();
    }

    @Override
    protected void apply(JWatermark target) {
        super.apply(target);
        target.setText(text);
        target.setRotate(rotate);
        target.setGap(gapX, gapY);
        if (color != null) {
            target.setColor(color);
        }
        if (opacity != null) {
            target.setOpacity(opacity);
        }
        if (fontSize != null) {
            // 放在 super.apply 之后：字号派生自当前字体，保证 .font(...) 与 .fontSize(...) 同时生效。
            target.setFontSize(fontSize);
        }
        target.setOffset(offsetX, offsetY);
    }
}
