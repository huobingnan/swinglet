package buddha.swinglet.component;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.util.UIScale;

import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 骨架屏：内容还没准备好时展示的占位框。
 *
 * <p>默认形态是「头像 + 标题条 + 文本行」，和 Ant Design Skeleton 一致；播放时有一道
 * 高光从左到右扫过占位块（微光扫过）。</p>
 *
 * <p>通常作为面板的一个选项使用，由 {@code PanelBuilder#skeleton(...)} 挂到面板上：</p>
 *
 * <pre>{@code
 * JSkeleton skeleton = Swinglet.skeleton().rows(3).build();
 *
 * JEventPanel panel = Swinglet.panel("fill")
 *         .add(...)
 *         .skeleton(skeleton)
 *         .build();
 *
 * skeleton.showSkeleton();   // 面板显示骨架框
 * skeleton.hideSkeleton();   // 面板恢复内容
 * }</pre>
 *
 * <p>骨架本身也是一个自绘组件，可以单独放进任意容器使用。</p>
 *
 * <p>颜色默认跟随 FlatLaf 亮暗主题；所有配置都可以在运行时调整，改完立即重绘。
 * 方法应在 EDT 上调用。</p>
 */
public class JSkeleton extends JComponent {

    private static final int ANIMATION_DELAY = 40;
    private static final int DEFAULT_ROWS = 3;
    private static final int DEFAULT_AVATAR_SIZE = 32;
    private static final int DEFAULT_TITLE_HEIGHT = 16;
    private static final int DEFAULT_ROW_HEIGHT = 14;
    private static final int DEFAULT_LINE_GAP = 10;
    private static final int DEFAULT_RADIUS = 4;
    private static final float DEFAULT_TITLE_WIDTH_RATIO = 0.4f;
    private static final float DEFAULT_LAST_ROW_RATIO = 0.6f;
    private static final long DEFAULT_ANIMATION_PERIOD = 1200L;
    private static final int PREFERRED_WIDTH = 240;

    private static final Color LIGHT_BLOCK = new Color(0xF0F0F0);
    private static final Color DARK_BLOCK = new Color(0x333333);
    private static final Color LIGHT_HIGHLIGHT = new Color(0xE2E2E2);
    private static final Color DARK_HIGHLIGHT = new Color(0x4A4A4A);

    private int rows = DEFAULT_ROWS;
    private boolean avatar = true;
    private SkeletonAvatarShape avatarShape = SkeletonAvatarShape.CIRCLE;
    private int avatarSize = DEFAULT_AVATAR_SIZE;
    private boolean title = true;
    private int titleWidth = -1;
    private float titleWidthRatio = DEFAULT_TITLE_WIDTH_RATIO;
    private float lastRowRatio = DEFAULT_LAST_ROW_RATIO;
    private int titleHeight = DEFAULT_TITLE_HEIGHT;
    private int rowHeight = DEFAULT_ROW_HEIGHT;
    private int lineGap = DEFAULT_LINE_GAP;
    private int radius = DEFAULT_RADIUS;
    private boolean animated = true;
    private long animationPeriod = DEFAULT_ANIMATION_PERIOD;
    private Color blockColor;
    private Color highlightColor;

    private final List<WeakReference<JSkeletonPanel>> hosts = new CopyOnWriteArrayList<>();
    private final Timer timer = new Timer(ANIMATION_DELAY, event -> repaint());
    private long startNanos;

    private AccessibleContext accessibleContext;

    /**
     * 创建骨架屏。
     */
    public JSkeleton() {
        setOpaque(false);
        getAccessibleContext().setAccessibleName("加载中");
        getAccessibleContext().setAccessibleDescription("内容加载中，展示骨架框");
    }

    // ------------------------------------------------------------------
    // 显隐
    // ------------------------------------------------------------------

    /**
     * 让骨架所在的面板显示骨架框。
     *
     * <p>骨架通过 {@code PanelBuilder#skeleton(...)} 挂到面板上；保留骨架实例即可在
     * 运行时控制面板的显隐，不必把面板强制转换成 {@link JSkeletonPanel}。</p>
     *
     * <p>独立使用（没有挂到面板上）时该方法不会有任何效果。</p>
     */
    public void showSkeleton() {
        for (WeakReference<JSkeletonPanel> reference : hosts) {
            JSkeletonPanel host = reference.get();
            if (host != null) {
                host.showSkeleton();
            }
        }
    }

    /**
     * 让骨架所在的面板恢复内容。
     */
    public void hideSkeleton() {
        for (WeakReference<JSkeletonPanel> reference : hosts) {
            JSkeletonPanel host = reference.get();
            if (host != null) {
                host.hideSkeleton();
            }
        }
    }

    /**
     * 骨架所在的面板当前是否显示骨架。
     *
     * @return 是否显示骨架
     */
    public boolean isSkeletonVisible() {
        for (WeakReference<JSkeletonPanel> reference : hosts) {
            JSkeletonPanel host = reference.get();
            if (host != null && host.isSkeletonVisible()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 记录一个使用该骨架的面板。
     *
     * @param host 面板
     */
    void attach(JSkeletonPanel host) {
        if (host == null) {
            return;
        }
        hosts.removeIf(reference -> reference.get() == null || reference.get() == host);
        hosts.add(new WeakReference<>(host));
    }

    /**
     * 解除面板与骨架的关联。
     *
     * @param host 面板
     */
    void detach(JSkeletonPanel host) {
        hosts.removeIf(reference -> reference.get() == null || reference.get() == host);
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    /**
     * 文本占位行数。
     *
     * @return 行数
     */
    public int getRows() {
        return rows;
    }

    /**
     * 设置文本占位行数，小于 0 会被截断为 0。
     *
     * @param rows 行数
     */
    public void setRows(int rows) {
        int next = Math.max(0, rows);
        if (next == this.rows) {
            return;
        }
        int previous = this.rows;
        this.rows = next;
        firePropertyChange("rows", previous, next);
        repaint();
    }

    /**
     * 是否绘制头像块。
     *
     * @return 是否绘制头像
     */
    public boolean isAvatar() {
        return avatar;
    }

    /**
     * 设置是否绘制头像块。
     *
     * @param avatar 是否绘制头像
     */
    public void setAvatar(boolean avatar) {
        if (this.avatar == avatar) {
            return;
        }
        this.avatar = avatar;
        firePropertyChange("avatar", !avatar, avatar);
        repaint();
    }

    /**
     * 头像块形状。
     *
     * @return 形状
     */
    public SkeletonAvatarShape getAvatarShape() {
        return avatarShape;
    }

    /**
     * 设置头像块形状，传 {@code null} 时忽略。
     *
     * @param avatarShape 形状
     */
    public void setAvatarShape(SkeletonAvatarShape avatarShape) {
        if (avatarShape == null || avatarShape == this.avatarShape) {
            return;
        }
        this.avatarShape = avatarShape;
        firePropertyChange("avatarShape", null, avatarShape);
        repaint();
    }

    /**
     * 头像块边长。
     *
     * @return 边长
     */
    public int getAvatarSize() {
        return avatarSize;
    }

    /**
     * 设置头像块边长，小于 0 会被截断为 0。
     *
     * @param avatarSize 边长
     */
    public void setAvatarSize(int avatarSize) {
        int next = Math.max(0, avatarSize);
        if (next == this.avatarSize) {
            return;
        }
        int previous = this.avatarSize;
        this.avatarSize = next;
        firePropertyChange("avatarSize", previous, next);
        repaint();
    }

    /**
     * 是否绘制标题条。
     *
     * @return 是否绘制标题条
     */
    public boolean isTitle() {
        return title;
    }

    /**
     * 设置是否绘制标题条。
     *
     * @param title 是否绘制标题条
     */
    public void setTitle(boolean title) {
        if (this.title == title) {
            return;
        }
        this.title = title;
        firePropertyChange("title", !title, title);
        repaint();
    }

    /**
     * 标题条宽度。
     *
     * @return 宽度；负数表示按容器宽度比例
     */
    public int getTitleWidth() {
        return titleWidth;
    }

    /**
     * 设置标题条宽度。负数表示按容器宽度比例（见 {@link #getTitleWidthRatio()}）。
     *
     * @param titleWidth 宽度
     */
    public void setTitleWidth(int titleWidth) {
        if (titleWidth == this.titleWidth) {
            return;
        }
        int previous = this.titleWidth;
        this.titleWidth = titleWidth;
        firePropertyChange("titleWidth", previous, titleWidth);
        repaint();
    }

    /**
     * 标题条宽度比例，取值 0 ~ 1。
     *
     * @return 比例
     */
    public float getTitleWidthRatio() {
        return titleWidthRatio;
    }

    /**
     * 设置标题条宽度比例，取值 0 ~ 1，超出范围会被截断。
     *
     * @param ratio 比例
     */
    public void setTitleWidthRatio(float ratio) {
        float next = Math.max(0f, Math.min(1f, ratio));
        if (next == this.titleWidthRatio) {
            return;
        }
        float previous = this.titleWidthRatio;
        this.titleWidthRatio = next;
        firePropertyChange("titleWidthRatio", previous, next);
        repaint();
    }

    /**
     * 末行宽度比例，取值 0 ~ 1。
     *
     * @return 比例
     */
    public float getLastRowRatio() {
        return lastRowRatio;
    }

    /**
     * 设置末行宽度比例，取值 0 ~ 1，超出范围会被截断。
     *
     * @param ratio 比例
     */
    public void setLastRowRatio(float ratio) {
        float next = Math.max(0f, Math.min(1f, ratio));
        if (next == this.lastRowRatio) {
            return;
        }
        float previous = this.lastRowRatio;
        this.lastRowRatio = next;
        firePropertyChange("lastRowRatio", previous, next);
        repaint();
    }

    /**
     * 标题条高度。
     *
     * @return 高度
     */
    public int getTitleHeight() {
        return titleHeight;
    }

    /**
     * 设置标题条高度，小于 0 会被截断为 0。
     *
     * @param titleHeight 高度
     */
    public void setTitleHeight(int titleHeight) {
        int next = Math.max(0, titleHeight);
        if (next == this.titleHeight) {
            return;
        }
        int previous = this.titleHeight;
        this.titleHeight = next;
        firePropertyChange("titleHeight", previous, next);
        repaint();
    }

    /**
     * 文本行高。
     *
     * @return 行高
     */
    public int getRowHeight() {
        return rowHeight;
    }

    /**
     * 设置文本行高，小于 0 会被截断为 0。
     *
     * @param rowHeight 行高
     */
    public void setRowHeight(int rowHeight) {
        int next = Math.max(0, rowHeight);
        if (next == this.rowHeight) {
            return;
        }
        int previous = this.rowHeight;
        this.rowHeight = next;
        firePropertyChange("rowHeight", previous, next);
        repaint();
    }

    /**
     * 块之间的间距。
     *
     * @return 间距
     */
    public int getLineGap() {
        return lineGap;
    }

    /**
     * 设置块之间的间距，小于 0 会被截断为 0。
     *
     * @param lineGap 间距
     */
    public void setLineGap(int lineGap) {
        int next = Math.max(0, lineGap);
        if (next == this.lineGap) {
            return;
        }
        int previous = this.lineGap;
        this.lineGap = next;
        firePropertyChange("lineGap", previous, next);
        repaint();
    }

    /**
     * 圆角半径。
     *
     * @return 半径
     */
    public int getRadius() {
        return radius;
    }

    /**
     * 设置圆角半径，小于 0 会被截断为 0。
     *
     * @param radius 半径
     */
    public void setRadius(int radius) {
        int next = Math.max(0, radius);
        if (next == this.radius) {
            return;
        }
        int previous = this.radius;
        this.radius = next;
        firePropertyChange("radius", previous, next);
        repaint();
    }

    /**
     * 是否播放微光扫过动画。
     *
     * @return 是否播放动画
     */
    public boolean isAnimated() {
        return animated;
    }

    /**
     * 设置是否播放微光扫过动画。关闭动画后不再有重绘开销。
     *
     * @param animated 是否播放动画
     */
    public void setAnimated(boolean animated) {
        if (this.animated == animated) {
            return;
        }
        this.animated = animated;
        firePropertyChange("animated", !animated, animated);
        if (animated) {
            if (isDisplayable() && isVisible()) {
                startAnimation();
            }
        } else {
            stopAnimation();
        }
        repaint();
    }

    /**
     * 动画周期，单位为毫秒。
     *
     * @return 周期
     */
    public long getAnimationPeriod() {
        return animationPeriod;
    }

    /**
     * 设置动画周期，单位为毫秒，最小 50ms。
     *
     * @param period 周期
     */
    public void setAnimationPeriod(long period) {
        long next = Math.max(50L, period);
        if (next == this.animationPeriod) {
            return;
        }
        long previous = this.animationPeriod;
        this.animationPeriod = next;
        firePropertyChange("animationPeriod", previous, next);
    }

    /**
     * 当前是否正在播放动画。
     *
     * @return 动画是否在运行
     */
    public boolean isAnimationRunning() {
        return timer.isRunning();
    }

    /**
     * 占位块底色，{@code null} 表示跟随亮暗主题。
     *
     * @return 底色
     */
    public Color getBlockColor() {
        return blockColor;
    }

    /**
     * 设置占位块底色，{@code null} 表示跟随亮暗主题。
     *
     * @param blockColor 底色
     */
    public void setBlockColor(Color blockColor) {
        if (Objects.equals(blockColor, this.blockColor)) {
            return;
        }
        Color previous = this.blockColor;
        this.blockColor = blockColor;
        firePropertyChange("blockColor", previous, blockColor);
        repaint();
    }

    /**
     * 微光高光色，{@code null} 表示跟随亮暗主题。
     *
     * @return 高光色
     */
    public Color getHighlightColor() {
        return highlightColor;
    }

    /**
     * 设置微光高光色，{@code null} 表示跟随亮暗主题。
     *
     * @param highlightColor 高光色
     */
    public void setHighlightColor(Color highlightColor) {
        if (Objects.equals(highlightColor, this.highlightColor)) {
            return;
        }
        Color previous = this.highlightColor;
        this.highlightColor = highlightColor;
        firePropertyChange("highlightColor", previous, highlightColor);
        repaint();
    }

    // ------------------------------------------------------------------
    // 布局与绘制
    // ------------------------------------------------------------------

    /**
     * 占位块类型。
     */
    enum BlockKind {
        AVATAR,
        TITLE,
        ROW
    }

    /**
     * 一个占位块的几何信息。
     */
    static final class Block {

        private final BlockKind kind;
        private final Rectangle2D bounds;
        private final boolean circle;
        private final int radius;

        Block(BlockKind kind, Rectangle2D bounds, boolean circle, int radius) {
            this.kind = kind;
            this.bounds = bounds;
            this.circle = circle;
            this.radius = radius;
        }

        BlockKind kind() {
            return kind;
        }

        Rectangle2D bounds() {
            return bounds;
        }

        /**
         * 占位块的实际形状。
         *
         * @return 形状
         */
        Shape shape() {
            double x = bounds.getX();
            double y = bounds.getY();
            double w = bounds.getWidth();
            double h = bounds.getHeight();
            if (circle) {
                return new Ellipse2D.Double(x, y, w, h);
            }
            return new RoundRectangle2D.Double(x, y, w, h, radius, radius);
        }
    }

    /**
     * 计算给定尺寸下的占位块布局。
     *
     * @param width  可用宽度
     * @param height 可用高度
     * @return 占位块列表，按绘制顺序排列
     */
    List<Block> blocks(int width, int height) {
        List<Block> blocks = new ArrayList<>();
        if (width <= 0 || height <= 0) {
            return blocks;
        }
        int gap = UIScale.scale(lineGap);
        int radiusPx = UIScale.scale(radius);
        double y = 0;

        if (avatar) {
            int size = UIScale.scale(avatarSize);
            blocks.add(new Block(BlockKind.AVATAR,
                    new Rectangle2D.Double(0, y, size, size),
                    avatarShape == SkeletonAvatarShape.CIRCLE, radiusPx));
            y += size + gap;
        }
        if (title) {
            int heightPx = UIScale.scale(titleHeight);
            double widthPx = titleWidth >= 0
                    ? Math.min(UIScale.scale(titleWidth), width)
                    : Math.round(width * titleWidthRatio);
            blocks.add(new Block(BlockKind.TITLE,
                    new Rectangle2D.Double(0, y, widthPx, heightPx), false, radiusPx));
            y += heightPx + gap;
        }
        for (int index = 0; index < rows; index++) {
            int heightPx = UIScale.scale(rowHeight);
            double widthPx = index == rows - 1 ? Math.round(width * lastRowRatio) : width;
            blocks.add(new Block(BlockKind.ROW,
                    new Rectangle2D.Double(0, y, widthPx, heightPx), false, radiusPx));
            y += heightPx + (index < rows - 1 ? gap : 0);
        }
        return blocks;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (g instanceof Graphics2D graphics) {
            paint(graphics, getWidth(), getHeight(), currentPhase());
        }
    }

    /**
     * 以指定相位绘制骨架，供测试确定性地验证微光动画。
     *
     * @param g     画笔
     * @param phase 动画相位，取值 0 ~ 1
     */
    void paint(Graphics2D g, double phase) {
        paint(g, getWidth(), getHeight(), phase);
    }

    private void paint(Graphics2D g, int width, int height, double phase) {
        List<Block> blocks = blocks(width, height);
        if (blocks.isEmpty()) {
            return;
        }
        Graphics2D graphics = (Graphics2D) g.create();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE);

            Color base = effectiveBlockColor();
            Color highlight = effectiveHighlightColor();
            double bandWidth = Math.max(60, width * 0.35);
            double offset = phase * (width + bandWidth) - bandWidth;

            for (Block block : blocks) {
                Shape shape = block.shape();
                graphics.setColor(base);
                graphics.fill(shape);
                if (!animated) {
                    continue;
                }
                Shape clip = graphics.getClip();
                graphics.clip(shape);
                graphics.setPaint(new LinearGradientPaint(
                        new Point2D.Double(offset, 0),
                        new Point2D.Double(offset + bandWidth, 0),
                        new float[]{0f, 0.5f, 1f},
                        new Color[]{transparent(base), highlight, transparent(base)}));
                graphics.fill(shape);
                graphics.setClip(clip);
            }
        } finally {
            graphics.dispose();
        }
    }

    private double currentPhase() {
        if (!animated || !timer.isRunning()) {
            // 没有播放动画时保持相位为 0，渲染结果是确定的（无头截图同样如此）。
            return 0;
        }
        long period = Math.max(50L, animationPeriod) * 1_000_000L;
        long elapsed = System.nanoTime() - startNanos;
        return (elapsed % period) / (double) period;
    }

    private Color effectiveBlockColor() {
        if (blockColor != null) {
            return blockColor;
        }
        return FlatLaf.isLafDark() ? DARK_BLOCK : LIGHT_BLOCK;
    }

    private Color effectiveHighlightColor() {
        if (highlightColor != null) {
            return highlightColor;
        }
        return FlatLaf.isLafDark() ? DARK_HIGHLIGHT : LIGHT_HIGHLIGHT;
    }

    private static Color transparent(Color color) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(PREFERRED_WIDTH, preferredHeight());
    }

    private int preferredHeight() {
        int gap = UIScale.scale(lineGap);
        int height = 0;
        if (avatar) {
            height += UIScale.scale(avatarSize) + gap;
        }
        if (title) {
            height += UIScale.scale(titleHeight) + gap;
        }
        if (rows > 0) {
            height += rows * UIScale.scale(rowHeight) + (rows - 1) * gap;
        }
        return Math.max(height, 1);
    }

    // ------------------------------------------------------------------
    // 动画生命周期
    // ------------------------------------------------------------------

    @Override
    public void addNotify() {
        super.addNotify();
        if (isVisible()) {
            startAnimation();
        }
    }

    @Override
    public void removeNotify() {
        stopAnimation();
        super.removeNotify();
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            if (isDisplayable()) {
                startAnimation();
            }
        } else {
            stopAnimation();
        }
    }

    private void startAnimation() {
        if (!animated || timer.isRunning()) {
            return;
        }
        startNanos = System.nanoTime();
        timer.start();
    }

    /**
     * 停止动画。包内可见，供容器在销毁时兜底清理。
     */
    void stopAnimation() {
        if (timer.isRunning()) {
            timer.stop();
        }
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJSkeleton();
        }
        return accessibleContext;
    }

    /**
     * 骨架屏的无障碍上下文。
     */
    protected class AccessibleJSkeleton extends AccessibleJComponent {

        @Override
        public AccessibleRole getAccessibleRole() {
            return AccessibleRole.PANEL;
        }
    }
}
