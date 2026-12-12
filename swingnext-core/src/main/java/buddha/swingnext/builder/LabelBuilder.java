package buddha.swingnext.builder;


import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.util.Objects;

/**
 * {@link JLabel} 的链式 Builder。
 *
 * <p>内置标题、副标题、正文、说明、弱化文字等语义变体，字体和颜色跟随当前 LAF。</p>
 */
public final class LabelBuilder extends ComponentBuilder<JLabel, LabelBuilder> {

    private final String text;
    private LabelVariant variant = LabelVariant.BODY;
    private Icon icon;
    private Integer iconTextGap;

    /**
     * 通常通过 {@code SwingNext.label(...)} 创建。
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

    @Override
    protected JLabel create() {
        return new JLabel();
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
