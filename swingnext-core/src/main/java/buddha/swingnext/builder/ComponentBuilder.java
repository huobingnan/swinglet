package buddha.swingnext.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.JComponent;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 所有 Swing 组件 Builder 的公共基类。
 *
 * <p>只提供跨组件通用的配置；组件特有的能力放在各自的 Builder 中。少量没有
 * 链式方法的属性可以通过 {@link #customize(java.util.function.Consumer)} 或
 * {@link #clientProperty(String, Object)} 设置。</p>
 *
 * @param <T> 组件类型
 * @param <B> 具体 Builder 类型
 */
public abstract class ComponentBuilder<T extends JComponent, B extends ComponentBuilder<T, B>>
        extends AbstractBuilder<T, B> {

    private String name;
    private String tooltip;
    private Boolean enabled;
    private Boolean visible;
    private Font font;
    private Color foreground;
    private Color background;
    private Border border;
    private Dimension preferredSize;
    private Dimension minimumSize;
    private Dimension maximumSize;
    private Float alignmentX;
    private Float alignmentY;
    private final Map<String, Object> clientProperties = new LinkedHashMap<>();

    public B name(String name) {
        this.name = name;
        return self();
    }

    public B tooltip(String tooltip) {
        this.tooltip = tooltip;
        return self();
    }

    public B enabled(boolean enabled) {
        this.enabled = enabled;
        return self();
    }

    public B visible(boolean visible) {
        this.visible = visible;
        return self();
    }

    public B font(Font font) {
        this.font = font;
        return self();
    }

    public B foreground(Color foreground) {
        this.foreground = foreground;
        return self();
    }

    public B background(Color background) {
        this.background = background;
        return self();
    }

    public B border(Border border) {
        this.border = border;
        return self();
    }

    public B preferredSize(int width, int height) {
        return preferredSize(new Dimension(width, height));
    }

    public B preferredSize(Dimension size) {
        this.preferredSize = size;
        return self();
    }

    public B minimumSize(int width, int height) {
        return minimumSize(new Dimension(width, height));
    }

    public B minimumSize(Dimension size) {
        this.minimumSize = size;
        return self();
    }

    public B maximumSize(int width, int height) {
        return maximumSize(new Dimension(width, height));
    }

    public B maximumSize(Dimension size) {
        this.maximumSize = size;
        return self();
    }

    public B alignmentX(float alignmentX) {
        this.alignmentX = alignmentX;
        return self();
    }

    public B alignmentY(float alignmentY) {
        this.alignmentY = alignmentY;
        return self();
    }

    /**
     * 设置 FlatLaf 的 {@code style} 客户端属性。
     *
     * @param style FlatLaf style 字符串
     * @return {@code this}
     */
    public B style(String style) {
        return clientProperty(FlatClientProperties.STYLE, style);
    }

    /**
     * 设置 FlatLaf 的 {@code styleClass} 客户端属性。
     *
     * @param styleClass style class 名称
     * @return {@code this}
     */
    public B styleClass(String styleClass) {
        return clientProperty(FlatClientProperties.STYLE_CLASS, styleClass);
    }

    /**
     * 设置任意客户端属性。
     *
     * @param key   属性名
     * @param value 属性值
     * @return {@code this}
     */
    public B clientProperty(String key, Object value) {
        Objects.requireNonNull(key, "key");
        if (value == null) {
            clientProperties.remove(key);
        } else {
            clientProperties.put(key, value);
        }
        return self();
    }

    @Override
    protected void apply(T target) {
        if (name != null) {
            target.setName(name);
        }
        if (tooltip != null) {
            target.setToolTipText(tooltip);
        }
        if (enabled != null) {
            target.setEnabled(enabled);
        }
        if (visible != null) {
            target.setVisible(visible);
        }
        if (font != null) {
            target.setFont(font);
        }
        if (foreground != null) {
            target.setForeground(foreground);
        }
        if (background != null) {
            target.setBackground(background);
        }
        if (border != null) {
            target.setBorder(border);
        }
        if (preferredSize != null) {
            target.setPreferredSize(preferredSize);
        }
        if (minimumSize != null) {
            target.setMinimumSize(minimumSize);
        }
        if (maximumSize != null) {
            target.setMaximumSize(maximumSize);
        }
        if (alignmentX != null) {
            target.setAlignmentX(alignmentX);
        }
        if (alignmentY != null) {
            target.setAlignmentY(alignmentY);
        }
        clientProperties.forEach(target::putClientProperty);
    }
}
