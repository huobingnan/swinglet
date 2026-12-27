package buddha.swinglet.builder;

import buddha.swinglet.component.CollapseIconPosition;
import buddha.swinglet.component.CollapseSize;
import buddha.swinglet.component.JCollapsePanel;

import java.awt.Component;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JCollapsePanel} 的链式 Builder。
 *
 * <pre>{@code
 * JCollapsePanel panel = Swinglet.collapsePanel("基本信息")
 *         .content(form)
 *         .expanded(true)
 *         .onToggle(expanded -> status.setText(expanded ? "展开" : "折叠"))
 *         .build();
 * }</pre>
 */
public final class JCollapsePanelBuilder extends ComponentBuilder<JCollapsePanel, JCollapsePanelBuilder> {

    private String title = "";
    private Component content;
    private Component extra;
    private boolean expanded = true;
    private boolean collapsible = true;
    private CollapseIconPosition iconPosition = CollapseIconPosition.LEFT;
    private CollapseSize size = CollapseSize.MEDIUM;
    private Consumer<Boolean> onToggle;

    /**
     * 通常通过 {@code Swinglet.collapsePanel(...)} 创建。
     */
    public JCollapsePanelBuilder() {
    }

    /**
     * 通常通过 {@code Swinglet.collapsePanel(...)} 创建。
     *
     * @param title 头部标题
     */
    public JCollapsePanelBuilder(String title) {
        this.title = title == null ? "" : title;
    }

    /**
     * 设置头部标题。
     *
     * @param title 标题
     * @return {@code this}
     */
    public JCollapsePanelBuilder title(String title) {
        this.title = title == null ? "" : title;
        return this;
    }

    /**
     * 设置内容组件。
     *
     * @param content 内容组件
     * @return {@code this}
     */
    public JCollapsePanelBuilder content(Component content) {
        this.content = content;
        return this;
    }

    /**
     * 设置内容组件，Builder 会立即构建为原生组件。
     *
     * @param builder 内容 Builder
     * @return {@code this}
     */
    public JCollapsePanelBuilder content(Builder<? extends Component> builder) {
        Objects.requireNonNull(builder, "builder");
        return content(builder.build());
    }

    /**
     * 设置头部右侧的附加内容（对应 Ant Design 的 {@code extra}）。
     *
     * @param extra 附加内容
     * @return {@code this}
     */
    public JCollapsePanelBuilder extra(Component extra) {
        this.extra = extra;
        return this;
    }

    /**
     * 是否默认展开。默认展开。
     *
     * @param expanded 是否展开
     * @return {@code this}
     */
    public JCollapsePanelBuilder expanded(boolean expanded) {
        this.expanded = expanded;
        return this;
    }

    /**
     * 是否允许用户折叠。默认允许。
     *
     * @param collapsible 是否允许折叠
     * @return {@code this}
     */
    public JCollapsePanelBuilder collapsible(boolean collapsible) {
        this.collapsible = collapsible;
        return this;
    }

    /**
     * 设置展开箭头位置。默认在左侧。
     *
     * @param position 箭头位置
     * @return {@code this}
     */
    public JCollapsePanelBuilder iconPosition(CollapseIconPosition position) {
        this.iconPosition = position != null ? position : CollapseIconPosition.LEFT;
        return this;
    }

    /**
     * 设置尺寸等级。默认 {@link CollapseSize#MEDIUM}。
     *
     * <p>影响头部内边距、标题字号、箭头尺寸与内容内边距。</p>
     *
     * @param size 尺寸等级
     * @return {@code this}
     */
    public JCollapsePanelBuilder size(CollapseSize size) {
        this.size = size != null ? size : CollapseSize.MEDIUM;
        return this;
    }

    /**
     * 注册展开状态变化回调，参数为切换后的状态。
     *
     * @param listener 回调
     * @return {@code this}
     */
    public JCollapsePanelBuilder onToggle(Consumer<Boolean> listener) {
        this.onToggle = listener;
        return this;
    }

    @Override
    protected JCollapsePanel create() {
        return new JCollapsePanel(title);
    }

    @Override
    protected void apply(JCollapsePanel panel) {
        super.apply(panel);
        panel.setTitle(title);
        if (content != null) {
            panel.setContent(content);
        }
        if (extra != null) {
            panel.setExtra(extra);
        }
        panel.setCollapsible(collapsible);
        panel.setIconPosition(iconPosition);
        panel.setCollapseSize(size);
        panel.setExpanded(expanded);
        // 回调最后设置，构建期的状态切换不应触发回调。
        panel.setOnToggle(onToggle);
    }
}
