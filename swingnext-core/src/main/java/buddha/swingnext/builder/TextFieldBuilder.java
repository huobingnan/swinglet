package buddha.swingnext.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.Document;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * {@link JTextField} 的链式 Builder。
 *
 * <p>内置 placeholder、清除按钮、前置/后置图标与组件、内边距、聚焦全选、数字输入、
 * 正则校验、文本变更/回车事件等常用能力，底层仍是原生 {@link JTextField}。前置/后置
 * 能力来自 FlatLaf 的客户端属性，因此需要 FlatLaf 作为当前 Look &amp; Feel
 * （{@code SwingNext.install()} 已处理）。</p>
 *
 * <p>同一侧的图标和组件互斥：后调用的方法会替换先前设置，避免图标与组件同时挤在输入
 * 框边缘。清除按钮与后置组件可以共存，FlatLaf 会依次摆放。</p>
 */
public final class TextFieldBuilder extends ComponentBuilder<JTextField, TextFieldBuilder> {

    private String text = "";
    private String placeholder;
    private boolean clearButton;
    private Integer columns;
    private Boolean editable;
    private Integer horizontalAlignment;
    private Icon leadingIcon;
    private Icon trailingIcon;
    private JComponent leadingComponent;
    private JComponent trailingComponent;
    private Insets padding;
    private Boolean selectAllOnFocus;
    private boolean numberInput;
    private int numberFractionDigits;
    private boolean numberAllowNegative = true;
    private Pattern validationPattern;
    private String validationMessage;
    private final List<Consumer<Boolean>> validationHandlers = new ArrayList<>();
    private final List<Consumer<String>> changeHandlers = new ArrayList<>();
    private final List<Consumer<ActionEvent>> enterHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.textField()} 创建。
     */
    public TextFieldBuilder() {
    }

    /**
     * 通常通过 {@code SwingNext.textField(String)} 创建。
     *
     * @param text 初始文本
     */
    public TextFieldBuilder(String text) {
        this.text = Objects.requireNonNull(text, "text");
    }

    public TextFieldBuilder text(String text) {
        this.text = Objects.requireNonNull(text, "text");
        return this;
    }

    /**
     * 设置空内容时显示的占位文字。
     *
     * @param placeholder 占位文字
     * @return {@code this}
     */
    public TextFieldBuilder placeholder(String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    /**
     * 是否显示右侧清除按钮。
     *
     * @param clearButton 是否显示
     * @return {@code this}
     */
    public TextFieldBuilder clearButton(boolean clearButton) {
        this.clearButton = clearButton;
        return this;
    }

    /**
     * 设置输入框左侧（前置）图标。会替换已设置的 {@link #leadingComponent(JComponent)}。
     *
     * @param icon 前置图标
     * @return {@code this}
     */
    public TextFieldBuilder leadingIcon(Icon icon) {
        this.leadingIcon = Objects.requireNonNull(icon, "icon");
        this.leadingComponent = null;
        return this;
    }

    /**
     * 设置输入框右侧（后置）图标。会替换已设置的 {@link #trailingComponent(JComponent)}。
     *
     * @param icon 后置图标
     * @return {@code this}
     */
    public TextFieldBuilder trailingIcon(Icon icon) {
        this.trailingIcon = Objects.requireNonNull(icon, "icon");
        this.trailingComponent = null;
        return this;
    }

    /**
     * 设置输入框左侧（前置）组件，例如单位标签、搜索图标或操作按钮。
     *
     * <p>组件会被加入输入框内部参与布局，尺寸由其 preferred size 决定；会替换已设置的
     * {@link #leadingIcon(Icon)}。</p>
     *
     * @param component 前置组件
     * @return {@code this}
     */
    public TextFieldBuilder leadingComponent(JComponent component) {
        this.leadingComponent = Objects.requireNonNull(component, "component");
        this.leadingIcon = null;
        return this;
    }

    /**
     * 设置输入框左侧（前置）组件，直接接受一个 Builder。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public TextFieldBuilder leadingComponent(Builder<? extends JComponent> builder) {
        Objects.requireNonNull(builder, "builder");
        return leadingComponent(builder.build());
    }

    /**
     * 设置输入框右侧（后置）组件，例如清空按钮、单位标签或搜索动作。
     *
     * <p>组件会被加入输入框内部参与布局，尺寸由其 preferred size 决定；会替换已设置的
     * {@link #trailingIcon(Icon)}。</p>
     *
     * @param component 后置组件
     * @return {@code this}
     */
    public TextFieldBuilder trailingComponent(JComponent component) {
        this.trailingComponent = Objects.requireNonNull(component, "component");
        this.trailingIcon = null;
        return this;
    }

    /**
     * 设置输入框右侧（后置）组件，直接接受一个 Builder。
     *
     * @param builder 组件 Builder
     * @return {@code this}
     */
    public TextFieldBuilder trailingComponent(Builder<? extends JComponent> builder) {
        Objects.requireNonNull(builder, "builder");
        return trailingComponent(builder.build());
    }

    /**
     * 设置输入框内容内边距。对应 FlatLaf 的 {@code JTextField.padding}，用于在前置/
     * 后置组件旁留出呼吸空间，不会替换输入框边框。
     *
     * @param padding 内边距
     * @return {@code this}
     */
    public TextFieldBuilder padding(Insets padding) {
        this.padding = Objects.requireNonNull(padding, "padding");
        return this;
    }

    /**
     * 设置输入框内容内边距。
     *
     * @param top    上
     * @param left   左
     * @param bottom 下
     * @param right  右
     * @return {@code this}
     */
    public TextFieldBuilder padding(int top, int left, int bottom, int right) {
        if (top < 0 || left < 0 || bottom < 0 || right < 0) {
            throw new IllegalArgumentException("padding must not be negative");
        }
        return padding(new Insets(top, left, bottom, right));
    }

    /**
     * 设置获得焦点时是否全选文本。
     *
     * <p>对应 FlatLaf 的 {@code JTextField.selectAllOnFocusPolicy}：{@code true} 映射为
     * {@code always}，{@code false} 映射为 {@code never}。不调用时保持 FlatLaf 默认策略。</p>
     *
     * @param selectAllOnFocus 是否全选
     * @return {@code this}
     */
    public TextFieldBuilder selectAllOnFocus(boolean selectAllOnFocus) {
        this.selectAllOnFocus = selectAllOnFocus;
        return this;
    }

    /**
     * 只允许输入整数（可带负号）。
     *
     * @return {@code this}
     */
    public TextFieldBuilder number() {
        return number(0, true);
    }

    /**
     * 只允许输入整数，可控制是否允许负号。
     *
     * @param allowNegative 是否允许负号
     * @return {@code this}
     */
    public TextFieldBuilder number(boolean allowNegative) {
        return number(0, allowNegative);
    }

    /**
     * 只允许输入小数，最多保留指定位数（可带负号）。
     *
     * @param maxFractionDigits 最大小数位数，{@code 0} 表示整数
     * @return {@code this}
     */
    public TextFieldBuilder number(int maxFractionDigits) {
        return number(maxFractionDigits, true);
    }

    /**
     * 只允许输入数字。
     *
     * <p>使用 {@link javax.swing.text.DocumentFilter} 在编辑时过滤输入：只接受数字、
     * 可选的负号和小数点，其中小数点固定为 {@code .}，不支持千分位。允许
     * {@code "-"}、{@code "."}、{@code "12."} 这类中间态，最终值由使用方解析；被拒绝
     * 的编辑不会改变输入框现有内容。</p>
     *
     * @param maxFractionDigits 最大小数位数，{@code 0} 表示整数
     * @param allowNegative     是否允许负号
     * @return {@code this}
     */
    public TextFieldBuilder number(int maxFractionDigits, boolean allowNegative) {
        if (maxFractionDigits < 0) {
            throw new IllegalArgumentException("maxFractionDigits must not be negative");
        }
        this.numberInput = true;
        this.numberFractionDigits = maxFractionDigits;
        this.numberAllowNegative = allowNegative;
        return this;
    }

    /**
     * 使用正则校验输入内容。
     *
     * <p>正则采用完整匹配（{@link java.util.regex.Matcher#matches()}）。文本变化时立即
     * 校验：不匹配时把输入框边框切换为 1px 错误色，并把 tooltip 和可访问描述改为错误
     * 提示；恢复匹配后还原原来的边框样式和提示。空文本视为通过，必填规则交给表单层
     * 处理。</p>
     *
     * @param regex 正则表达式
     * @return {@code this}
     */
    public TextFieldBuilder regex(String regex) {
        return regex(regex, "输入格式不正确");
    }

    /**
     * 使用正则校验输入内容，并指定错误提示。
     *
     * @param regex        正则表达式
     * @param errorMessage 错误提示；为 {@code null} 时不修改 tooltip
     * @return {@code this}
     */
    public TextFieldBuilder regex(String regex, String errorMessage) {
        Objects.requireNonNull(regex, "regex");
        return regex(Pattern.compile(regex), errorMessage);
    }

    /**
     * 使用预编译正则校验输入内容。
     *
     * @param pattern      预编译正则
     * @param errorMessage 错误提示；为 {@code null} 时不修改 tooltip
     * @return {@code this}
     */
    public TextFieldBuilder regex(Pattern pattern, String errorMessage) {
        this.validationPattern = Objects.requireNonNull(pattern, "pattern");
        this.validationMessage = errorMessage;
        return this;
    }

    /**
     * 监听校验结果。文本变化时回调，构建时不回调。
     *
     * @param handler 校验结果处理逻辑，{@code true} 表示通过
     * @return {@code this}
     */
    public TextFieldBuilder onValidation(Consumer<Boolean> handler) {
        validationHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    public TextFieldBuilder columns(int columns) {
        if (columns <= 0) {
            throw new IllegalArgumentException("columns must be positive");
        }
        this.columns = columns;
        return this;
    }

    public TextFieldBuilder editable(boolean editable) {
        this.editable = editable;
        return this;
    }

    public TextFieldBuilder horizontalAlignment(int horizontalAlignment) {
        this.horizontalAlignment = horizontalAlignment;
        return this;
    }

    /**
     * 监听文本变化（每次编辑都会触发）。
     *
     * @param handler 处理当前文本
     * @return {@code this}
     */
    public TextFieldBuilder onChange(Consumer<String> handler) {
        changeHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    /**
     * 监听回车。
     *
     * @param handler 回车处理逻辑
     * @return {@code this}
     */
    public TextFieldBuilder onEnter(Consumer<ActionEvent> handler) {
        enterHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JTextField create() {
        return new JTextField();
    }

    @Override
    protected void apply(JTextField field) {
        super.apply(field);

        field.setText(text);
        if (columns != null) {
            field.setColumns(columns);
        }
        if (editable != null) {
            field.setEditable(editable);
        }
        if (horizontalAlignment != null) {
            field.setHorizontalAlignment(horizontalAlignment);
        }
        if (placeholder != null) {
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        if (clearButton) {
            field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        }
        if (leadingIcon != null) {
            field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, leadingIcon);
        }
        if (trailingIcon != null) {
            field.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_ICON, trailingIcon);
        }
        if (leadingComponent != null) {
            field.putClientProperty(
                    FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT, leadingComponent);
        }
        if (trailingComponent != null) {
            field.putClientProperty(
                    FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, trailingComponent);
        }
        if (padding != null) {
            field.putClientProperty(FlatClientProperties.TEXT_FIELD_PADDING, padding);
        }
        if (selectAllOnFocus != null) {
            field.putClientProperty(
                    FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY,
                    selectAllOnFocus
                            ? FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY_ALWAYS
                            : FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY_NEVER);
        }
        if (numberInput) {
            Document document = field.getDocument();
            if (document instanceof AbstractDocument abstractDocument) {
                abstractDocument.setDocumentFilter(
                        new NumberInputFilter(numberFractionDigits, numberAllowNegative));
            }
        }
        if (validationPattern != null) {
            ValidationListener validation = new ValidationListener(
                    field, validationPattern, validationMessage, validationHandlers);
            field.getDocument().addDocumentListener(validation);
            // 初始文本也要反映校验状态，但不触发 onValidation（监听器约定只在变化时回调）
            validation.validate(false);
        }
        if (!changeHandlers.isEmpty()) {
            field.getDocument().addDocumentListener(new ChangeListener(field, changeHandlers));
        }
        for (Consumer<ActionEvent> handler : enterHandlers) {
            field.addActionListener(handler::accept);
        }
    }

    private static final class ValidationListener implements DocumentListener {

        private final JTextField field;
        private final Pattern pattern;
        private final String errorMessage;
        private final List<Consumer<Boolean>> handlers;
        private final String baseTooltip;
        private final String baseStyle;
        private final String baseAccessibleDescription;
        private final String errorStyle;

        private ValidationListener(JTextField field, Pattern pattern, String errorMessage,
                                   List<Consumer<Boolean>> handlers) {
            this.field = field;
            this.pattern = pattern;
            this.errorMessage = errorMessage;
            this.handlers = List.copyOf(handlers);
            this.baseTooltip = field.getToolTipText();
            this.baseStyle = currentStyle(field);
            this.baseAccessibleDescription = field.getAccessibleContext().getAccessibleDescription();
            this.errorStyle = errorStyle(baseStyle);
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
            String value = field.getText();
            boolean valid = value.isEmpty() || pattern.matcher(value).matches();
            if (valid) {
                field.putClientProperty(FlatClientProperties.STYLE, baseStyle);
                field.setToolTipText(baseTooltip);
                field.getAccessibleContext().setAccessibleDescription(baseAccessibleDescription);
            } else {
                field.putClientProperty(FlatClientProperties.STYLE, errorStyle);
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

        private static String currentStyle(JTextField field) {
            Object style = field.getClientProperty(FlatClientProperties.STYLE);
            if (style instanceof String text && !text.isBlank()) {
                return text;
            }
            return null;
        }

        /**
         * 错误态只改边框颜色，不叠加 FlatLaf 的 outline 环（默认会额外画 3px）。
         * focusColor 同步为错误色，保证聚焦时焦点环与错误边框同色、总粗细与正常聚焦一致。
         * 使用 FlatLaf 的 {@code $} 引用，主题切换时仍能解析到当前主题的错误色。
         */
        private static String errorStyle(String baseStyle) {
            String error = "borderColor: $Component.error.focusedBorderColor"
                    + "; focusedBorderColor: $Component.error.focusedBorderColor"
                    + "; focusColor: $Component.error.focusedBorderColor";
            if (baseStyle == null) {
                return error;
            }
            String base = baseStyle.strip();
            if (base.endsWith(";")) {
                base = base.substring(0, base.length() - 1).strip();
            }
            return base.isEmpty() ? error : base + "; " + error;
        }
    }

    private static final class ChangeListener implements DocumentListener {

        private final JTextField field;
        private final List<Consumer<String>> handlers;

        private ChangeListener(JTextField field, List<Consumer<String>> handlers) {
            this.field = field;
            this.handlers = List.copyOf(handlers);
        }

        @Override
        public void insertUpdate(DocumentEvent event) {
            fire();
        }

        @Override
        public void removeUpdate(DocumentEvent event) {
            fire();
        }

        @Override
        public void changedUpdate(DocumentEvent event) {
            fire();
        }

        private void fire() {
            String value = field.getText();
            for (Consumer<String> handler : handlers) {
                handler.accept(value);
            }
        }
    }
}
