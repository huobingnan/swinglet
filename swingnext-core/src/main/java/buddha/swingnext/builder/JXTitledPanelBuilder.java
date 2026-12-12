package buddha.swingnext.builder;

import org.jdesktop.swingx.JXTitledPanel;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;

/**
 * SwingX {@link JXTitledPanel} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xTitledPanel(...)} 创建。</p>
 */
public final class JXTitledPanelBuilder extends ComponentBuilder<JXTitledPanel, JXTitledPanelBuilder> {

    private String title;
    private Component content;
    private JComponent leftDecoration;
    private JComponent rightDecoration;

    public JXTitledPanelBuilder() {
    }

    public JXTitledPanelBuilder(String title) {
        this.title = title;
    }

    public JXTitledPanelBuilder title(String title) {
        this.title = title;
        return this;
    }

    public JXTitledPanelBuilder content(Component content) {
        this.content = content;
        return this;
    }

    public JXTitledPanelBuilder leftDecoration(JComponent decoration) {
        this.leftDecoration = decoration;
        return this;
    }

    public JXTitledPanelBuilder rightDecoration(JComponent decoration) {
        this.rightDecoration = decoration;
        return this;
    }

    @Override
    protected JXTitledPanel create() {
        return new JXTitledPanel();
    }

    @Override
    protected void apply(JXTitledPanel panel) {
        super.apply(panel);
        if (title != null) {
            panel.setTitle(title);
        }
        if (content != null) {
            panel.setContentContainer(asContainer(content));
        }
        if (leftDecoration != null) {
            panel.setLeftDecoration(leftDecoration);
        }
        if (rightDecoration != null) {
            panel.setRightDecoration(rightDecoration);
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
