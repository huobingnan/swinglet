package buddha.swingnext.builder;

import org.jdesktop.swingx.JXStatusBar;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * SwingX {@link JXStatusBar} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xStatusBar()} 创建。</p>
 */
public final class JXStatusBarBuilder extends ComponentBuilder<JXStatusBar, JXStatusBarBuilder> {

    private final List<Component> components = new ArrayList<>();
    private Boolean resizeHandle;

    public JXStatusBarBuilder() {
    }

    public JXStatusBarBuilder add(Component component) {
        components.add(Objects.requireNonNull(component, "component"));
        return this;
    }

    public JXStatusBarBuilder add(Builder<? extends Component> builder) {
        Objects.requireNonNull(builder, "builder");
        return add(builder.build());
    }

    public JXStatusBarBuilder resizeHandle(boolean enabled) {
        this.resizeHandle = enabled;
        return this;
    }

    @Override
    protected JXStatusBar create() {
        return new JXStatusBar();
    }

    @Override
    protected void apply(JXStatusBar statusBar) {
        super.apply(statusBar);
        if (resizeHandle != null) {
            statusBar.setResizeHandleEnabled(resizeHandle);
        }
        for (Component component : components) {
            statusBar.add(component);
        }
    }
}
