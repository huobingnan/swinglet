package buddha.swingnext.builder;

import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.JXTaskPaneContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * SwingX {@link JXTaskPaneContainer} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xTaskPaneContainer()} 创建。</p>
 */
public final class JXTaskPaneContainerBuilder
        extends AbstractBuilder<JXTaskPaneContainer, JXTaskPaneContainerBuilder> {

    private final List<JXTaskPane> panes = new ArrayList<>();

    public JXTaskPaneContainerBuilder() {
    }

    public JXTaskPaneContainerBuilder add(JXTaskPane pane) {
        panes.add(Objects.requireNonNull(pane, "pane"));
        return this;
    }

    public JXTaskPaneContainerBuilder add(JXTaskPaneBuilder builder) {
        Objects.requireNonNull(builder, "builder");
        return add(builder.build());
    }

    @Override
    protected JXTaskPaneContainer create() {
        return new JXTaskPaneContainer();
    }

    @Override
    protected void apply(JXTaskPaneContainer container) {
        for (JXTaskPane pane : panes) {
            container.add(pane);
        }
    }
}
