package buddha.swinglet.builder;

import buddha.swinglet.component.JEventPanel;
import buddha.swinglet.component.JSkeleton;
import buddha.swinglet.component.JSkeletonPanel;
import buddha.swinglet.component.JWatermark;
import buddha.swinglet.component.JWatermarkPanel;
import buddha.swinglet.component.ScrollablePanel;
import net.miginfocom.swing.MigLayout;

import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * {@link JEventPanel} + {@link MigLayout} 的链式 Builder。
 *
 * <p>MigLayout 的三段约束原样透传，框架只负责收集子组件和常用默认值：</p>
 * <pre>{@code
 * JEventPanel panel = Swinglet.panel("fill, insets 20", "[][grow,fill]", "[]12[]")
 *         .add(Swinglet.label("名称"))
 *         .add(nameField, "growx, wrap")
 *         .build();
 * }</pre>
 *
 * <p>开启 {@link #scrollable(boolean)} 后，内容超出可用高度时会出现纵向滚动条：</p>
 * <pre>{@code
 * JEventPanel panel = Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]8[]8[]")
 *         .add(Swinglet.label("第 1 行"))
 *         // ...
 *         .scrollable(true)
 *         .build();
 * }</pre>
 */
public final class PanelBuilder extends ComponentBuilder<JEventPanel, PanelBuilder> {

    private final String layoutConstraints;
    private final String columnConstraints;
    private final String rowConstraints;
    private final List<Child> children = new ArrayList<>();
    private Boolean opaque;
    private boolean scrollable;
    private JWatermark watermark;
    private WatermarkBuilder watermarkBuilder;
    private JSkeleton skeleton;
    private SkeletonBuilder skeletonBuilder;
    private boolean loading;

    /**
     * 通常通过 {@code Swinglet.panel(...)} 创建。
     *
     * @param layoutConstraints MigLayout 布局约束
     * @param columnConstraints MigLayout 列约束
     * @param rowConstraints    MigLayout 行约束
     */
    public PanelBuilder(String layoutConstraints, String columnConstraints, String rowConstraints) {
        this.layoutConstraints = layoutConstraints == null ? "" : layoutConstraints;
        this.columnConstraints = columnConstraints == null ? "" : columnConstraints;
        this.rowConstraints = rowConstraints == null ? "" : rowConstraints;
    }

    /**
     * 添加原生组件。
     *
     * @param component 组件
     * @return {@code this}
     */
    public PanelBuilder add(Component component) {
        return add(component, "");
    }

    /**
     * 添加原生组件，并指定 MigLayout 组件约束。
     *
     * @param component   组件
     * @param constraints MigLayout 组件约束，例如 {@code "growx, wrap"}
     * @return {@code this}
     */
    public PanelBuilder add(Component component, String constraints) {
        children.add(new Child(
                Objects.requireNonNull(component, "component"),
                constraints == null ? "" : constraints));
        return this;
    }

    /**
     * 添加一个 Builder，立即构建为原生组件。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public PanelBuilder add(Builder<? extends Component> builder) {
        return add(builder, "");
    }

    /**
     * 添加一个 Builder，并指定 MigLayout 组件约束。
     *
     * @param builder     组件 Builder
     * @param constraints MigLayout 组件约束
     * @return {@code this}
     */
    public PanelBuilder add(Builder<? extends Component> builder, String constraints) {
        Objects.requireNonNull(builder, "builder");
        return add(builder.build(), constraints);
    }

    public PanelBuilder opaque(boolean opaque) {
        this.opaque = opaque;
        return this;
    }

    /**
     * 内容超出可用高度时是否启用纵向滚动。默认关闭。
     *
     * <p>开启后面板内部结构变为「外层面板 → 滚动面板 → 内容面板」：MigLayout
     * 约束作用在内容面板上，内容宽度始终跟随视口，高度按内容撑开；父容器分配
     * 的高度小于内容高度时出现纵向滚动条。</p>
     *
     * @param scrollable 是否启用滚动
     * @return {@code this}
     */
    public PanelBuilder scrollable(boolean scrollable) {
        this.scrollable = scrollable;
        return this;
    }

    /**
     * 给面板加水印。
     *
     * <p>水印平铺绘制在内容之上，文字、方向与密度都可以继续用
     * {@link WatermarkBuilder} 调整：</p>
     *
     * <pre>{@code
     * JEventPanel panel = Swinglet.panel("fill")
     *         .watermark(Swinglet.watermark("内部资料")
     *                 .direction(WatermarkDirection.DIAGONAL)
     *                 .density(WatermarkDensity.DENSE)
     *                 .build())
     *         .build();
     * }</pre>
     *
     * @param text 水印文字
     * @return {@code this}
     */
    public PanelBuilder watermark(String text) {
        return watermark(new WatermarkBuilder().text(text));
    }

    /**
     * 给面板加水印。
     *
     * <p>传入已构建好的水印实例，可以在运行时继续调整文字、方向与密度，调整后
     * 面板立即重绘。</p>
     *
     * @param watermark 水印
     * @return {@code this}
     */
    public PanelBuilder watermark(JWatermark watermark) {
        this.watermark = watermark;
        this.watermarkBuilder = null;
        return this;
    }

