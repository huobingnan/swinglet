package buddha.swinglet.builder;

import buddha.swinglet.component.JTextAreaPane;

import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * {@link JTextAreaPane}（带滚动的多行文本区）的链式 Builder。
 *
 * <p>滚动是内置的：文本超出可视高度时出现纵向滚动条；内部仍然是原生
 * {@link JTextArea}，通过 {@code getTextArea()} 获取。</p>
 *
 * <pre>{@code
 * JTextAreaPane area = Swinglet.textArea("初始文本")
 *         .rows(6)
 *         .maxLength(200)
 *         .onChange(text -> counter.setText(text.length() + " 字"))
 *         .build();
 * }</pre>
 *
 * <p>通用属性（字体、前景色、背景、提示、启用状态）会同时作用到内部文本区。</p>
 */
public final class TextAreaBuilder extends ComponentBuilder<JTextAreaPane, TextAreaBuilder> {

    private String text = "";
    private Integer rows;
    private Integer columns;
    private boolean lineWrap = true;
    private boolean wrapStyleWord = true;
    private Integer tabSize;
    private Boolean editable;
    private Boolean readOnly;
    private Integer maxLength;
    private Boolean monospace;
    private Boolean autoSize;
    private Boolean tabInsertsTab;
    private Pattern validationPattern;
    private String validationMessage;
    private final List<Consumer<Boolean>> validationHandlers = new ArrayList<>();
    private final List<Consumer<String>> changeHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code Swinglet.textArea()} 创建。
     */
    public TextAreaBuilder() {
    }

    /**
     * 通常通过 {@code Swinglet.textArea(String)} 创建。
     *
     * @param text 初始文本
     */
    public TextAreaBuilder(String text) {
        this.text = Objects.requireNonNull(text, "text");
    }

    /**
     * 设置初始文本。
     *
     * @param text 初始文本
     * @return {@code this}
     */
    public TextAreaBuilder text(String text) {
        this.text = Objects.requireNonNull(text, "text");
        return this;
    }

    /**
     * 设置可视行数。
     *
     * <p>自动高度开启时，该值同时是最大行数：内容超过上限后出现纵向滚动条。</p>
     *
     * @param rows 行数，必须大于 0
     * @return {@code this}
     */
    public TextAreaBuilder rows(int rows) {
        if (rows <= 0) {
            throw new IllegalArgumentException("rows must be positive");
        }
        this.rows = rows;
        return this;
    }

    /**
     * 设置列数；{@code 0} 表示不限制。
     *
     * @param columns 列数
     * @return {@code this}
     */
    public TextAreaBuilder columns(int columns) {
        if (columns < 0) {
            throw new IllegalArgumentException("columns must not be negative");
        }
        this.columns = columns;
        return this;
    }

    /**
     * 设置是否自动换行。
     *
     * <p>与原生 {@link JTextArea} 不同，这里默认开启换行（原生默认为关闭）。</p>
     *
     * @param lineWrap 是否自动换行
     * @return {@code this}
     */
    public TextAreaBuilder lineWrap(boolean lineWrap) {
        this.lineWrap = lineWrap;
        return this;
    }

    /**
     * 设置换行时是否按单词断行。
     *
     * @param wrapStyleWord 是否按单词换行
     * @return {@code this}
     */
    public TextAreaBuilder wrapStyleWord(boolean wrapStyleWord) {
        this.wrapStyleWord = wrapStyleWord;
        return this;
    }

    /**
     * 设置制表符宽度，单位为字符数。
     *
     * @param tabSize 制表符宽度，必须大于 0
     * @return {@code this}
     */
    public TextAreaBuilder tabSize(int tabSize) {
        if (tabSize <= 0) {
            throw new IllegalArgumentException("tabSize must be positive");
        }
        this.tabSize = tabSize;
        return this;
    }

    /**
     * 设置是否可编辑。
     *
     * @param editable 是否可编辑
     * @return {@code this}
     */
    public TextAreaBuilder editable(boolean editable) {
        this.editable = editable;
        return this;
    }

    /**
     * 设置只读模式：不可编辑，但内容仍可被选中复制，外观与禁用态区分。
     *
     * <p>只读优先于 {@link #editable(boolean)}。</p>
     *
     * @param readOnly 是否只读
     * @return {@code this}
     */
    public TextAreaBuilder readOnly(boolean readOnly) {
        this.readOnly = readOnly;
        return this;
    }

    /**
     * 设置最大长度限制，超出限制的编辑会被拒绝。
     *
     * @param maxLength 最大长度；{@code 0} 表示不限制
     * @return {@code this}
     */
    public TextAreaBuilder maxLength(int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("maxLength must not be negative");
        }
        this.maxLength = maxLength;
        return this;
    }

    /**
     * 设置等宽字体，保留当前字号与字形。
     *
     * @param monospace 是否等宽
     * @return {@code this}
     */
    public TextAreaBuilder monospace(boolean monospace) {
        this.monospace = monospace;
        return this;
    }

    /**
     * 设置自动高度：文本区随内容增高，超过最大行数（{@link #rows(int)}）后不再增长。
     *
     * @param autoSize 是否自动高度
     * @return {@code this}
     */
    public TextAreaBuilder autoSize(boolean autoSize) {
        this.autoSize = autoSize;
        return this;
    }

    /**
     * 设置 Tab 键是否插入制表符（而不是切换焦点）。只读模式下不生效。
     *
     * @param tabInsertsTab 是否插入制表符
     * @return {@code this}
     */
    public TextAreaBuilder tabInsertsTab(boolean tabInsertsTab) {
        this.tabInsertsTab = tabInsertsTab;
        return this;
    }

    /**
     * 使用正则校验输入内容。
     *
     * @param regex 正则表达式
     * @return {@code this}
     */
    public TextAreaBuilder regex(String regex) {
        return regex(regex, "输入格式不正确");
    }

    /**
     * 使用正则校验输入内容，并指定错误提示。
     *
     * @param regex        正则表达式
     * @param errorMessage 错误提示；为 {@code null} 时不修改 tooltip
     * @return {@code this}
     */
    public TextAreaBuilder regex(String regex, String errorMessage) {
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
    public TextAreaBuilder regex(Pattern pattern, String errorMessage) {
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
    public TextAreaBuilder onValidation(Consumer<Boolean> handler) {
        validationHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    /**
     * 监听文本变化（每次编辑都会触发）。
     *
     * @param handler 处理当前文本
     * @return {@code this}
     */
    public TextAreaBuilder onChange(Consumer<String> handler) {
        changeHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JTextAreaPane create() {
        return new JTextAreaPane();
    }

    @Override
    protected void apply(JTextAreaPane target) {
        super.apply(target);
        JTextArea area = target.getTextArea();

        area.setText(text);
        if (columns != null) {
            area.setColumns(columns);
        }
        area.setLineWrap(lineWrap);
        area.setWrapStyleWord(wrapStyleWord);
        if (tabSize != null) {
            area.setTabSize(tabSize);
        }
        if (editable != null) {
            area.setEditable(editable);
        }
        if (readOnly != null) {
            // 只读优先于可编辑
            target.setReadOnly(readOnly);
        }
        if (maxLength != null) {
            target.setMaxLength(maxLength);
        }
        if (monospace != null) {
            target.setMonospace(monospace);
        }
        if (tabInsertsTab != null) {
            target.setTabInsertsTab(tabInsertsTab);
        }
        if (autoSize != null) {
            target.setAutoSize(autoSize);
        }
        if (rows != null) {
            target.setRows(rows);
        }
        if (validationPattern != null) {
            // 初始文本也要反映校验状态，但不触发 onValidation（监听器约定只在变化时回调）
            RegexValidation.install(
                    area, area::getText, validationPattern, validationMessage, validationHandlers);
        }
        if (!changeHandlers.isEmpty()) {
            area.getDocument().addDocumentListener(new ChangeListener(area, changeHandlers));
        }
    }

    private static final class ChangeListener implements DocumentListener {

        private final JTextArea area;
        private final List<Consumer<String>> handlers;

        private ChangeListener(JTextArea area, List<Consumer<String>> handlers) {
            this.area = area;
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
            String value = area.getText();
            for (Consumer<String> handler : handlers) {
                handler.accept(value);
            }
        }
    }
}
