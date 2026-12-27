package buddha.swinglet.builder;

import javax.swing.JSplitPane;
import java.awt.Component;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.Objects;
import java.util.function.IntConsumer;

/**
 * {@link JSplitPane} 的链式 Builder。
 *
 * <p>构建结果仍是原生 {@link JSplitPane}，外观完全跟随 FlatLaf 的
 * {@code FlatSplitPaneUI}（默认分隔条宽 5px、抓手样式、连续布局已开启）。
 * Builder 只负责收集参数，并处理两个原生 API 的时序问题：</p>
 *
 * <ul>
 *     <li>分割方向只能在构造期确定，因此 {@link #orientation(int)} 收集到的方向
 *     会在 {@link #create()} 时传给构造器；</li>
 *     <li>{@code JSplitPane.setDividerLocation(double)} 在面板尚无尺寸时会把位置
 *     算成 -1，因此 {@link #dividerRatio(double)} 改为在首次拿到可用尺寸后套用。</li>
 * </ul>
 *
 * <pre>{@code
 * JSplitPane split = Swinglet.splitPane(leftPanel, rightPanel)
 *         .horizontal()
 *         .dividerLocation(240)
 *         .resizeWeight(0.3)
 *         .oneTouchExpandable(true)
 *         .onDividerMoved(location -> status.setText("分隔位置: " + location))
 *         .build();
 * }</pre>
 *
 * <p>内容槽位为 {@link #first(Component)} / {@link #second(Component)}，对应原生的
 * {@code setTopComponent} / {@code setBottomComponent}；{@link #left(Component)}、
 * {@link #right(Component)}、{@link #top(Component)}、{@link #bottom(Component)} 只是
 * 方向别名，写入同一对槽位，请与 {@link #orientation(int)} 保持一致。</p>
 */
public final class SplitPaneBuilder extends ComponentBuilder<JSplitPane, SplitPaneBuilder> {

    private int orientation = JSplitPane.HORIZONTAL_SPLIT;
    private Component first;
    private Component second;
    private Integer dividerLocation;
    private Double dividerRatio;
    private Double resizeWeight;
    private Integer dividerSize;
    private Boolean oneTouchExpandable;
    private Boolean continuousLayout;
    private IntConsumer dividerMovedListener;

    /**
     * 通常通过 {@code Swinglet.splitPane(...)} 创建，默认水平分割。
     */
    public SplitPaneBuilder() {
    }

    /**
     * 设置分割方向，取 {@link JSplitPane#HORIZONTAL_SPLIT}（左右）或
     * {@link JSplitPane#VERTICAL_SPLIT}（上下）。
     *
     * @param orientation 分割方向
     * @return {@code this}
     */
    public SplitPaneBuilder orientation(int orientation) {
        if (orientation != JSplitPane.HORIZONTAL_SPLIT && orientation != JSplitPane.VERTICAL_SPLIT) {
            throw new IllegalArgumentException(
                    "orientation must be JSplitPane.HORIZONTAL_SPLIT or JSplitPane.VERTICAL_SPLIT");
        }
        this.orientation = orientation;
        return this;
    }

    /**
     * 水平分割：分隔条竖直，左右两块内容。
     *
     * @return {@code this}
     */
    public SplitPaneBuilder horizontal() {
        return orientation(JSplitPane.HORIZONTAL_SPLIT);
    }

    /**
     * 垂直分割：分隔条水平，上下两块内容。
     *
     * @return {@code this}
     */
    public SplitPaneBuilder vertical() {
        return orientation(JSplitPane.VERTICAL_SPLIT);
    }

    /**
     * 设置第一块内容（水平分割时为左侧，垂直分割时为上侧）。
     *
     * @param component 组件，允许为 null
     * @return {@code this}
     */
    public SplitPaneBuilder first(Component component) {
        this.first = component;
        return this;
    }

