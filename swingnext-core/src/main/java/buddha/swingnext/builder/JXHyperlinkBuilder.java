package buddha.swingnext.builder;

import org.jdesktop.swingx.JXHyperlink;

import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * SwingX {@link JXHyperlink} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xHyperlink(...)} 创建。</p>
 */
public final class JXHyperlinkBuilder extends ComponentBuilder<JXHyperlink, JXHyperlinkBuilder> {

    private String text;
    private Boolean clicked;
    private final List<Consumer<ActionEvent>> handlers = new ArrayList<>();

    public JXHyperlinkBuilder() {
    }

    public JXHyperlinkBuilder(String text) {
        this.text = text;
    }

    public JXHyperlinkBuilder text(String text) {
        this.text = text;
        return this;
    }

    public JXHyperlinkBuilder clicked(boolean clicked) {
        this.clicked = clicked;
        return this;
    }

    public JXHyperlinkBuilder onClick(Consumer<ActionEvent> handler) {
        handlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JXHyperlink create() {
        return new JXHyperlink();
    }

    @Override
    protected void apply(JXHyperlink link) {
        super.apply(link);
        if (text != null) {
            link.setText(text);
        }
        if (clicked != null) {
            link.setClicked(clicked);
        }
        for (Consumer<ActionEvent> handler : handlers) {
            link.addActionListener(handler::accept);
        }
    }
}
