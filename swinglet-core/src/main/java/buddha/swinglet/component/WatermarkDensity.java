package buddha.swinglet.component;

/**
 * 水印密度档位。
 *
 * <p>密度本质上就是相邻水印之间的额外间距：间距越小，水印越稠密。档位只是快捷入口，
 * 需要精确控制时用 {@code gap(int, int)}。</p>
 */
public enum WatermarkDensity {

    /** 稀疏，间距 200 × 100。 */
    SPARSE(200, 100),

    /** 默认，间距 120 × 60。 */
    NORMAL(120, 60),

    /** 稠密，间距 60 × 30。 */
    DENSE(60, 30);

    private final int gapX;
    private final int gapY;

    WatermarkDensity(int gapX, int gapY) {
        this.gapX = gapX;
        this.gapY = gapY;
    }

    /**
     * 水平间距，单位为像素。
     *
     * @return 水平间距
     */
    public int gapX() {
        return gapX;
    }

    /**
     * 垂直间距，单位为像素。
     *
     * @return 垂直间距
     */
    public int gapY() {
        return gapY;
    }
}
