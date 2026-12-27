package buddha.swinglet.builder;

import buddha.swinglet.component.JCollapse;
import buddha.swinglet.component.JCollapsePanel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * {@link JCollapse} 的链式 Builder。
 *
 * <pre>{@code
 * JCollapse group = Swinglet.collapse()
 *         .panel(Swinglet.collapsePanel("基本信息").content(form))
 *         .panel(Swinglet.collapsePanel("高级设置").content(advanced))
 *         .accordion(true)
 *         .build();
 * }</pre>
 */
public final class JCollapseBuilder extends ComponentBuilder<JCollapse, JCollapseBuilder> {

    private final List<JCollapsePanel> panels = new ArrayList<>();
    private boolean accordion;
    private boolean bordered = true;

    /**
     * 通常通过 {@code Swinglet.collapse()} 创建。
     */
    public JCollapseBuilder() {
    }

    /**
     * 添加一个折叠面板。
     *
     * @param panel 折叠面板
     * @return {@code this}
     */
    public JCollapseBuilder panel(JCollapsePanel panel) {
        panels.add(Objects.requireNonNull(panel, "panel"));
        return this;
    }

    /**
     * 添加一个折叠面板，Builder 会立即构建为原生组件。
     *
     * @param builder 折叠面板 Builder
     * @return {@code this}
     */
    public JCollapseBuilder panel(Builder<? extends JCollapsePanel> builder) {
        Objects.requireNonNull(builder, "builder");
        return panel(builder.build());
    }

    /**
     * 是否启用手风琴模式（同一时刻只允许一个面板展开）。默认关闭。
     *
     * @param accordion 是否启用
     * @return {@code this}
     */
    public JCollapseBuilder accordion(boolean accordion) {
        this.accordion = accordion;
        return this;
    }

    /**
     * 是否显示分组外边框。默认显示。
     *
     * @param bordered 是否显示
     * @return {@code this}
     */
    public JCollapseBuilder bordered(boolean bordered) {
        this.bordered = bordered;
        return this;
    }

    @Override
    protected JCollapse create() {
        return new JCollapse();
    }

    @Override
    protected void apply(JCollapse collapse) {
        super.apply(collapse);
        for (JCollapsePanel panel : panels) {
            collapse.addPanel(panel);
        }
        collapse.setAccordion(accordion);
        collapse.setBordered(bordered);
    }
}
