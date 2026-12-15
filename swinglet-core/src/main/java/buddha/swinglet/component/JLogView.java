package buddha.swinglet.component;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 只读日志展示组件。
 *
 * <p>支持从任意线程追加日志、按等级或 ANSI SGR 样式着色、进度条式回车覆写、
 * 最大行数裁剪和自动跟随滚动。组件只接收文本，不依赖进程或日志框架。</p>
 *
 * <pre>{@code
 * JLogView view = Swinglet.logView()
 *         .maxLines(5000)
 *         .wrap(true)
 *         .build();
 * view.appendLine("服务启动", LogLevel.INFO);
 * view.append("带颜色的输出\u001B[0m", LogLevel.WARN);
 * }</pre>
 *
 * <p>{@link #append(String)}、{@link #append(String, LogLevel)}、
 * {@link #appendLine(String)}、{@link #appendLine(String, LogLevel)} 和
 * {@link #clear()} 可从任意线程调用；其余方法和 Swing 状态查询应在 EDT 上调用。</p>
 */
public final class JLogView extends JPanel implements LogSink {

    private static final int DEFAULT_MAX_LINES = 5000;
    private static final int MAX_COMMANDS_PER_DRAIN = 256;
    private static final int BOTTOM_TOLERANCE = 1;
    private static final int ATTRIBUTE_CACHE_LIMIT = 512;
    private static final Object RUN_STYLE_ATTRIBUTE = new Object();

    private final LogTextPane textPane;
    private final JScrollPane scrollPane;
    private final JPanel pausedBar;
    private final JScrollBar verticalScrollBar;
    private final AnsiTextParser parser = new AnsiTextParser();
    private final ConcurrentLinkedQueue<LogCommand> pending = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean drainQueued = new AtomicBoolean();
    private final Map<RunStyle, AttributeSet> attributeCache =
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<RunStyle, AttributeSet> eldest) {
                    return size() > ATTRIBUTE_CACHE_LIMIT;
                }
            };

    private LogPalette palette;
    private int maxLines = DEFAULT_MAX_LINES;
    private boolean wrap = true;
    private boolean following = true;
    private boolean programmaticScroll;
    private boolean scrollScheduled;
    private int lastScrollValue;

    private int completeLines;
    private boolean currentLineNonEmpty;
    private int currentLineStart;
    private long droppedLines;

    /** 通常通过 {@code Swinglet.logView()} 创建。 */
    public JLogView() {
        super(new BorderLayout());
        textPane = new LogTextPane();
        textPane.setEditable(false);
        textPane.setDragEnabled(false);
        textPane.setFont(defaultFont());
        textPane.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        if (textPane.getCaret() instanceof DefaultCaret caret) {
            caret.setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        }

        super.setBackground(textPane.getBackground());
        super.setForeground(textPane.getForeground());

        scrollPane = new JScrollPane(textPane);
        scrollPane.getViewport().setBackground(textPane.getBackground());
        verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.addAdjustmentListener(this::onVerticalScrollAdjusted);
        lastScrollValue = verticalScrollBar.getValue();
        textPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                if (following) {
                    scrollToBottomAfterLayout();
                }
            }
        });

        pausedBar = createPausedBar();
        pausedBar.setVisible(false);
        add(pausedBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        palette = new LogPalette(textPane.getBackground(), textPane.getForeground(), textPane.getFont());
    }

    // ---------------------------------------------------------------------
    // 写入 API
    // ---------------------------------------------------------------------

    /**
     * 追加 INFO 级别的文本。
     *
     * @param text 可包含换行、回车和 ANSI 控制序列的文本
     */
    public void append(String text) {
        append(text, LogLevel.INFO);
    }

    /**
     * 追加重指定级别的文本。可从任意线程调用。
     *
     * @param text  文本
     * @param level 级别，不可为空
     */
    @Override
    public void append(String text, LogLevel level) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(level, "level");
        if (text.isEmpty()) {
            return;
        }
        enqueue(new LogCommand(CommandKind.APPEND, text, level));
    }

    /**
     * 追加一行 INFO 文本，并自动补一个换行。
     *
     * @param line 行内容
     */
    public void appendLine(String line) {
        appendLine(line, LogLevel.INFO);
    }

    /**
     * 追加一行指定级别的文本，并自动补一个换行。
     *
     * @param line  行内容
     * @param level 级别
     */
    public void appendLine(String line, LogLevel level) {
        Objects.requireNonNull(line, "line");
        Objects.requireNonNull(level, "level");
        enqueue(new LogCommand(CommandKind.APPEND, line + "\n", level));
    }

    /**
     * 清空当前内容、解析状态和统计计数，保留容量、换行和跟随配置。
     * 可从任意线程调用。
     */
    public void clear() {
        enqueue(new LogCommand(CommandKind.CLEAR, null, LogLevel.INFO));
    }

    private void enqueue(LogCommand command) {
        pending.add(command);
        if (SwingUtilities.isEventDispatchThread()) {
            drainPending();
        } else if (drainQueued.compareAndSet(false, true)) {
            SwingUtilities.invokeLater(() -> {
                drainQueued.set(false);
                drainPending();
            });
        }
    }

    private void drainPending() {
        int processed = 0;
        LogCommand command;
        boolean changed = false;
        while (processed < MAX_COMMANDS_PER_DRAIN && (command = pending.poll()) != null) {
            if (command.kind() == CommandKind.CLEAR) {
                clearInternal();
            } else {
                applyChunk(command.text(), command.level());
            }
            processed++;
            changed = true;
        }
        if (changed) {
            trimToMax();
            if (following) {
                scheduleScrollToBottom();
            }
        }
        if (!pending.isEmpty() && drainQueued.compareAndSet(false, true)) {
            SwingUtilities.invokeLater(() -> {
                drainQueued.set(false);
                drainPending();
            });
        }
    }

    // ---------------------------------------------------------------------
    // 配置与状态
    // ---------------------------------------------------------------------

    /**
     * 返回当前文本区域显示的行数（包含空行和未完成当前行）。
     *
     * @return 当前逻辑行数
     */
    public int getLineCount() {
        return completeLines + (currentLineNonEmpty ? 1 : 0);
    }

    /**
     * 返回自上次清空以来，因超出最大行数而被丢弃的行数。
     *
     * @return 已丢弃的逻辑行数
     */
    public long getDroppedLineCount() {
        return droppedLines;
    }

    /**
     * 返回当前显示文本的纯文本形式（已剥离 ANSI 控制序列）。
     *
     * @return 文本
     */
    public String getText() {
        try {
            return textPane.getStyledDocument().getText(0, textPane.getStyledDocument().getLength());
        } catch (BadLocationException ex) {
            throw new IllegalStateException("Unable to read log document", ex);
        }
    }

    public int getMaxLines() {
        return maxLines;
    }

    /**
     * 设置最多保留的逻辑行数。调小后立即裁剪最旧的行。
     *
     * @param maxLines 最大行数，必须大于 0
     */
    public void setMaxLines(int maxLines) {
        if (maxLines <= 0) {
            throw new IllegalArgumentException("maxLines must be positive");
        }
        this.maxLines = maxLines;
        trimToMax();
        if (following) {
            scheduleScrollToBottom();
        }
    }

    public boolean isWrap() {
        return wrap;
    }

    /**
     * 切换自动换行。关闭后出现横向滚动条。
     *
     * @param wrap 是否换行
     */
    public void setWrap(boolean wrap) {
        if (this.wrap == wrap) {
            return;
        }
        this.wrap = wrap;
        scrollPane.revalidate();
        scrollPane.repaint();
        if (following) {
            scheduleScrollToBottom();
        }
    }

    public boolean isFollowing() {
        return following;
    }

    /**
     * 打开或关闭自动跟随。打开时会立即滚动到底部。
     *
     * @param following 是否跟随最新内容
     */
    public void setFollowing(boolean following) {
        if (this.following == following) {
            return;
        }
        this.following = following;
        pausedBar.setVisible(!following);
        revalidate();
        if (following) {
            scheduleScrollToBottom();
        }
    }

    /**
     * 滚动到底部并恢复自动跟随。
     */
    public void scrollToBottom() {
        if (!following) {
            following = true;
            pausedBar.setVisible(false);
            revalidate();
        }
        scheduleScrollToBottom();
    }

    // ---------------------------------------------------------------------
    // 颜色与字体
    // ---------------------------------------------------------------------

    @Override
    public void setBackground(Color background) {
        super.setBackground(background);
        if (textPane == null) {
            return;
        }
        if (background != null) {
            textPane.setBackground(background);
            if (scrollPane != null) {
                scrollPane.setBackground(background);
                scrollPane.getViewport().setBackground(background);
            }
        }
        rebuildPalette();
    }

    @Override
    public void setForeground(Color foreground) {
        super.setForeground(foreground);
        if (textPane == null) {
            return;
        }
        if (foreground != null) {
            textPane.setForeground(foreground);
        }
        rebuildPalette();
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (textPane == null || font == null) {
            return;
        }
        textPane.setFont(font);
        rebuildPalette();
    }

    private void rebuildPalette() {
        palette = new LogPalette(textPane.getBackground(), textPane.getForeground(), textPane.getFont());
        attributeCache.clear();
        recolorRuns();
    }

    private void recolorRuns() {
        StyledDocument document = textPane.getStyledDocument();
        int length = document.getLength();
        if (length == 0) {
            return;
        }
        List<RunRange> runs = new ArrayList<>();
        int offset = 0;
        while (offset < length) {
            Element element = document.getCharacterElement(offset);
            int start = element.getStartOffset();
            int end = Math.min(element.getEndOffset(), length);
            if (end <= offset) {
                break;
            }
            Object marker = element.getAttributes().getAttribute(RUN_STYLE_ATTRIBUTE);
            if (marker instanceof RunStyle runStyle) {
                runs.add(new RunRange(start, end - start, runStyle));
            }
            offset = end;
        }
        for (RunRange run : runs) {
            document.setCharacterAttributes(run.offset(), run.length(), attributesFor(run.style()), true);
        }
        if (following) {
            scheduleScrollToBottom();
        }
    }

    // ---------------------------------------------------------------------
    // 文档写入
    // ---------------------------------------------------------------------

    private void applyChunk(String text, LogLevel level) {
        for (AnsiTextParser.Token token : parser.parse(text)) {
            switch (token.kind()) {
                case TEXT -> insertText(token.text(), level, token.style());
                case NEWLINE -> insertNewline();
                case CARRIAGE_RETURN -> resetCurrentLine();
            }
        }
    }

    private void insertText(String text, LogLevel level, AnsiStyle style) {
        if (text.isEmpty()) {
            return;
        }
        StyledDocument document = textPane.getStyledDocument();
        try {
            document.insertString(document.getLength(), text, attributesFor(level, style));
        } catch (BadLocationException ex) {
            throw new IllegalStateException("Unable to append log text", ex);
        }
        currentLineNonEmpty = true;
    }

    private void insertNewline() {
        StyledDocument document = textPane.getStyledDocument();
        try {
            document.insertString(document.getLength(), "\n", null);
        } catch (BadLocationException ex) {
            throw new IllegalStateException("Unable to append log line", ex);
        }
        completeLines++;
        currentLineNonEmpty = false;
        currentLineStart = document.getLength();
    }

    private void resetCurrentLine() {
        StyledDocument document = textPane.getStyledDocument();
        int length = document.getLength() - currentLineStart;
        if (length > 0) {
            try {
                document.remove(currentLineStart, length);
            } catch (BadLocationException ex) {
                throw new IllegalStateException("Unable to replace current log line", ex);
            }
        }
        currentLineNonEmpty = false;
    }

    private void clearInternal() {
        StyledDocument document = textPane.getStyledDocument();
        if (document.getLength() > 0) {
            try {
                document.remove(0, document.getLength());
            } catch (BadLocationException ex) {
                throw new IllegalStateException("Unable to clear log document", ex);
            }
        }
        parser.reset();
        completeLines = 0;
        currentLineNonEmpty = false;
        currentLineStart = 0;
        droppedLines = 0;
    }

    private void trimToMax() {
        int excess = getLineCount() - maxLines;
        if (excess <= 0) {
            return;
        }
        excess = Math.min(excess, completeLines);
        if (excess <= 0) {
            return;
        }
        StyledDocument document = textPane.getStyledDocument();
        Element root = document.getDefaultRootElement();
        if (root.getElementCount() <= excess - 1) {
            return;
        }
        int removeEnd = root.getElement(excess - 1).getEndOffset();
        try {
            document.remove(0, removeEnd);
        } catch (BadLocationException ex) {
            throw new IllegalStateException("Unable to trim log document", ex);
        }
        completeLines -= excess;
        currentLineStart = Math.max(0, currentLineStart - removeEnd);
        droppedLines += excess;
    }

    // ---------------------------------------------------------------------
    // 滚动跟随
    // ---------------------------------------------------------------------

    private void onVerticalScrollAdjusted(java.awt.event.AdjustmentEvent event) {
        if (programmaticScroll) {
            return;
        }
        JScrollBar bar = (JScrollBar) event.getSource();
        int value = bar.getValue();
        if (value == lastScrollValue) {
            return;
        }
        lastScrollValue = value;
        boolean atBottom = bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - BOTTOM_TOLERANCE;
        if (atBottom) {
            setFollowing(true);
        } else {
            setFollowing(false);
        }
    }

    private void scheduleScrollToBottom() {
        if (scrollScheduled) {
            return;
        }
        scrollScheduled = true;
        SwingUtilities.invokeLater(() -> {
            scrollScheduled = false;
            if (following) {
                scrollToBottomNow();
            }
        });
    }

    private void scrollToBottomNow() {
        programmaticScroll = true;
        try {
            scrollPane.validate();
            verticalScrollBar.setValue(verticalScrollBar.getMaximum());
        } finally {
            programmaticScroll = false;
            lastScrollValue = verticalScrollBar.getValue();
        }
    }

    private void scrollToBottomAfterLayout() {
        programmaticScroll = true;
        try {
            verticalScrollBar.setValue(verticalScrollBar.getMaximum());
        } finally {
            programmaticScroll = false;
            lastScrollValue = verticalScrollBar.getValue();
        }
    }

    // ---------------------------------------------------------------------
    // 属性和辅助类型
    // ---------------------------------------------------------------------

    private AttributeSet attributesFor(LogLevel level, AnsiStyle style) {
        return attributesFor(new RunStyle(level, style));
    }

    private AttributeSet attributesFor(RunStyle style) {
        return attributeCache.computeIfAbsent(style, key -> {
            SimpleAttributeSet attributes =
                    new SimpleAttributeSet(palette.attributes(key.level(), key.style()));
            attributes.addAttribute(RUN_STYLE_ATTRIBUTE, key);
            return attributes;
        });
    }

    private JPanel createPausedBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel hint = new JLabel("已暂停自动滚动");
        Font base = UIManager.getFont("Label.font");
        if (base != null) {
            hint.setFont(base.deriveFont(Math.max(11f, base.getSize2D() - 1f)));
        }
        Color muted = UIManager.getColor("Label.disabledForeground");
        if (muted != null) {
            hint.setForeground(muted);
        }

        JButton backToBottom = new JButton("回到底部");
        backToBottom.addActionListener(event -> scrollToBottom());
        bar.add(hint, BorderLayout.WEST);
        bar.add(backToBottom, BorderLayout.EAST);
        return bar;
    }

    private static Font defaultFont() {
        Font base = UIManager.getFont("TextPane.font");
        int size = base != null ? base.getSize() : 13;
        return new Font(Font.MONOSPACED, Font.PLAIN, size);
    }

    private enum CommandKind {
        APPEND,
        CLEAR
    }

    private record LogCommand(CommandKind kind, String text, LogLevel level) {
    }

    private record RunStyle(LogLevel level, AnsiStyle style) {
    }

    private record RunRange(int offset, int length, RunStyle style) {
    }

    private final class LogTextPane extends JTextPane {

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return wrap;
        }
    }
}
