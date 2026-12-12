package buddha.swingnext.builder;


import javax.swing.Icon;
import javax.swing.JButton;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JButton} 的链式 Builder。
 *
 * <p>通常通过 {@code SwingNext.button(...)} 创建，例如：</p>
 * <pre>{@code
 * JButton save = SwingNext.button("保存")
 *         .primary()
 *         .onClick(e -> save())
 *         .build();
 * }</pre>
 */
public final class ButtonBuilder extends ComponentBuilder<JButton, ButtonBuilder> {

    private final String text;
    private Icon icon;
    private ButtonVariant variant = ButtonVariant.DEFAULT;
    private final List<Consumer<ActionEvent>> onClickHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.button(...)} 创建。
     *
     * @param text 按钮文字
     */
    public ButtonBuilder(String text) {
        this.text = Objects.requireNonNull(text, "text");
    }

    public ButtonBuilder icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public ButtonBuilder variant(ButtonVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        return this;
    }

    /**
     * 主操作按钮。
     *
     * @return {@code this}
     */
    public ButtonBuilder primary() {
        return variant(ButtonVariant.PRIMARY);
    }

    /**
     * 次操作按钮。
     *
     * @return {@code this}
     */
    public ButtonBuilder secondary() {
        return variant(ButtonVariant.SECONDARY);
    }

    /**
     * 弱操作按钮。
     *
     * @return {@code this}
     */
    public ButtonBuilder ghost() {
        return variant(ButtonVariant.GHOST);
    }

    /**
     * 危险操作按钮。
     *
     * @return {@code this}
     */
    public ButtonBuilder danger() {
        return variant(ButtonVariant.DANGER);
    }

    /**
     * 链接样式按钮。
     *
     * @return {@code this}
     */
    public ButtonBuilder link() {
        return variant(ButtonVariant.LINK);
    }

    /**
     * 添加点击监听器。
     *
     * @param handler 点击处理逻辑
     * @return {@code this}
     */
    public ButtonBuilder onClick(Consumer<ActionEvent> handler) {
        onClickHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JButton create() {
        return new JButton();
    }

    @Override
    protected void apply(JButton button) {
        button.setText(text);
        if (icon != null) {
            button.setIcon(icon);
        }
        ButtonStyles.apply(button, variant);
        // 用户显式设置的样式/属性优先于语义默认值
        super.apply(button);
        for (Consumer<ActionEvent> handler : onClickHandlers) {
            button.addActionListener(handler::accept);
        }
    }
}
