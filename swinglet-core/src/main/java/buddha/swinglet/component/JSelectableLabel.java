package buddha.swinglet.component;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Icon;
import javax.swing.InputMap;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import javax.swing.plaf.basic.BasicHTML;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 文本可选中、可复制的标签。
 *
 * <p>仍然是 {@link JLabel}，图标、语义变体、tooltip 等能力都不受影响，只是多了一套
 * 划选与复制：</p>
 *
 * <pre>{@code
 * JLabel label = Swinglet.label("订单号 12345")
 *         .selectable(true)
 *         .onCopy(text -> toast.show("已复制"))
 *         .build();
 * }</pre>
 *
 * <p>交互：鼠标拖动划选，双击选词，三击全选，Ctrl/Cmd+C 复制选区（没有选区时复制全文），
 * Ctrl/Cmd+A 全选。选区以半透明底色高亮，并重新绘制选中文字，保证文字清晰可读。</p>
 *
 * <p>文字位置使用 {@link javax.swing.SwingUtilities#layoutCompoundLabel} 计算 —— 与 LAF
 * 绘制文字用的是同一套算法，因此选区高亮和鼠标命中的位置始终和真实渲染对齐。</p>
 *
 * <p>限制：HTML 文本（{@code <html>…}）的字符定位不适用，不支持划选（仍可复制全文）。</p>
 */
public class JSelectableLabel extends JLabel {

    private static final long serialVersionUID = 1L;

    /**
     * 复制动作的键位绑定名称。
     */
    public static final String COPY_ACTION = "swinglet.copySelection";

    /**
     * 全选动作的键位绑定名称。
     */
    public static final String SELECT_ALL_ACTION = "swinglet.selectAll";
    private static final int SELECTION_ALPHA = 120;
    private static final Color FALLBACK_SELECTION_COLOR = new Color(0x33, 0x99, 0xFF);

    private int anchor = -1;
    private int caret = -1;
    private boolean dragging;
    private Clipboard clipboard;
    private final List<Consumer<String>> copyListeners = new ArrayList<>();

    /**
     * 创建可选中的标签。
     */
    public JSelectableLabel() {
        this("");
    }

    /**
     * 创建可选中的标签。
     *
     * @param text 标签文字
     */
    public JSelectableLabel(String text) {
        super(text);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        installMouseHandlers();
        installKeyBindings();
    }

    // ------------------------------------------------------------------
    // 选区
    // ------------------------------------------------------------------

    /**
     * 选区起点；没有选区时为 {@code -1}。
     *
     * @return 选区起点
     */
    public int getSelectionStart() {
        return hasSelection() ? Math.min(anchor, caret) : -1;
    }

    /**
     * 选区终点；没有选区时为 {@code -1}。
     *
     * @return 选区终点
     */
    public int getSelectionEnd() {
        return hasSelection() ? Math.max(anchor, caret) : -1;
    }

    /**
     * 选中的文本；没有选区时为空串。
     *
     * @return 选中文本
     */
    public String getSelectedText() {
        if (!hasSelection()) {
            return "";
        }
        String text = getText();
        if (text == null) {
            return "";
        }
        int start = getSelectionStart();
        int end = getSelectionEnd();
        return text.substring(Math.min(start, end), Math.max(start, end));
    }

    /**
     * 当前是否有选区。
     *
     * @return 是否有选区
     */
    public boolean hasSelection() {
        if (anchor < 0 || caret < 0 || anchor == caret) {
            return false;
        }
        String text = getText();
        if (text == null || text.isEmpty() || isHtmlText()) {
            return false;
        }
        return Math.max(anchor, caret) <= text.length();
    }

    /**
     * 选中全部文本。
     */
    public void selectAll() {
        String text = getText();
        if (text == null || text.isEmpty()) {
            return;
        }
        anchor = 0;
        caret = text.length();
        repaint();
    }

    /**
     * 清除选区。
     */
    public void clearSelection() {
        anchor = -1;
        caret = -1;
        dragging = false;
        repaint();
    }

    // ------------------------------------------------------------------
    // 复制
    // ------------------------------------------------------------------

    /**
     * 复制选区文本；没有选区时复制全部文本。
     *
     * <p>剪贴板不可用或被占用时返回 {@code false}，不会抛出异常。</p>
     *
     * @return 是否复制成功
     */
    public boolean copySelection() {
        String text = hasSelection() ? getSelectedText() : getText();
        if (text == null || text.isEmpty()) {
            return false;
        }
        try {
            clipboard().setContents(new StringSelection(text), null);
        } catch (RuntimeException ex) {
            // 无剪贴板（无头环境）或剪贴板被占用
            return false;
        }
        fireCopied(text);
        return true;
    }

    /**
     * 指定剪贴板；不指定时使用系统剪贴板。
     *
     * @param clipboard 剪贴板
     */
    public void setClipboard(Clipboard clipboard) {
        this.clipboard = clipboard;
    }

    /**
     * 监听复制事件。
     *
     * @param listener 回调参数为被复制的文本
     */
    public void addCopyListener(Consumer<String> listener) {
        if (listener != null) {
            copyListeners.add(listener);
        }
    }

    private void fireCopied(String text) {
        for (Consumer<String> listener : copyListeners) {
            listener.accept(text);
        }
    }

    private Clipboard clipboard() {
        if (clipboard != null) {
            return clipboard;
        }
        return Toolkit.getDefaultToolkit().getSystemClipboard();
    }

    // ------------------------------------------------------------------
    // 交互
    // ------------------------------------------------------------------

    private void installMouseHandlers() {
        MouseAdapter handler = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent event) {
                if (!isEnabled() || event.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                requestFocusInWindow();
                int index = indexAt(event.getX());
                if (event.getClickCount() >= 3) {
                    selectAll();
                    return;
                }
                if (event.getClickCount() == 2) {
                    selectWord(index);
                    return;
                }
                anchor = index;
                caret = index;
                dragging = true;
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (!dragging || !isEnabled()) {
                    return;
                }
                caret = indexAt(event.getX());
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                dragging = false;
            }
        };
        addMouseListener(handler);
        addMouseMotionListener(handler);
    }

    private void installKeyBindings() {
        InputMap inputMap = getInputMap(WHEN_FOCUSED);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK), COPY_ACTION);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.META_DOWN_MASK), COPY_ACTION);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK), SELECT_ALL_ACTION);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.META_DOWN_MASK), SELECT_ALL_ACTION);

        actionMap.put(COPY_ACTION, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                copySelection();
            }
        });
        actionMap.put(SELECT_ALL_ACTION, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                selectAll();
            }
        });
    }

    /**
     * 命中检测：把横坐标换算成字符下标。
     *
     * @param x 组件内横坐标
     * @return 字符下标
     */
    private int indexAt(int x) {
        String text = getText();
        if (text == null || text.isEmpty() || isHtmlText()) {
            return 0;
        }
        FontMetrics metrics = getFontMetrics(getFont());
        Rectangle rect = textRect(metrics);
        if (rect == null) {
            return 0;
        }
        int offset = x - rect.x;
        int index = 0;
        int previous = 0;
        for (int i = 1; i <= text.length(); i++) {
            int width = metrics.stringWidth(text.substring(0, i));
            if (offset < previous + (width - previous) / 2) {
                break;
            }
            previous = width;
            index = i;
        }
        return index;
    }

    private void selectWord(int index) {
        String text = getText();
        if (text == null || text.isEmpty() || isHtmlText()) {
            return;
        }
        int safe = Math.max(0, Math.min(index, text.length() - 1));
        int start = safe;
        while (start > 0 && isWordChar(text.charAt(start - 1))) {
            start--;
        }
        int end = safe + 1;
        while (end < text.length() && isWordChar(text.charAt(end))) {
            end++;
        }
        anchor = start;
        caret = end;
        repaint();
    }

    private static boolean isWordChar(char character) {
        return Character.isLetterOrDigit(character) || character == '_';
    }

    // ------------------------------------------------------------------
    // 绘制
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        paintSelection(graphics);
    }

    private void paintSelection(Graphics graphics) {
        if (!hasSelection()) {
            return;
        }
        String text = getText();
        FontMetrics metrics = getFontMetrics(getFont());
        Rectangle rect = textRect(metrics);
        if (rect == null || rect.width <= 0) {
            return;
        }
        int start = getSelectionStart();
        int end = getSelectionEnd();
        int x1 = metrics.stringWidth(text.substring(0, start));
        int x2 = metrics.stringWidth(text.substring(0, end));

        Graphics2D copy = (Graphics2D) graphics.create();
        try {
            copy.setColor(selectionBackground());
            copy.fillRect(rect.x + x1, rect.y, Math.max(1, x2 - x1), rect.height);
            // 选区底色盖住了文字，这里按原来的字体和颜色重绘选中的部分
            copy.setColor(textColor());
            copy.setFont(getFont());
            copy.drawString(text.substring(start, end), rect.x + x1, rect.y + metrics.getAscent());
        } finally {
            copy.dispose();
        }
    }

    /**
     * 文字区域的位置，与 LAF 绘制文字使用同一套算法。
     *
     * @param metrics 字体度量
     * @return 文字区域；没有文字时为 {@code null}
     */
    private Rectangle textRect(FontMetrics metrics) {
        String text = getText();
        if (text == null || text.isEmpty()) {
            return null;
        }
        Insets insets = getInsets();
        Rectangle viewRect = new Rectangle(insets.left, insets.top,
                Math.max(0, getWidth() - insets.left - insets.right),
                Math.max(0, getHeight() - insets.top - insets.bottom));
        Rectangle iconRect = new Rectangle();
        Rectangle textRect = new Rectangle();
        Icon icon = isEnabled() ? getIcon() : getDisabledIcon();
        javax.swing.SwingUtilities.layoutCompoundLabel(this, metrics, text, icon,
                getVerticalAlignment(), getHorizontalAlignment(),
                getVerticalTextPosition(), getHorizontalTextPosition(),
                viewRect, iconRect, textRect, getIconTextGap());
        return textRect;
    }

    private Color textColor() {
        if (isEnabled()) {
            return getForeground();
        }
        Color disabled = javax.swing.UIManager.getColor("Label.disabledForeground");
        return disabled != null ? disabled : getForeground();
    }

    private Color selectionBackground() {
        Color base = javax.swing.UIManager.getColor("TextField.selectionBackground");
        if (base == null) {
            base = javax.swing.UIManager.getColor("Table.selectionBackground");
        }
        if (base == null) {
            base = FALLBACK_SELECTION_COLOR;
        }
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), SELECTION_ALPHA);
    }

    private boolean isHtmlText() {
        return getClientProperty(BasicHTML.propertyKey) != null;
    }

    @Override
    public void setText(String text) {
        super.setText(text);
        // 文本变了，旧选区不再有效
        anchor = -1;
        caret = -1;
    }
}
