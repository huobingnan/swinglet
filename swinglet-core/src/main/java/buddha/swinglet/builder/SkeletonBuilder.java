package buddha.swinglet.builder;

import buddha.swinglet.component.JSkeleton;
import buddha.swinglet.component.SkeletonAvatarShape;

import java.awt.Color;

/**
 * {@link JSkeleton} 的链式 Builder。
 *
 * <p>默认形态是「头像 + 标题条 + 3 行文本」，播放时有微光扫过：</p>
 *
 * <pre>{@code
 * JSkeleton skeleton = Swinglet.skeleton()
 *         .rows(4)
 *         .avatarShape(SkeletonAvatarShape.SQUARE)
 *         .animated(true)
 *         .build();
 * }</pre>
 *
 * <p>也可以交给骨架面板，由面板在刷新时展示：</p>
 *
 * <pre>{@code
 * JSkeletonPanel panel = Swinglet.skeletonPanel(content)
 *         .skeleton(Swinglet.skeleton().rows(3).build())
 *         .build();
 * }</pre>
 *
 * <p>同一属性多次设置时，后一次生效。</p>
 */
public final class SkeletonBuilder extends ComponentBuilder<JSkeleton, SkeletonBuilder> {

    private Integer rows;
    private Boolean avatar;
    private SkeletonAvatarShape avatarShape;
    private Integer avatarSize;
    private Boolean title;
    private Integer titleWidth;
    private Float titleWidthRatio;
    private Float lastRowRatio;
    private Integer titleHeight;
    private Integer rowHeight;
    private Integer lineGap;
    private Integer radius;
    private Boolean animated;
    private Long animationPeriod;
    private Color blockColor;
    private Color highlightColor;

    /**
     * 通常通过 {@code Swinglet.skeleton()} 创建。
     */
    public SkeletonBuilder() {
    }

    /**
     * 设置文本占位行数，小于 0 会被截断为 0。
     *
     * @param rows 行数
     * @return {@code this}
     */
    public SkeletonBuilder rows(int rows) {
        this.rows = rows;
        return this;
    }

    /**
     * 设置是否绘制头像块。
     *
     * @param avatar 是否绘制头像
     * @return {@code this}
     */
    public SkeletonBuilder avatar(boolean avatar) {
        this.avatar = avatar;
        return this;
    }

    /**
     * 设置头像块形状。
     *
     * @param avatarShape 形状，传 {@code null} 时忽略
     * @return {@code this}
     */
    public SkeletonBuilder avatarShape(SkeletonAvatarShape avatarShape) {
        this.avatarShape = avatarShape;
        return this;
    }

    /**
     * 设置头像块边长。
     *
     * @param avatarSize 边长
     * @return {@code this}
     */
    public SkeletonBuilder avatarSize(int avatarSize) {
        this.avatarSize = avatarSize;
        return this;
    }

    /**
     * 设置是否绘制标题条。
     *
     * @param title 是否绘制标题条
     * @return {@code this}
     */
    public SkeletonBuilder title(boolean title) {
        this.title = title;
        return this;
    }

    /**
     * 设置标题条宽度。负数表示按容器宽度比例。
     *
     * @param titleWidth 宽度
     * @return {@code this}
     */
    public SkeletonBuilder titleWidth(int titleWidth) {
        this.titleWidth = titleWidth;
        return this;
    }

    /**
     * 设置标题条宽度比例，取值 0 ~ 1。
     *
     * @param ratio 比例
     * @return {@code this}
     */
    public SkeletonBuilder titleWidthRatio(float ratio) {
        this.titleWidthRatio = ratio;
        return this;
    }

    /**
     * 设置末行宽度比例，取值 0 ~ 1。
     *
     * @param ratio 比例
     * @return {@code this}
     */
    public SkeletonBuilder lastRowRatio(float ratio) {
        this.lastRowRatio = ratio;
        return this;
    }

    /**
     * 设置标题条高度。
     *
     * @param titleHeight 高度
     * @return {@code this}
     */
    public SkeletonBuilder titleHeight(int titleHeight) {
        this.titleHeight = titleHeight;
        return this;
    }

    /**
     * 设置文本行高。
     *
     * @param rowHeight 行高
     * @return {@code this}
     */
    public SkeletonBuilder rowHeight(int rowHeight) {
        this.rowHeight = rowHeight;
        return this;
    }

    /**
     * 设置块之间的间距。
     *
     * @param lineGap 间距
     * @return {@code this}
     */
    public SkeletonBuilder lineGap(int lineGap) {
        this.lineGap = lineGap;
        return this;
    }

    /**
     * 设置圆角半径。
     *
     * @param radius 半径
     * @return {@code this}
     */
    public SkeletonBuilder radius(int radius) {
        this.radius = radius;
        return this;
    }

    /**
     * 设置是否播放微光扫过动画。
     *
     * @param animated 是否播放动画
     * @return {@code this}
     */
    public SkeletonBuilder animated(boolean animated) {
        this.animated = animated;
        return this;
    }

    /**
     * 设置动画周期，单位为毫秒。
     *
     * @param period 周期
     * @return {@code this}
     */
    public SkeletonBuilder animationPeriod(long period) {
        this.animationPeriod = period;
        return this;
    }

    /**
     * 设置占位块底色，{@code null} 表示跟随亮暗主题。
     *
     * @param blockColor 底色
     * @return {@code this}
     */
    public SkeletonBuilder blockColor(Color blockColor) {
        this.blockColor = blockColor;
        return this;
    }

    /**
     * 设置微光高光色，{@code null} 表示跟随亮暗主题。
     *
     * @param highlightColor 高光色
     * @return {@code this}
     */
    public SkeletonBuilder highlightColor(Color highlightColor) {
        this.highlightColor = highlightColor;
        return this;
    }

    @Override
    protected JSkeleton create() {
        return new JSkeleton();
    }

    @Override
    protected void apply(JSkeleton target) {
        super.apply(target);
        if (rows != null) {
            target.setRows(rows);
        }
        if (avatar != null) {
            target.setAvatar(avatar);
        }
        if (avatarShape != null) {
            target.setAvatarShape(avatarShape);
        }
        if (avatarSize != null) {
            target.setAvatarSize(avatarSize);
        }
        if (title != null) {
            target.setTitle(title);
        }
        if (titleWidth != null) {
            target.setTitleWidth(titleWidth);
        }
        if (titleWidthRatio != null) {
            target.setTitleWidthRatio(titleWidthRatio);
        }
        if (lastRowRatio != null) {
            target.setLastRowRatio(lastRowRatio);
        }
        if (titleHeight != null) {
            target.setTitleHeight(titleHeight);
        }
        if (rowHeight != null) {
            target.setRowHeight(rowHeight);
        }
        if (lineGap != null) {
            target.setLineGap(lineGap);
        }
        if (radius != null) {
            target.setRadius(radius);
        }
        if (animated != null) {
            target.setAnimated(animated);
        }
        if (animationPeriod != null) {
            target.setAnimationPeriod(animationPeriod);
        }
        if (blockColor != null) {
            target.setBlockColor(blockColor);
        }
        if (highlightColor != null) {
            target.setHighlightColor(highlightColor);
        }
    }
}