    /**
     * 设置第一块内容，Builder 会立即构建为原生组件。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public SplitPaneBuilder first(Builder<? extends Component> builder) {
        Objects.requireNonNull(builder, "builder");
        return first(builder.build());
    }

    /**
     * 设置第二块内容（水平分割时为右侧，垂直分割时为下侧）。
     *
     * @param component 组件，允许为 null
     * @return {@code this}
     */
    public SplitPaneBuilder second(Component component) {
        this.second = component;
        return this;
    }

    /**
     * 设置第二块内容，Builder 会立即构建为原生组件。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public SplitPaneBuilder second(Builder<? extends Component> builder) {
        Objects.requireNonNull(builder, "builder");
        return second(builder.build());
    }

    /**
     * 方向别名：设置左侧内容，等价于 {@link #first(Component)}。
     *
     * @param component 组件
     * @return {@code this}
     */
    public SplitPaneBuilder left(Component component) {
        return first(component);
    }

    /**
     * 方向别名：设置左侧内容，等价于 {@link #first(Builder)}。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public SplitPaneBuilder left(Builder<? extends Component> builder) {
        return first(builder);
    }

    /**
     * 方向别名：设置右侧内容，等价于 {@link #second(Component)}。
     *
     * @param component 组件
     * @return {@code this}
     */
    public SplitPaneBuilder right(Component component) {
        return second(component);
    }

    /**
     * 方向别名：设置右侧内容，等价于 {@link #second(Builder)}。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public SplitPaneBuilder right(Builder<? extends Component> builder) {
        return second(builder);
    }

    /**
     * 方向别名：设置上侧内容，等价于 {@link #first(Component)}。
     *
     * @param component 组件
     * @return {@code this}
     */
    public SplitPaneBuilder top(Component component) {
        return first(component);
    }

    /**
     * 方向别名：设置上侧内容，等价于 {@link #first(Builder)}。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public SplitPaneBuilder top(Builder<? extends Component> builder) {
        return first(builder);
    }

    /**
     * 方向别名：设置下侧内容，等价于 {@link #second(Component)}。
     *
     * @param component 组件
     * @return {@code this}
     */
    public SplitPaneBuilder bottom(Component component) {
        return second(component);
    }

    /**
     * 方向别名：设置下侧内容，等价于 {@link #second(Builder)}。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public SplitPaneBuilder bottom(Builder<? extends Component> builder) {
        return second(builder);
    }

    /**
     * 设置分隔条的绝对位置（像素），从面板起点算起。
     *
     * <p>与 {@link #dividerRatio(double)} 互斥，后设者生效。</p>
     *
     * @param pixels 分隔位置，不能为负数
     * @return {@code this}
     */
    public SplitPaneBuilder dividerLocation(int pixels) {
        if (pixels < 0) {
            throw new IllegalArgumentException("dividerLocation must not be negative");
        }
        this.dividerLocation = pixels;
        this.dividerRatio = null;
        return this;
    }

    /**
     * 按比例设置分隔条位置，取值 0（起点）到 1（终点）。
     *
     * <p>比例依赖面板尺寸，构建时通常还没有尺寸，因此会在面板首次拿到可用尺寸后
     * 自动套用；与 {@link #dividerLocation(int)} 互斥，后设者生效。</p>
     *
     * @param ratio 分隔位置比例，取值 0..1
     * @return {@code this}
     */
    public SplitPaneBuilder dividerRatio(double ratio) {
        if (ratio < 0.0 || ratio > 1.0) {
            throw new IllegalArgumentException("dividerRatio must be between 0.0 and 1.0");
        }
        this.dividerRatio = ratio;
        this.dividerLocation = null;
        return this;
    }

