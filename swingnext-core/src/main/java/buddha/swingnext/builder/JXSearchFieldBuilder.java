package buddha.swingnext.builder;

import org.jdesktop.swingx.JXSearchField;

import java.awt.event.ActionListener;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * SwingX {@link JXSearchField} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xSearchField()} 创建。</p>
 */
public final class JXSearchFieldBuilder extends ComponentBuilder<JXSearchField, JXSearchFieldBuilder> {

    private String text;
    private JXSearchField.SearchMode searchMode;
    private Integer instantSearchDelay;
    private Consumer<String> onSearch;

    public JXSearchFieldBuilder() {
    }

    public JXSearchFieldBuilder(String text) {
        this.text = text;
    }

    public JXSearchFieldBuilder text(String text) {
        this.text = text;
        return this;
    }

    public JXSearchFieldBuilder searchMode(JXSearchField.SearchMode searchMode) {
        this.searchMode = searchMode;
        return this;
    }

    /**
     * 使用即时搜索模式。
     *
     * @param enabled 是否启用
     * @return {@code this}
     */
    public JXSearchFieldBuilder instantSearch(boolean enabled) {
        this.searchMode = enabled
                ? JXSearchField.SearchMode.INSTANT
                : JXSearchField.SearchMode.REGULAR;
        return this;
    }

    public JXSearchFieldBuilder instantSearchDelay(int delay) {
        this.instantSearchDelay = delay;
        return this;
    }

    public JXSearchFieldBuilder onSearch(Consumer<String> handler) {
        this.onSearch = Objects.requireNonNull(handler, "handler");
        return this;
    }

    @Override
    protected JXSearchField create() {
        return new JXSearchField();
    }

    @Override
    protected void apply(JXSearchField field) {
        super.apply(field);
        if (text != null) {
            field.setText(text);
        }
        if (searchMode != null) {
            field.setSearchMode(searchMode);
        }
        if (instantSearchDelay != null) {
            field.setInstantSearchDelay(instantSearchDelay);
        }
        if (onSearch != null) {
            ActionListener original = field.getFindAction();
            field.setFindAction(event -> {
                if (original != null) {
                    original.actionPerformed(event);
                }
                onSearch.accept(field.getText());
            });
        }
    }
}
