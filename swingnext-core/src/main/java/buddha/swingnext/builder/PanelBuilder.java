package buddha.swingnext.builder;

import buddha.swingnext.component.JEventPanel;
import net.miginfocom.swing.MigLayout;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * {@link JEventPanel} + {@link MigLayout} 的链式 Builder。
 *
 * <p>MigLayout 的三段约束原样透传，框架只负责收集子组件和常用默认值：</p>
 * <pre>{@code
 * JEventPanel panel = SwingNext.panel("fill, insets 20", "[][grow,fill]", "[]12[]")
 *         .add(SwingNext.label("名称"))
 *         .add(nameField, "growx, wrap")
 *         .build();
 * }</pre>
 */
public final class PanelBuilder extends ComponentBuilder<JEventPanel, PanelBuilder> {

    private final String layoutConstraints;
    private final String columnConstraints;
    private final String rowConstraints;
    private final List<Child> children = new ArrayList<>();
    private Boolean opaque;

    /**
     * 通常通过 {@code SwingNext.panel(...)} 创建。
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

    @Override
    protected JEventPanel create() {
        MigLayout layout;
        if (rowConstraints.isEmpty()) {
            layout = columnConstraints.isEmpty()
                    ? new MigLayout(layoutConstraints)
                    : new MigLayout(layoutConstraints, columnConstraints);
        } else {
            layout = new MigLayout(layoutConstraints, columnConstraints, rowConstraints);
        }
        return new JEventPanel(layout);
    }

    @Override
    protected void apply(JEventPanel panel) {
        super.apply(panel);
        if (opaque != null) {
            panel.setOpaque(opaque);
        }
        for (Child child : children) {
            panel.add(child.component(), child.constraints());
        }
    }

    private record Child(Component component, String constraints) {
    }
}
