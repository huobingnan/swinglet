package buddha.swingnext.builder;

import org.jdesktop.swingx.JXTaskPane;

import javax.swing.Icon;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * SwingX {@link JXTaskPane} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xTaskPane(...)} 创建。</p>
 */
public final class JXTaskPaneBuilder extends ComponentBuilder<JXTaskPane, JXTaskPaneBuilder> {

    private String title;
    private Icon icon;
    private Boolean collapsed;
    private Boolean animated;
    private final List<Component> components = new ArrayList<>();

    public JXTaskPaneBuilder() {
    }

    public JXTaskPaneBuilder(String title) {
        this.title = title;
    }

    public JXTaskPaneBuilder title(String title) {
        this.title = title;
        return this;
    }

    public JXTaskPaneBuilder icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public JXTaskPaneBuilder collapsed(boolean collapsed) {
        this.collapsed = collapsed;
        return this;
    }

    public JXTaskPaneBuilder animated(boolean animated) {
        this.animated = animated;
        return this;
    }

    public JXTaskPaneBuilder add(Component component) {
        components.add(Objects.requireNonNull(component, "component"));
        return this;
    }

    public JXTaskPaneBuilder add(Builder<? extends Component> builder) {
        Objects.requireNonNull(builder, "builder");
        return add(builder.build());
    }

    @Override
    protected JXTaskPane create() {
        return title == null ? new JXTaskPane() : new JXTaskPane(title);
    }

    @Override
    protected void apply(JXTaskPane pane) {
        super.apply(pane);
        if (title != null) {
            pane.setTitle(title);
        }
        if (icon != null) {
            pane.setIcon(icon);
        }
        if (collapsed != null) {
            pane.setCollapsed(collapsed);
        }
        if (animated != null) {
            pane.setAnimated(animated);
        }
        for (Component component : components) {
            pane.add(component);
        }
    }
}