    /**
     * 设置 resize 权重：面板变小时，额外空间在上/左组件上的分配比例。
     *
     * <p>取 0 表示额外空间全给下/右组件，取 1 表示全给上/左组件。</p>
     *
     * @param weight 权重，取值 0..1
     * @return {@code this}
     */
    public SplitPaneBuilder resizeWeight(double weight) {
        if (weight < 0.0 || weight > 1.0) {
            throw new IllegalArgumentException("resizeWeight must be between 0.0 and 1.0");
        }
        this.resizeWeight = weight;
        return this;
    }

    /**
     * 设置分隔条宽度（像素）。
     *
     * @param pixels 分隔条宽度，不能为负数
     * @return {@code this}
     */
    public SplitPaneBuilder dividerSize(int pixels) {
        if (pixels < 0) {
            throw new IllegalArgumentException("dividerSize must not be negative");
        }
        this.dividerSize = pixels;
        return this;
    }

    /**
     * 是否显示分隔条上的折叠箭头。默认跟随 FlatLaf（不显示）。
     *
     * @param enabled 是否开启
     * @return {@code this}
     */
    public SplitPaneBuilder oneTouchExpandable(boolean enabled) {
        this.oneTouchExpandable = enabled;
        return this;
    }

    /**
     * 拖动分隔条时是否实时重绘。FlatLaf 默认开启。
     *
     * @param enabled 是否开启
     * @return {@code this}
     */
    public SplitPaneBuilder continuousLayout(boolean enabled) {
        this.continuousLayout = enabled;
        return this;
    }

    /**
     * 注册分隔条位置变化回调，参数为新的分隔位置（像素）。
     *
     * <p>用户在界面上拖动分隔条、以及面板尺寸变化导致分隔条移动时都会触发。</p>
     *
     * @param listener 回调
     * @return {@code this}
     */
    public SplitPaneBuilder onDividerMoved(IntConsumer listener) {
        this.dividerMovedListener = listener;
        return this;
    }

    @Override
    protected JSplitPane create() {
        return new JSplitPane(orientation);
    }

    @Override
    protected void apply(JSplitPane split) {
        super.apply(split);

        // 先挂内容：替换子组件会让 UI 重置分隔位置，内容就位后再设置位置。
        if (first != null) {
            split.setTopComponent(first);
        }
        if (second != null) {
            split.setBottomComponent(second);
        }

        if (oneTouchExpandable != null) {
            split.setOneTouchExpandable(oneTouchExpandable);
        }
        if (continuousLayout != null) {
            split.setContinuousLayout(continuousLayout);
        }
        if (dividerSize != null) {
            split.setDividerSize(dividerSize);
        }
        if (resizeWeight != null) {
            split.setResizeWeight(resizeWeight);
        }

        if (dividerLocation != null) {
            split.setDividerLocation(dividerLocation);
        } else if (dividerRatio != null) {
            applyRatio(split);
        }

        // 回调最后注册：构建期的程序化设置不应该触发一次回调。
        if (dividerMovedListener != null) {
            IntConsumer listener = dividerMovedListener;
            split.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, event -> {
                if (event.getNewValue() instanceof Integer location) {
                    listener.accept(location);
                }
            });
        }
    }

    /**
     * 按比例设置分隔位置。面板尚无尺寸时（构建期几乎总是如此），等首次拿到
     * 可用尺寸后再套用。
     *
     * @param split 分割面板
     */
    private void applyRatio(JSplitPane split) {
        double ratio = dividerRatio;
        if (applyRatioNow(split, ratio)) {
            return;
        }
        split.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                if (applyRatioNow(split, ratio)) {
                    split.removeComponentListener(this);
                }
            }
        });
    }

    private static boolean applyRatioNow(JSplitPane split, double ratio) {
        int available = primarySize(split) - split.getDividerSize();
        if (available <= 0) {
            return false;
        }
        split.setDividerLocation((int) (available * ratio));
        return true;
    }

    private static int primarySize(JSplitPane split) {
        return split.getOrientation() == JSplitPane.HORIZONTAL_SPLIT
                ? split.getWidth()
                : split.getHeight();
    }
}
