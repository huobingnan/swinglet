package buddha.swingnext.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * {@link JPasswordField} 的链式 Builder。
 *
 * <p>内置 placeholder、清除按钮、前置/后置图标与组件、内边距、聚焦全选、密码 reveal
 * 按钮、Caps Lock 提示、正则校验、文本变更/回车事件等常用能力，底层仍是原生
 * {@link JPasswordField}。FlatLaf 相关能力需要 FlatLaf 作为当前 Look &amp; Feel
 * （{@code SwingNext.install()} 已处理）。</p>
 *
 * <p>出于安全考虑，{@link #onChange(Consumer)} 回调的是密码字符数组副本；需要字符串时
 * 由调用方自行转换和清理。</p>
 */
public final class PasswordFieldBuilder
        extends ComponentBuilder<JPasswordField, PasswordFieldBuilder> {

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
    private Character echoChar;
    private Boolean showRevealButton;
    private Boolean showCapsLock;
    private Pattern validationPattern;
    private String validationMessage;
    private final List<Consumer<Boolean>> validationHandlers = new ArrayList<>();
    private final List<Consumer<char[]>> changeHandlers = new ArrayList<>();
    private final List<Consumer<ActionEvent>> enterHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.passwordField()} 创建。
     */
    public PasswordFieldBuilder() {
    }

    /**
     * 通常通过 {@code SwingNext.passwordField(String)} 创建。
     *
     * @param text 初始密码
     */
    public PasswordFieldBuilder(String text) {
        this.text = Objects.requireNonNull(text, "text");
    }

    public PasswordFieldBuilder text(String text) {
        this.text = Objects.requireNonNull(text, "text");
        return this;
    }

    /**
     * 设置空内容时显示的占位文字。
     *
     * @param placeholder 占位文字
     * @return {@code this}
     */
    public PasswordFieldBuilder placeholder(String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    /**
     * 是否显示右侧清除按钮。
     *
     * @param clearButton 是否显示
     * @return {@code this}
     */
    public PasswordFieldBuilder clearButton(boolean clearButton) {
        this.clearButton = clearButton;
        return this;
    }

    /**
     * 设置输入框左侧（前置）图标。会替换已设置的 {@link #leadingComponent(JComponent)}。
     *
     * @param icon 前置图标
     * @return {@code this}
     */
    public PasswordFieldBuilder leadingIcon(Icon icon) {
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
    public PasswordFieldBuilder trailingIcon(Icon icon) {
        this.trailingIcon = Objects.requireNonNull(icon, "icon");
        this.trailingComponent = null;
        return this;
    }

    /**
     * 设置输入框左侧（前置）组件。
     *
     * @param component 前置组件
     * @return {@code this}
     */
    public PasswordFieldBuilder leadingComponent(JComponent component) {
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
    public PasswordFieldBuilder leadingComponent(Builder<? extends JComponent> builder) {
        Objects.requireNonNull(builder, "builder");
        return leadingComponent(builder.build());
    }

    /**
     * 设置输入框右侧（后置）组件。
     *
     * @param component 后置组件
     * @return {@code this}
     */
    public PasswordFieldBuilder trailingComponent(JComponent component) {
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
    public PasswordFieldBuilder trailingComponent(Builder<? extends JComponent> builder) {
        Objects.requireNonNull(builder, "builder");
        return trailingComponent(builder.build());
    }

    /**
     * 设置输入框内容内边距。对应 FlatLaf 的 {@code JTextField.padding}。
     *
     * @param padding 内边距
     * @return {@code this}
     */
    public PasswordFieldBuilder padding(Insets padding) {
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
    public PasswordFieldBuilder padding(int top, int left, int bottom, int right) {
        if (top < 0 || left < 0 || bottom < 0 || right < 0) {
            throw new IllegalArgumentException("padding must not be negative");
        }
        return padding(new Insets(top, left, bottom, right));
    }

    /**
     * 设置获得焦点时是否全选文本。
     *
     * @param selectAllOnFocus 是否全选
     * @return {@code this}
     */
    public PasswordFieldBuilder selectAllOnFocus(boolean selectAllOnFocus) {
        this.selectAllOnFocus = selectAllOnFocus;
        return this;
    }

    /**
     * 设置密码回显字符，例如 {@code '●'}。
     *
     * @param echoChar 回显字符
     * @return {@code this}
     */
    public PasswordFieldBuilder echoChar(char echoChar) {
        this.echoChar = echoChar;
        return this;
    }

    /**
     * 是否显示 FlatLaf 的密码 reveal 按钮（眼睛图标）。
     *
     * <p>FlatLaf 默认关闭，需要显式开启。点击后临时显示明文，适合登录/注册场景。</p>
     *
     * @param showRevealButton 是否显示
     * @return {@code this}
     */
    public PasswordFieldBuilder showRevealButton(boolean showRevealButton) {
        this.showRevealButton = showRevealButton;
        return this;
    }

    /**
     * 是否在 Caps Lock 开启时显示提示图标。
     *
     * <p>FlatLaf 默认开启，可用 {@code showCapsLock(false)} 关闭。</p>
     *
     * @param showCapsLock 是否显示
     * @return {@code this}
     */
    public PasswordFieldBuilder showCapsLock(boolean showCapsLock) {
        this.showCapsLock = showCapsLock;
        return this;
    }

    /**
     * 使用正则校验密码内容。
     *
     * <p>正则采用完整匹配，文本变化时立即校验，空文本视为通过。校验不通过时只切换
     * 1px 错误色边框，并把 tooltip 与可访问描述改为错误提示。出于安全考虑，正则校验
     * 需要把密码读取为字符串。</p>
     *
     * @param regex 正则表达式
     * @return {@code this}
     */
    public PasswordFieldBuilder regex(String regex) {
        return regex(regex, "输入格式不正确");
    }

    /**
     * 使用正则校验密码内容，并指定错误提示。
     *
     * @param regex        正则表达式
     * @param errorMessage 错误提示；为 {@code null} 时不修改 tooltip
     * @return {@code this}
     */
    public PasswordFieldBuilder regex(String regex, String errorMessage) {
        Objects.requireNonNull(regex, "regex");
        return regex(Pattern.compile(regex), errorMessage);
    }

    /**
     * 使用预编译正则校验密码内容。
     *
     * @param pattern      预编译正则
     * @param errorMessage 错误提示；为 {@code null} 时不修改 tooltip
     * @return {@code this}
     */
    public PasswordFieldBuilder regex(Pattern pattern, String errorMessage) {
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
    public PasswordFieldBuilder onValidation(Consumer<Boolean> handler) {
        validationHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    public PasswordFieldBuilder columns(int columns) {
        if (columns <= 0) {
            throw new IllegalArgumentException("columns must be positive");
        }
        this.columns = columns;
        return this;
    }

    public PasswordFieldBuilder editable(boolean editable) {
        this.editable = editable;
        return this;
    }

    public PasswordFieldBuilder horizontalAlignment(int horizontalAlignment) {
        this.horizontalAlignment = horizontalAlignment;
        return this;
    }

    /**
     * 监听密码变化（每次编辑都会触发）。
     *
     * <p>回调参数是当前密码的字符数组副本；需要长期保存时请自行复制并清理。</p>
     *
     * @param handler 处理当前密码
     * @return {@code this}
     */
    public PasswordFieldBuilder onChange(Consumer<char[]> handler) {
        changeHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    /**
     * 监听回车。
     *
     * @param handler 回车处理逻辑
     * @return {@code this}
     */
    public PasswordFieldBuilder onEnter(Consumer<ActionEvent> handler) {
        enterHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JPasswordField create() {
        return new JPasswordField();
    }

    @Override
    protected void apply(JPasswordField field) {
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
        if (echoChar != null) {
            field.setEchoChar(echoChar);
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
        // FlatLaf 的密码框增强通过 style 设置；先合并样式，再安装校验，
        // 确保校验捕获的是包含 reveal/Caps Lock 的完整基础样式。
        if (showRevealButton != null) {
            FlatStyles.append(field, "showRevealButton: " + showRevealButton);
        }
        if (showCapsLock != null) {
            FlatStyles.append(field, "showCapsLock: " + showCapsLock);
        }
        if (validationPattern != null) {
            RegexValidation.install(
                    field,
                    () -> new String(field.getPassword()),
                    validationPattern,
                    validationMessage,
                    validationHandlers);
        }
        if (!changeHandlers.isEmpty()) {
            field.getDocument().addDocumentListener(new ChangeListener(field, changeHandlers));
        }
        for (Consumer<ActionEvent> handler : enterHandlers) {
            field.addActionListener(handler::accept);
        }
    }

    private static final class ChangeListener implements DocumentListener {

        private final JPasswordField field;
        private final List<Consumer<char[]>> handlers;

        private ChangeListener(JPasswordField field, List<Consumer<char[]>> handlers) {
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
            for (Consumer<char[]> handler : handlers) {
                // 每个回调拿到独立副本，避免回调之间互相影响
                handler.accept(field.getPassword());
            }
        }
    }
}
