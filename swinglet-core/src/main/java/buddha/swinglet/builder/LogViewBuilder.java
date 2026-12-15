package buddha.swinglet.builder;

import buddha.swinglet.component.JLogView;

import java.util.Objects;

/**
 * {@link JLogView} 的链式 Builder。
 *
 * <pre>{@code
 * JLogView view = Swinglet.logView()
 *         .maxLines(5000)
 *         .wrap(true)
 *         .following(true)
 *         .build();
 * }</pre>
 */
public final class LogViewBuilder extends ComponentBuilder<JLogView, LogViewBuilder> {

    private int maxLines = 5000;
    private boolean wrap = true;
    private boolean following = true;
    private String text;

    public LogViewBuilder() {
    }

    /**
     * 最多保留的逻辑行数，默认 5000。
     *
     * @param maxLines 最大行数，必须大于 0
     * @return {@code this}
     */
    public LogViewBuilder maxLines(int maxLines) {
        if (maxLines <= 0) {
            throw new IllegalArgumentException("maxLines must be positive");
        }
        this.maxLines = maxLines;
        return this;
    }

    /**
     * 是否自动换行，默认 true。
     *
     * @param wrap 是否换行
     * @return {@code this}
     */
    public LogViewBuilder wrap(boolean wrap) {
        this.wrap = wrap;
        return this;
    }

    /**
     * 是否自动跟随最新日志，默认 true。
     *
     * @param following 是否跟随
     * @return {@code this}
     */
    public LogViewBuilder following(boolean following) {
        this.following = following;
        return this;
    }

    /**
     * 初始日志文本，按 INFO 级别写入，可包含换行和控制序列。
     *
     * @param text 初始文本
     * @return {@code this}
     */
    public LogViewBuilder text(String text) {
        this.text = Objects.requireNonNull(text, "text");
        return this;
    }

    @Override
    protected JLogView create() {
        return new JLogView();
    }

    @Override
    protected void apply(JLogView view) {
        // 先应用继承的字体/颜色，保证初始文本使用最终调色板。
        super.apply(view);
        view.setMaxLines(maxLines);
        view.setWrap(wrap);
        view.setFollowing(following);
        if (text != null) {
            view.append(text);
        }
    }
}
