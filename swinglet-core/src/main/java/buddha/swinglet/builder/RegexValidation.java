package buddha.swinglet.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * 输入框的正则校验支持。
 *
 * <p>校验不通过时只切换 1px 错误色边框，不使用 FlatLaf 的 outline 环（默认会画约 3px），
 * 并把 tooltip 与可访问描述改为错误提示；恢复匹配后还原构建时的样式和提示。</p>
 *
 * <p>同时被 {@link TextFieldBuilder}、{@link PasswordFieldBuilder} 和
 * {@link TextAreaBuilder} 复用，密码框通过 {@code valueSupplier} 读取 char[]，避免依赖
 * JPasswordField 已过时的 {@code getText()}。</p>
 */
final class RegexValidation implements DocumentListener {

    private static final String ERROR_STYLE =
            "borderColor: $Component.error.focusedBorderColor"
                    + "; focusedBorderColor: $Component.error.focusedBorderColor"
                    + "; focusColor: $Component.error.focusedBorderColor";

    private final JTextComponent field;
    private final Supplier<String> valueSupplier;
    private final Pattern pattern;
    private final String errorMessage;
    private final List<Consumer<Boolean>> handlers;
    private final String baseTooltip;
    private final String baseStyle;
    private final String baseAccessibleDescription;

    private RegexValidation(JTextComponent field, Supplier<String> valueSupplier, Pattern pattern,
                            String errorMessage, List<Consumer<Boolean>> handlers) {
        this.field = field;
        this.valueSupplier = valueSupplier;
        this.pattern = pattern;
        this.errorMessage = errorMessage;
        this.handlers = List.copyOf(handlers);
        this.baseTooltip = field.getToolTipText();
        this.baseStyle = FlatStyles.current(field);
        this.baseAccessibleDescription = field.getAccessibleContext().getAccessibleDescription();
    }

    /**
     * 安装校验：立即同步一次外观，但不触发 {@code onValidation} 回调。
     *
     * @param field          输入组件
     * @param valueSupplier  当前文本的读取方式
     * @param pattern        正则
     * @param errorMessage   错误提示
     * @param handlers       校验结果回调
     */
    static void install(JTextComponent field, Supplier<String> valueSupplier, Pattern pattern,
                        String errorMessage, List<Consumer<Boolean>> handlers) {
        RegexValidation validation = new RegexValidation(
                field, valueSupplier, pattern, errorMessage, handlers);
        field.getDocument().addDocumentListener(validation);
        validation.validate(false);
    }

    @Override
    public void insertUpdate(DocumentEvent event) {
        validate(true);
    }

    @Override
    public void removeUpdate(DocumentEvent event) {
        validate(true);
    }

    @Override
    public void changedUpdate(DocumentEvent event) {
        validate(true);
    }

    private void validate(boolean notify) {
        String value = valueSupplier.get();
        boolean valid = value.isEmpty() || pattern.matcher(value).matches();
        if (valid) {
            field.putClientProperty(FlatClientProperties.STYLE, baseStyle);
            field.setToolTipText(baseTooltip);
            field.getAccessibleContext().setAccessibleDescription(baseAccessibleDescription);
        } else {
            field.putClientProperty(FlatClientProperties.STYLE, FlatStyles.merge(baseStyle, ERROR_STYLE));
            if (errorMessage != null) {
                field.setToolTipText(errorMessage);
                field.getAccessibleContext().setAccessibleDescription(errorMessage);
            }
        }
        if (notify) {
            for (Consumer<Boolean> handler : handlers) {
                handler.accept(valid);
            }
        }
    }
}
