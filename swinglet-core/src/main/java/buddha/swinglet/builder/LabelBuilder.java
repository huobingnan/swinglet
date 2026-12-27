package buddha.swinglet.builder;


import buddha.swinglet.component.JSelectableLabel;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JLabel} 的链式 Builder。
 *
 * <p>内置标题、副标题、正文、说明、弱化文字等语义变体，字体和颜色跟随当前 LAF。</p>
 *
 * <p>开启 {@link #selectable(boolean)} 后文本可以划选并复制（Ctrl/Cmd+C），组件仍然是
 * 原生 {@link JLabel}（实际是 {@link JSelectableLabel} 子类）。</p>
 */
public final class LabelBuilder extends ComponentBuilder<JLabel, LabelBuilder> {

    private final String text;
    private LabelVariant variant = LabelVariant.BODY;
    private Icon icon;
    private Integer iconTextGap;
    private boolean selectable;
    private final List<Consumer<String>> copyHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code Swinglet.label(...)} 创建。
     *
     * @param text 标签文字
     */
    public LabelBuilder(String text) {
        this.text = Objects.requireNonNull(text, "text");
    }

    public LabelBuilder variant(LabelVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        return this;
    }

    /**
     * 页面/区块大标题。
     *
     * @return {@code this}
     */
    public LabelBuilder title() {
        return variant(LabelVariant.TITLE);
    }

    /**
     * 区块副标题。
     *
     * @return {@code this}
     */
    public LabelBuilder subtitle() {
        return variant(LabelVariant.SUBTITLE);
    }

    /**
     * 正文。
     *
     * @return {@code this}
     */
    public LabelBuilder body() {
        return variant(LabelVariant.BODY);
    }

    /**
     * 辅助说明文字。
     *
     * @return {@code this}
     */
    public LabelBuilder caption() {
        return variant(LabelVariant.CAPTION);
    }

    /**
     * 弱化文字。
     *
     * @return {@code this}
     */
    public LabelBuilder muted() {
        return variant(LabelVariant.MUTED);
    }

    public LabelBuilder icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public LabelBuilder iconTextGap(int iconTextGap) {
        this.iconTextGap = iconTextGap;
        return this;
    }

    /**
     * 设置文本是否可选中复制。
     *
     * <p>开启后可以鼠标划选、双击选词、Ctrl/Cmd+C 复制、Ctrl/Cmd+A 全选，选区有高亮。
     * 组件仍然是 {@link JLabel}，图标与语义变体照旧生效。</p>
     *
     * <pre>{@code
     * JLabel label = Swinglet.label("订单号 12345")
     *         .selectable(true)
     *         .build();
     * }</pre>
     *
     * @param selectable 是否可选中复制
     * @return {@code this}
     */
    public LabelBuilder selectable(boolean selectable) {
        this.selectable = selectable;
        return this;
    }

    /**
     * 监听复制事件。
     *
     * <p>用户复制成功后回调，参数为被复制的文本。</p>
     *
     * @param handler 复制回调
     * @return {@code this}
     */
    public LabelBuilder onCopy(Consumer<String> handler) {
        copyHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JLabel create() {
        return selectable ? new JSelectableLabel() : new JLabel();
    }

    @Override
    protected void apply(JLabel label) {
        label.setText(text);
        if (icon != null) {
            label.setIcon(icon);
        }
        if (iconTextGap != null) {
            label.setIconTextGap(iconTextGap);
        }
        applyVariant(label);
        // 用户显式设置的字体/颜色优先
        super.apply(label);
        if (label instanceof JSelectableLabel selectableLabel) {
            for (Consumer<String> handler : copyHandlers) {
                selectableLabel.addCopyListener(handler);
            }
        }
    }

    private void applyVariant(JLabel label) {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = label.getFont();
        }
        if (base == null) {
            return;
        }

        switch (variant) {
            case TITLE -> label.setFont(base.deriveFont(Font.BOLD, base.getSize2D() + 8f));
            case SUBTITLE -> label.setFont(base.deriveFont(Font.BOLD, base.getSize2D() + 2f));
            case CAPTION -> label.setFont(base.deriveFont(Math.max(1f, base.getSize2D() - 1f)));
            case MUTED -> {
                label.setFont(base);
                Color muted = UIManager.getColor("Label.disabledForeground");
                if (muted != null) {
                    label.setForeground(muted);
                }
            }
            case BODY -> label.setFont(base);
        }
    }
}
