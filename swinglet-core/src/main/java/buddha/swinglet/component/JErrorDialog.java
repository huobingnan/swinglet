package buddha.swinglet.component;

import buddha.swinglet.util.Edt;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 运行时异常对话框。
 *
 * <p>把一个 {@link Throwable} 呈现为模态对话框：顶部是标题与一行异常摘要
 * （异常类型 + 消息），底部可展开完整堆栈（含 {@code Caused by} 链）并复制到剪贴板。
 * 默认只显示摘要，点击「查看详情」才展开堆栈。</p>
 *
 * <p>通常通过 {@code Swinglet.errorDialog(...)} 创建：</p>
 *
 * <pre>{@code
 * try {
 *     save(user);
 * } catch (RuntimeException ex) {
 *     Swinglet.errorDialog(ex)
 *             .owner(frame)
 *             .title("保存失败")
 *             .showAndWait();
 * }
 * }</pre>
 *
 * <p>需要「任何未捕获异常都自动弹窗」时，调用 {@code Swinglet.installErrorHandler()}
 * 安装全局处理器。</p>
 */
public final class JErrorDialog extends JPanel {

    private static final String DEFAULT_TITLE = "发生错误";
    private static final String UNKNOWN_SUMMARY = "发生未知错误";
    private static final int MIN_WIDTH = 360;
    private static final int MAX_HEIGHT = 640;
    private static final int DETAILS_HEIGHT = 240;

    private final Throwable throwable;

    private final JLabel titleLabel;
    private final JLabel summaryLabel;
    private final JLabel contextLabel;
    private final JPanel detailsPanel;
    private final JScrollPane detailsScroll;
    private final JTextArea detailsArea;
    private final JButton toggleButton;
    private final JButton copyButton;
    private final JButton closeButton;

    private String title = DEFAULT_TITLE;
    private String message;
    private String context = "";
    private int preferredWidth = 520;
    private boolean detailsVisible;
    private Window owner;
    private Runnable onClose;
    private boolean closed;

    private Timer copyTimer;

    /**
     * 通常通过 {@code Swinglet.errorDialog(...)} 创建。
     *
     * @param throwable 要展示的异常，允许为 null
     */
    public JErrorDialog(Throwable throwable) {
        super(new MigLayout("insets 20, fillx, wrap 2", "[26!]12[grow,fill]", "[]8[]8[]"));
        this.throwable = throwable;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());

        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        Color foreground = UIManager.getColor("Label.foreground");
        Color muted = UIManager.getColor("Label.disabledForeground");
        if (muted == null) {
            muted = new Color(0x6B7280);
        }

        JLabel iconLabel = new JLabel(NotificationIcons.icon(NotificationType.ERROR));
        iconLabel.setVerticalAlignment(JLabel.TOP);
        iconLabel.setFocusable(false);

        titleLabel = new JLabel();
        titleLabel.setFont(base.deriveFont(Font.BOLD, base.getSize2D() + 2f));
        titleLabel.setForeground(foreground);
        titleLabel.setFocusable(false);

        summaryLabel = new JLabel();
        summaryLabel.setFont(base);
        summaryLabel.setForeground(muted);
        summaryLabel.setFocusable(false);
        summaryLabel.getAccessibleContext().setAccessibleName("异常摘要");

        contextLabel = new JLabel();
        contextLabel.setFont(base.deriveFont(Font.PLAIN, base.getSize2D() - 1f));
        contextLabel.setForeground(muted);
        contextLabel.setFocusable(false);

        JPanel header = new JPanel(new MigLayout("fillx, insets 0", "[grow,fill]", "[]3[]3[]"));
        header.setOpaque(false);
        header.add(titleLabel, "growx, wrap");
        header.add(summaryLabel, "growx, wrap");
        header.add(contextLabel, "growx");

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailsArea.setTabSize(4);
        detailsArea.getAccessibleContext().setAccessibleName("异常堆栈");
        applyDetailsBackground(detailsArea);

