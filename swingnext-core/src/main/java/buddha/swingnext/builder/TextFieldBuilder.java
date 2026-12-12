package buddha.swingnext.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JTextField} 的链式 Builder。
 *
 * <p>内置 placeholder、清除按钮、前置/后置图标与组件、内边距、聚焦全选、文本变更/回车
 * 事件等常用能力，底层仍是原生 {@link JTextField}。前置/后置能力来自 FlatLaf 的客户端
 * 属性，因此需要 FlatLaf 作为当前 Look &amp; Feel（{@code SwingNext.install()} 已处理）。</p>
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
        if (!changeHandlers.isEmpty()) {
            field.getDocument().addDocumentListener(new ChangeListener(field, changeHandlers));
        }
        for (Consumer<ActionEvent> handler : enterHandlers) {
            field.addActionListener(handler::accept);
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