    /**
     * 给面板加水印。
     *
     * <p>水印 Builder 在面板构建时才会 {@code build()}，因此同一个 Builder 只能用于
     * 一个面板；需要在多个面板复用同一份配置时，先构建出 {@link JWatermark} 实例
     * 再分别传入。</p>
     *
     * @param builder 水印 Builder
     * @return {@code this}
     */
    public PanelBuilder watermark(WatermarkBuilder builder) {
        this.watermarkBuilder = builder;
        this.watermark = null;
        return this;
    }

    /**
     * 给面板加骨架屏：面板刷新或等待数据时展示默认骨架框。
     *
     * <p>骨架屏 Builder 在面板构建时才会 {@code build()}，因此同一个 Builder 只能用于
     * 一个面板；需要在运行时调整骨架（行数、动画等），请先构建出 {@link JSkeleton}
     * 实例再传入。</p>
     *
     * <pre>{@code
     * JEventPanel panel = Swinglet.panel("fill")
     *         .add(Swinglet.label("名称"))
     *         .skeleton(Swinglet.skeleton().rows(3).build())
     *         .build();
     * }</pre>
     *
     * @param builder 骨架屏 Builder
     * @return {@code this}
     */
    public PanelBuilder skeleton(SkeletonBuilder builder) {
        this.skeletonBuilder = builder;
        this.skeleton = null;
        return this;
    }

    /**
     * 给面板加骨架屏。
     *
     * <p>传入已构建好的骨架实例，可以在运行时调整行数、头像、动画等；保留这个实例
     * 还能在运行时控制面板的显隐，不必把面板转换成 {@link JSkeletonPanel}：</p>
     *
     * <pre>{@code
     * JSkeleton skeleton = Swinglet.skeleton().rows(3).build();
     *
     * JEventPanel panel = Swinglet.panel("fill")
     *         .add(Swinglet.label("名称"))
     *         .skeleton(skeleton)
     *         .build();
     *
     * skeleton.showSkeleton();   // 展示骨架框
     * skeleton.hideSkeleton();   // 恢复内容
     * }</pre>
     *
     * @param skeleton 骨架屏
     * @return {@code this}
     */
    public PanelBuilder skeleton(JSkeleton skeleton) {
        this.skeleton = skeleton;
        this.skeletonBuilder = null;
        return this;
    }

    /**
     * 面板初始是否展示骨架框。
     *
     * <p>只有配置了骨架屏才有意义；默认 {@code false}，即面板初始展示内容。</p>
     *
     * @param loading 是否展示骨架框
     * @return {@code this}
     */
    public PanelBuilder loading(boolean loading) {
        this.loading = loading;
        return this;
    }

    @Override
    protected JEventPanel create() {
        JWatermark resolved = resolveWatermark();
        JSkeleton resolvedSkeleton = resolveSkeleton();
        if (resolvedSkeleton != null) {
            JSkeletonPanel panel = new JSkeletonPanel(resolvedSkeleton, resolved, loading);
            if (!scrollable) {
                // 非滚动模式：MigLayout 作用在内容卡上，骨架卡独立占位。
                panel.getContentCard().setLayout(createLayout());
            }
            return panel;
        }
        if (scrollable) {
            // 可滚动：外层面板只负责承载滚动面板，内容面板在视口里。
            return resolved == null
                    ? new JEventPanel(new BorderLayout())
                    : new JWatermarkPanel(new BorderLayout(), resolved);
        }
        return resolved == null
                ? new JEventPanel(createLayout())
                : new JWatermarkPanel(createLayout(), resolved);
    }

    private JWatermark resolveWatermark() {
        if (watermarkBuilder != null) {
            JWatermark built = watermarkBuilder.build();
            watermarkBuilder = null;
            return built;
        }
        return watermark;
    }

    private JSkeleton resolveSkeleton() {
        if (skeletonBuilder != null) {
            JSkeleton built = skeletonBuilder.build();
            skeletonBuilder = null;
            return built;
        }
        return skeleton;
    }

    private MigLayout createLayout() {
        MigLayout layout;
        if (rowConstraints.isEmpty()) {
            layout = columnConstraints.isEmpty()
                    ? new MigLayout(layoutConstraints)
                    : new MigLayout(layoutConstraints, columnConstraints);
        } else {
            layout = new MigLayout(layoutConstraints, columnConstraints, rowConstraints);
        }
        return layout;
    }

    @Override
    protected void apply(JEventPanel panel) {
        super.apply(panel);
        if (opaque != null) {
            panel.setOpaque(opaque);
        }

        // 骨架面板：子组件进内容卡，骨架卡独立占位。
        Container target = panel instanceof JSkeletonPanel skeletonPanel
                ? skeletonPanel.getContentCard()
                : panel;

        if (scrollable) {
            ScrollablePanel content = new ScrollablePanel(createLayout());
            content.setOpaque(panel.isOpaque());
            content.setBackground(panel.getBackground());
            for (Child child : children) {
                content.add(child.component(), child.constraints());
            }
            target.add(createScrollPane(content), BorderLayout.CENTER);
            return;
        }

        for (Child child : children) {
            target.add(child.component(), child.constraints());
        }
    }

    private static JScrollPane createScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private record Child(Component component, String constraints) {
    }
}
