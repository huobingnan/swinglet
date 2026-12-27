package buddha.swinglet.component;

import javax.swing.AbstractAction;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * 带滚动的多行文本区：内部是原生 {@link JTextArea}。
 *
 * <p>滚动是内置的 —— 文本超出可视高度时出现纵向滚动条，因此使用方不必自己套一层
 * {@link JScrollPane}。内部仍然是原生 {@code JTextArea}，需要原生能力时通过
 * {@link #getTextArea()} 获取：</p>
 *
 * <pre>{@code
 * JTextAreaPane area = Swinglet.textArea("初始文本")
 *         .rows(6)
 *         .maxLength(200)
 *         .build();
 *
 * area.getText();        // 文本读写便捷方法
 * area.getTextArea();   // 原生 JTextArea
 * }</pre>
 *
 * <p>组件层面的通用属性（字体、前景色、背景、提示、启用状态）会**同时**作用到内部文本区，
 * 因此 {@code .font(...)}、{@code .foreground(...)} 改的是真正显示文字的那一层。</p>
 *
 * <p>额外能力：自动高度（随内容增高，上限为行数）、只读模式、等宽字体、Tab 插入制表符、
 * 最大长度限制。运行时方法应在 EDT 上调用。</p>
 */
public class JTextAreaPane extends JScrollPane {

    private static final String INSERT_TAB_ACTION = "swinglet.insertTab";
    private static final KeyStroke TAB_KEYSTROKE =
            KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0);
    private static final int DEFAULT_ROWS = 4;

    private JTextArea textArea;
    private final String baseFontFamily;

    private int maxRows = DEFAULT_ROWS;
    private boolean autoSize;
    private boolean readOnly;
    private boolean monospace;
    private boolean tabInsertsTab = true;
    private int maxLength;
    private Color editableBackground;

    /**
     * 创建带滚动的多行文本区。
     */
    public JTextAreaPane() {
        this(new JTextArea());
    }

    /**
     * 创建带滚动的多行文本区。
     *
     * @param textArea 内部文本区，传 {@code null} 时新建
     */
    public JTextAreaPane(JTextArea textArea) {
        this.textArea = textArea != null ? textArea : new JTextArea();
        this.baseFontFamily = resolveFamily(this.textArea.getFont());
        this.textArea.setRows(maxRows);

        setBorder(null);
        setOpaque(false);
        getViewport().setOpaque(false);
        getVerticalScrollBar().setUnitIncrement(16);
        getHorizontalScrollBar().setUnitIncrement(16);
        setViewportView(this.textArea);

        this.textArea.getDocument().addDocumentListener(new ContentListener());
        this.textArea.getAccessibleContext().setAccessibleName("文本域");
        applyTabBehavior();
    }

    // ------------------------------------------------------------------
    // 文本与原生组件
    // ------------------------------------------------------------------

    /**
     * 内部原生文本区。
     *
     * @return 文本区
     */
    public JTextArea getTextArea() {
        return textArea;
    }

    /**
     * 当前文本。
     *
     * @return 文本
     */
    public String getText() {
        return textArea.getText();
    }

    /**
     * 设置文本。
     *
     * @param text 文本，传 {@code null} 时按空串处理
     */
    public void setText(String text) {
        textArea.setText(text == null ? "" : text);
    }

    // ------------------------------------------------------------------
    // 行数
    // ------------------------------------------------------------------

    /**
     * 当前可视行数。
     *
     * @return 行数
     */
    public int getRows() {
        return textArea.getRows();
    }

    /**
     * 设置可视行数。
     *
     * <p>自动高度开启时，该值同时是最大行数：内容超过上限后出现纵向滚动条。</p>
     *
     * @param rows 行数，必须大于 0
     */
    public void setRows(int rows) {
        if (rows <= 0) {
            throw new IllegalArgumentException("rows must be positive");
        }
        this.maxRows = rows;
        if (autoSize) {
            updateAutoSize();
        } else {
            textArea.setRows(rows);
        }
        revalidate();
    }

    /**
     * 自动高度下的最大行数。
     *
     * @return 最大行数
     */
    public int getMaxRows() {
        return maxRows;
    }

    // ------------------------------------------------------------------
    // 自动高度
    // ------------------------------------------------------------------

    /**
     * 是否自动高度：文本区随内容增高，超过最大行数后不再增长。
     *
     * @return 是否自动高度
     */
    public boolean isAutoSize() {
        return autoSize;
    }

    /**
     * 设置是否自动高度。
     *
     * @param autoSize 是否自动高度
     */
    public void setAutoSize(boolean autoSize) {
        if (this.autoSize == autoSize) {
            return;
        }
        this.autoSize = autoSize;
        if (autoSize) {
            updateAutoSize();
        } else {
            textArea.setRows(maxRows);
        }
        revalidate();
    }

    // ------------------------------------------------------------------
    // 只读 / 等宽 / Tab / 长度
    // ------------------------------------------------------------------

    /**
     * 是否只读。
     *
     * @return 是否只读
     */
    public boolean isReadOnly() {
        return readOnly;
    }

    /**
     * 设置只读模式：不可编辑，但内容仍可被选中复制，外观与禁用态区分。
     *
     * @param readOnly 是否只读
     */
    public void setReadOnly(boolean readOnly) {
        if (this.readOnly == readOnly) {
            return;
        }
        this.readOnly = readOnly;
        if (readOnly) {
            // FlatLaf 会把不可编辑文本区的背景换成面板底色，这里保留输入框底色，
            // 让只读态看起来仍然是一个文本区。
            editableBackground = textArea.getBackground();
            textArea.setEditable(false);
            textArea.setBackground(editableBackground);
        } else {
            textArea.setEditable(true);
            if (editableBackground != null) {
                textArea.setBackground(editableBackground);
            }
        }
        applyTabBehavior();
    }

    /**
     * 是否等宽字体。
     *
     * @return 是否等宽
     */
    public boolean isMonospace() {
        return monospace;
    }

    /**
     * 设置等宽字体，保留当前字号与字形。
     *
     * @param monospace 是否等宽
     */
    public void setMonospace(boolean monospace) {
        if (this.monospace == monospace) {
            return;
        }
        this.monospace = monospace;
        Font current = textArea.getFont();
        if (current == null) {
            current = new Font(Font.MONOSPACED, Font.PLAIN, 12);
        }
        String family = monospace ? Font.MONOSPACED : baseFontFamily;
        textArea.setFont(new Font(family, current.getStyle(), current.getSize()));
        revalidate();
    }

    /**
     * Tab 键是否插入制表符。
     *
     * @return 是否插入制表符
     */
    public boolean isTabInsertsTab() {
        return tabInsertsTab;
    }

    /**
     * 设置 Tab 键是否插入制表符（而不是切换焦点）。只读模式下不生效。
     *
     * @param tabInsertsTab 是否插入制表符
     */
    public void setTabInsertsTab(boolean tabInsertsTab) {
        if (this.tabInsertsTab == tabInsertsTab) {
            return;
        }
        this.tabInsertsTab = tabInsertsTab;
        applyTabBehavior();
    }

    /**
     * 最大长度限制。
     *
     * @return 最大长度；{@code 0} 表示不限制
     */
    public int getMaxLength() {
        return maxLength;
    }

    /**
     * 设置最大长度限制，超出限制的编辑会被拒绝。
     *
     * @param maxLength 最大长度；{@code 0} 表示不限制
     */
    public void setMaxLength(int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("maxLength must not be negative");
        }
        this.maxLength = maxLength;
        Document document = textArea.getDocument();
        if (document instanceof AbstractDocument abstractDocument) {
            abstractDocument.setDocumentFilter(
                    maxLength > 0 ? new MaxLengthDocumentFilter(maxLength) : null);
        }
    }

    // ------------------------------------------------------------------
    // 属性转发：通用属性作用到内部文本区
    // ------------------------------------------------------------------

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (textArea != null) {
            textArea.setFont(font);
        }
    }

    @Override
    public void setForeground(Color foreground) {
        super.setForeground(foreground);
        if (textArea != null) {
            textArea.setForeground(foreground);
        }
    }

    @Override
    public void setBackground(Color background) {
        super.setBackground(background);
        if (textArea != null) {
            textArea.setBackground(background);
        }
    }

    @Override
    public void setToolTipText(String toolTipText) {
        super.setToolTipText(toolTipText);
        if (textArea != null) {
            textArea.setToolTipText(toolTipText);
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (textArea != null) {
            textArea.setEnabled(enabled);
        }
    }

    // ------------------------------------------------------------------
    // 内部实现
    // ------------------------------------------------------------------

    private void applyTabBehavior() {
        boolean insert = tabInsertsTab && !readOnly;
        if (insert) {
            textArea.getInputMap(WHEN_FOCUSED).put(TAB_KEYSTROKE, INSERT_TAB_ACTION);
            textArea.getActionMap().put(INSERT_TAB_ACTION, new InsertTabAction());
            textArea.setFocusTraversalKeysEnabled(false);
        } else {
            textArea.getInputMap(WHEN_FOCUSED).remove(TAB_KEYSTROKE);
            textArea.setFocusTraversalKeysEnabled(true);
        }
    }

    private void updateAutoSize() {
        int rows = Math.min(maxRows, Math.max(1, measureLines()));
        if (rows != textArea.getRows()) {
            textArea.setRows(rows);
            revalidate();
        }
    }

    /**
     * 测量内容需要的行数。
     *
     * <p>按逻辑行数计算：开启自动换行且已知可用宽度时，按字体度量估算每行折行后的视觉
     * 行数；可用宽度未知（尚未布局）时只按换行符计数。</p>
     *
     * @return 行数，最小为 1
     */
    private int measureLines() {
        String text = textArea.getText();
        int width = availableWidth();
        Font font = textArea.getFont();
        int lineWidth = font == null ? 0 : textArea.getFontMetrics(font).stringWidth("中");

        int lines = 0;
        for (String logical : text.split("\n", -1)) {
            if (!textArea.getLineWrap() || width <= 0 || lineWidth <= 0) {
                lines += 1;
                continue;
            }
            int perLine = Math.max(1, width / lineWidth);
            lines += Math.max(1, (int) Math.ceil(logical.length() / (double) perLine));
        }
        return Math.max(1, lines);
    }

    /**
     * 文本区当前可用的显示宽度。
     *
     * @return 宽度；未知时为 0
     */
    private int availableWidth() {
        JViewport viewport = getViewport();
        if (viewport != null) {
            int extent = viewport.getExtentSize().width;
            if (extent > 0) {
                return extent;
            }
        }
        return Math.max(0, textArea.getWidth());
    }

    private static String resolveFamily(Font font) {
        if (font != null) {
            return font.getFamily();
        }
        return Font.SANS_SERIF;
    }

    /**
     * 文本变化时更新自动高度。
     */
    private final class ContentListener implements DocumentListener {

        @Override
        public void insertUpdate(DocumentEvent event) {
            onContentChanged();
        }

        @Override
        public void removeUpdate(DocumentEvent event) {
            onContentChanged();
        }

        @Override
        public void changedUpdate(DocumentEvent event) {
            onContentChanged();
        }

        private void onContentChanged() {
            if (autoSize) {
                updateAutoSize();
            }
        }
    }

    /**
     * Tab 插入制表符的动作。
     */
    private final class InsertTabAction extends AbstractAction {

        @Override
        public void actionPerformed(ActionEvent event) {
            if (!textArea.isEditable()) {
                return;
            }
            try {
                textArea.getDocument().insertString(textArea.getCaretPosition(), "\t", null);
            } catch (BadLocationException | IllegalArgumentException ignored) {
                // 光标位置异常时忽略
            }
        }
    }

    /**
     * 长度上限过滤器：超出上限的编辑直接拒绝。
     */
    private static final class MaxLengthDocumentFilter extends DocumentFilter {

        private final int maxLength;

        private MaxLengthDocumentFilter(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String text,
                                 AttributeSet attr) throws BadLocationException {
            if (text == null) {
                return;
            }
            if (fb.getDocument().getLength() + text.length() > maxLength) {
                return;
            }
            super.insertString(fb, offset, text, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text,
                            AttributeSet attr) throws BadLocationException {
            if (text == null) {
                return;
            }
            int documentLength = fb.getDocument().getLength();
            if (documentLength - length + text.length() > maxLength) {
                return;
            }
            super.replace(fb, offset, length, text, attr);
        }
    }
}
