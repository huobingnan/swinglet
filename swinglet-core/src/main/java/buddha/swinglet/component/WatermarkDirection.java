package buddha.swinglet.component;

/**
 * 水印方向。
 *
 * <p>角度约定与 CSS {@code transform: rotate()} 一致：<strong>正角度为顺时针</strong>。
 * 方向枚举只是快捷入口，需要任意角度时直接用 {@code rotate(int)}。</p>
 */
public enum WatermarkDirection {

    /** 水平，不旋转。 */
    HORIZONTAL(0),

    /** 左上倾斜（-45°）。 */
    DIAGONAL(-45),

    /** 右上倾斜（45°）。 */
    COUNTER_DIAGONAL(45),

    /** 竖排（-90°）。 */
    VERTICAL(-90);

    private final int angle;

    WatermarkDirection(int angle) {
        this.angle = angle;
    }

    /**
     * 旋转角度，单位为度，正角度为顺时针。
     *
     * @return 角度
     */
    public int angle() {
        return angle;
    }
}
