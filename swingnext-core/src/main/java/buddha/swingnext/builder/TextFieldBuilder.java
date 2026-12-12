package buddha.swingnext.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JTextField} 的链式 Builder。
 *
 * <p>内置 placeholder、清除按钮、文本变更/回车事件等常用能力，底层仍是原生
 * {@link JTextField}。</p>
 */
public final class TextFieldBuilder extends ComponentBuilder<JTextField, TextFieldBuilder> {

    private String text = "";
    private String placeholder;
    private boolean clearButton;
    private Integer columns;
    private Boolean editable;
    private Integer horizontalAlignment;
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
