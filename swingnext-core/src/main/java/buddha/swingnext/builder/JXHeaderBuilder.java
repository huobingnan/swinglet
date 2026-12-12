package buddha.swingnext.builder;

import org.jdesktop.swingx.JXHeader;

import javax.swing.Icon;

/**
 * SwingX {@link JXHeader} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xHeader(...)} 创建。</p>
 */
public final class JXHeaderBuilder extends ComponentBuilder<JXHeader, JXHeaderBuilder> {

    private String title;
    private String description;
    private Icon icon;
    private JXHeader.IconPosition iconPosition;

    public JXHeaderBuilder() {
    }

    public JXHeaderBuilder(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public JXHeaderBuilder title(String title) {
        this.title = title;
        return this;
    }

    public JXHeaderBuilder description(String description) {
        this.description = description;
        return this;
    }

    public JXHeaderBuilder icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public JXHeaderBuilder iconPosition(JXHeader.IconPosition iconPosition) {
        this.iconPosition = iconPosition;
        return this;
    }

    @Override
    protected JXHeader create() {
        return new JXHeader();
    }

    @Override
    protected void apply(JXHeader header) {
        super.apply(header);
        if (title != null) {
            header.setTitle(title);
        }
        if (description != null) {
            header.setDescription(description);
        }
        if (icon != null) {
            header.setIcon(icon);
        }
        if (iconPosition != null) {
            header.setIconPosition(iconPosition);
        }
    }
}