        detailsScroll = new JScrollPane(detailsArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        detailsScroll.setBorder(BorderFactory.createLineBorder(borderColor()));
        detailsScroll.getViewport().setOpaque(true);
        detailsScroll.getViewport().setBackground(detailsArea.getBackground());
        detailsScroll.getVerticalScrollBar().setUnitIncrement(16);
        detailsScroll.setPreferredSize(new Dimension(0, DETAILS_HEIGHT));

        detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setOpaque(false);
        detailsPanel.add(detailsScroll, BorderLayout.CENTER);
        detailsPanel.setVisible(false);

        toggleButton = new JButton("查看详情");
        toggleButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        toggleButton.setForeground(new Color(0x2563EB));
        toggleButton.addActionListener(event -> toggleDetails());

        copyButton = new JButton("复制详情");
        copyButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        copyButton.setForeground(new Color(0x2563EB));
        copyButton.addActionListener(event -> copyDetailsToClipboard());

        closeButton = new JButton("关闭");
        closeButton.putClientProperty(FlatClientProperties.STYLE,
                "background: #2563eb; foreground: #ffffff; "
                        + "hoverBackground: #1d4ed8; pressedBackground: #1e40af");
        closeButton.addActionListener(event -> closeDialog());

        JPanel footerLeft = new JPanel(new MigLayout("insets 0, gap 12", "[]12[]", "[]"));
        footerLeft.setOpaque(false);
        footerLeft.add(toggleButton, "w pref!");
        footerLeft.add(copyButton, "w pref!");

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(footerLeft, BorderLayout.WEST);
        footer.add(closeButton, BorderLayout.EAST);

        add(iconLabel, "aligny top");
        add(header, "growx, aligny top");
        add(detailsPanel, "span 2, growx, hidemode 2");
        add(footer, "span 2, growx");

        applyTitle();
        applySummary();
        applyContext();
        applyDetailsText();
        getAccessibleContext().setAccessibleName(this.title);
        getAccessibleContext().setAccessibleDescription(getSummaryText());
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public Throwable getThrowable() {
        return throwable;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
        applyTitle();
        getAccessibleContext().setAccessibleName(this.title);
    }

    /**
     * 自定义摘要文字；非空时覆盖自动摘要。
     *
     * @param message 摘要文字，null 表示自动生成
     */
    public void setMessage(String message) {
        this.message = message;
        applySummary();
        getAccessibleContext().setAccessibleDescription(getSummaryText());
    }

    public String getMessage() {
        return message;
    }

    /**
     * 补充信息行，例如线程名、时间戳。
     *
     * @param context 补充信息，null 或空白表示不显示
     */
    public void setContext(String context) {
        this.context = context == null ? "" : context;
        applyContext();
    }

    public String getContext() {
        return context;
    }

    public int getPreferredWidth() {
        return preferredWidth;
    }

    /**
     * 设置对话框宽度；小于 360 时按 360 处理。
     *
     * @param preferredWidth 期望宽度
     */
    public void setPreferredWidth(int preferredWidth) {
        this.preferredWidth = Math.max(MIN_WIDTH, preferredWidth);
        applySummary();
        applyContext();
    }

    public boolean isDetailsVisible() {
        return detailsVisible;
    }

    /**
     * 展开或折叠堆栈详情。
     *
     * @param detailsVisible 是否展开
     */
    public void setDetailsVisible(boolean detailsVisible) {
        this.detailsVisible = detailsVisible;
        detailsPanel.setVisible(detailsVisible);
        toggleButton.setText(detailsVisible ? "隐藏详情" : "查看详情");
        revalidate();
        repaint();
    }

    /**
     * 展开或折叠堆栈详情。
     */
    public void toggleDetails() {
        setDetailsVisible(!detailsVisible);
    }

    public Window getOwner() {
        return owner;
    }

    public void setOwner(Window owner) {
        this.owner = owner;
    }

    /**
     * 关闭后回调。
     *
     * @param onClose 回调
     */
    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public Runnable getOnClose() {
        return onClose;
    }

    public boolean isClosed() {
        return closed;
    }

    // ------------------------------------------------------------------
    // 文本
    // ------------------------------------------------------------------

    /**
     * 最终摘要文字：自定义摘要优先，否则为「异常类型: 消息」。
     *
     * @return 摘要文字
     */
    public String getSummaryText() {
        if (message != null && !message.isBlank()) {
            return message;
        }
        if (throwable == null) {
            return UNKNOWN_SUMMARY;
        }
        String type = throwable.getClass().getName();
        String detail = throwable.getMessage();
        if (detail == null || detail.isBlank()) {
            return type;
        }
        return type + ": " + detail;
    }

    /**
     * 完整堆栈文本，包含 {@code Caused by} 链。
     *
     * @return 堆栈文本；没有异常时返回空串
     */
    public String getDetailsText() {
        if (throwable == null) {
            return "";
        }
        StringWriter writer = new StringWriter();
        try {
            throwable.printStackTrace(new PrintWriter(writer));
        } catch (RuntimeException ex) {
            return throwable.getClass().getName() + ": " + throwable.getMessage();
        }
        return writer.toString();
    }

    // ------------------------------------------------------------------
    // 剪贴板
    // ------------------------------------------------------------------

    /**
     * 把完整堆栈复制到系统剪贴板。
     *
     * <p>无剪贴板、无头环境或权限不足时返回 false，不抛异常。</p>
     *
     * @return 是否复制成功
     */
    public boolean copyDetailsToClipboard() {
        String text = getDetailsText();
        if (text == null || text.isBlank()) {
            return false;
        }
        if (GraphicsEnvironment.isHeadless()) {
            return false;
        }
        try {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(new StringSelection(text), null);
            flashCopied();
            return true;
        } catch (RuntimeException ex) {
            copyButton.setToolTipText("复制失败：" + ex.getMessage());
            return false;
        }
    }

    private void flashCopied() {
        copyButton.setToolTipText(null);
        copyButton.setText("已复制");
        if (copyTimer != null) {
            copyTimer.stop();
        }
        copyTimer = new Timer(1500, event -> copyButton.setText("复制详情"));
        copyTimer.setRepeats(false);
        copyTimer.start();
    }

    // ------------------------------------------------------------------
    // 显示
    // ------------------------------------------------------------------

    /**
     * 以模态对话框显示，阻塞到用户关闭。
     *
     * <p>非 EDT 线程调用时会转发到 EDT 执行。</p>
     */
    public void showAndWait() {
        if (SwingUtilities.isEventDispatchThread()) {
            showOnEdt();
        } else {
            Edt.call(() -> {
                showOnEdt();
                return null;
            });
        }
    }

    private void showOnEdt() {
        closed = false;
        Window activeOwner = resolveOwner();
        JDialog dialog = new JDialog(activeOwner, title,
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        Container parent = getParent();
        if (parent != null) {
            parent.remove(this);
        }
        dialog.setContentPane(this);
        dialog.pack();
        int width = Math.max(preferredWidth, dialog.getWidth());
        int height = Math.min(MAX_HEIGHT, Math.max(220, dialog.getHeight()));
        dialog.setSize(width, height);
        dialog.setMinimumSize(new Dimension(Math.min(preferredWidth, width), 220));
        dialog.setLocationRelativeTo(activeOwner);
        dialog.getRootPane().setDefaultButton(closeButton);
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "errorDialogClose");
        dialog.getRootPane().getActionMap().put("errorDialogClose", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                closeDialog();
            }
        });
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeDialog();
            }
        });
        SwingUtilities.invokeLater(closeButton::requestFocusInWindow);
        dialog.setVisible(true);
        dialog.dispose();
    }

    private Window resolveOwner() {
        Window candidate = owner != null ? owner : activeWindow();
        if (candidate instanceof java.awt.Frame || candidate instanceof java.awt.Dialog) {
            return candidate;
        }
        return null;
    }

    /** 包内可见，供测试触发关闭流程。 */
    void closeDialog() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog dialog) {
            dialog.dispose();
        }
        if (closed) {
            return;
        }
        closed = true;
        if (onClose != null) {
            try {
                onClose.run();
            } catch (RuntimeException ignored) {
                // 关闭回调异常不影响关闭流程
            }
        }
    }

    // ------------------------------------------------------------------
    // 渲染
    // ------------------------------------------------------------------

    private void applyTitle() {
        titleLabel.setText(title);
    }

    private void applySummary() {
        summaryLabel.setText(wrapHtml(getSummaryText(), summaryWidth(), summaryLabel));
    }

    private void applyContext() {
        contextLabel.setText(wrapHtml(context, summaryWidth(), contextLabel));
        contextLabel.setVisible(context != null && !context.isBlank());
    }

    /**
     * 摘要与补充信息的排版宽度：对话框宽度减去图标、间距和内边距。
     *
     * @return 可用宽度
     */
    private int summaryWidth() {
        return Math.max(160, preferredWidth - 80);
    }

    private static String wrapHtml(String text, int maxWidth, JLabel label) {
        if (text == null || text.isBlank()) {
            return "";
        }
        FontMetrics metrics = label.getFontMetrics(label.getFont());
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\\n", -1)) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            int lastSpace = -1;
            for (int i = 0; i < paragraph.length(); i++) {
                char c = paragraph.charAt(i);
                if (metrics.stringWidth(line.toString() + c) > maxWidth
                        && line.length() > 0 && !isClosingPunctuation(c)) {
                    int breakAt = lastSpace > 0 ? lastSpace : line.length();
                    lines.add(line.substring(0, breakAt).stripTrailing());
                    String rest = line.substring(breakAt).stripLeading() + c;
                    line = new StringBuilder(rest);
                    lastSpace = -1;
                } else {
                    line.append(c);
                    if (c == ' ') {
                        lastSpace = line.length() - 1;
                    }
                }
            }
            if (line.length() > 0) {
                lines.add(line.toString());
            }
        }
        StringBuilder html = new StringBuilder("<html><body>");
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                html.append("<br>");
            }
            String escaped = lines.get(i).replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");
            html.append(escaped);
        }
        return html.append("</body></html>").toString();
    }

    private static boolean isClosingPunctuation(char c) {
        return "。，、；：！？）》】」』”’".indexOf(c) >= 0;
    }

    private void applyDetailsText() {
        detailsArea.setText(getDetailsText());
        detailsArea.setCaretPosition(0);
    }

    private void applyDetailsBackground(JTextArea area) {
        Color background = UIManager.getColor("TextArea.background");
        if (background == null) {
            background = UIManager.getColor("Panel.background");
        }
        if (background == null) {
            background = Color.WHITE;
        }
        area.setBackground(background);
    }

    private static Color borderColor() {
        return FlatLaf.isLafDark() ? new Color(0x3F3F46) : new Color(0xE5E7EB);
    }

    private static Window activeWindow() {
        Window active = java.awt.KeyboardFocusManager
                .getCurrentKeyboardFocusManager().getActiveWindow();
        if (active != null) {
            return active;
        }
        for (Window window : Window.getWindows()) {
            if (window.isShowing()) {
                return window;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // 测试钩子
    // ------------------------------------------------------------------

    String summaryTextForTest() {
        return summaryLabel.getText();
    }

    String detailsTextForTest() {
        return detailsArea.getText();
    }

    boolean detailsExpandedForTest() {
        return detailsPanel.isVisible();
    }

    String toggleTextForTest() {
        return toggleButton.getText();
    }
}
