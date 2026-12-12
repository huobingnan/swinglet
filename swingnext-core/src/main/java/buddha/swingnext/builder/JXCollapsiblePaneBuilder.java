package buddha.swingnext.builder;

import org.jdesktop.swingx.JXCollapsiblePane;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;

/**
 * SwingX {@link JXCollapsiblePane} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xCollapsiblePane()} 创建。</p>
 */
public final class JXCollapsiblePaneBuilder
        extends ComponentBuilder<JXCollapsiblePane, JXCollapsiblePaneBuilder> {

    private JXCollapsiblePane.Direction direction;
    private Boolean collapsed;
    private Boolean animated;
    private Component content;

    public JXCollapsiblePaneBuilder() {
    }

    public JXCollapsiblePaneBuilder direction(JXCollapsiblePane.Direction direction) {
        this.direction = direction;
        return this;
    }

    public JXCollapsiblePaneBuilder collapsed(boolean collapsed) {
        this.collapsed = collapsed;
        return this;
    }

    public JXCollapsiblePaneBuilder animated(boolean animated) {
        this.animated = animated;
        return this;
    }

    public JXCollapsiblePaneBuilder content(Component content) {
        this.content = content;
        return this;
    }

    @Override
    protected JXCollapsiblePane create() {
        return direction == null
                ? new JXCollapsiblePane()
                : new JXCollapsiblePane(direction);
    }

    @Override
    protected void apply(JXCollapsiblePane pane) {
        super.apply(pane);
        if (collapsed != null) {
            pane.setCollapsed(collapsed);
        }
        if (animated != null) {
            pane.setAnimated(animated);
        }
        if (content != null) {
            pane.setContentPane(asContainer(content));
        }
    }

    private static Container asContainer(Component component) {
        if (component instanceof Container container) {
            return container;
        }
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(component, BorderLayout.CENTER);
        return wrapper;
    }
}
