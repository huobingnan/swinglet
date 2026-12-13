package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 模态窗口外壳。
 *
 * <p>只负责窗口、标题、内容、滚动、按钮、关闭前回调和结果状态，接收任意
 * {@link JComponent}，不依赖表单或 Bean。JForm 可以作为普通内容传入。</p>
 *
 * <pre>{@code
 * JForm<User> form = SwingNext.form(user)
 *         .field("name", "姓名", nameField)
 *         .build();
 *
 * JModal modal = SwingNext.modal(form)
 *         .owner(frame)
 *         .title("编辑用户")
 *         .beforeClose(content -> form.submit() ? null : form.getErrorMessage())
 *         .build();
 *
 * if (modal.showAndWait()) {
 *     User edited = form.getBean();
 * }
 * }</pre>
 *
 * <p>{@link #beforeClose(Function)} 返回非空文字时会阻止关闭并在底部显示该错误。</p>
 */
public final class JModal extends JPanel {

    private static final Color ERROR = new Color(0xDC2626);

    private final JComponent content;
    private final JLabel descriptionLabel;
    private final JLabel errorLabel;
    private final JButton okButton;
    private final JButton cancelButton;

    private Window owner;
    private String title = "编辑";
    private String description = "";
    private String okText = "确定";
    private String cancelText = "取消";
    private int preferredWidth = 520;
    private boolean resizable;
    private boolean confirmed;
    private Function<JComponent, String> beforeClose;
    private Runnable onConfirm;
    private Runnable onCancel;

    public JModal(Window owner, JComponent content) {
        super(new BorderLayout(0, 12));
        this.owner = owner;
        this.content = Objects.requireNonNull(content, "content");
        setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        setOpaque(false);

        descriptionLabel = new JLabel();
        descriptionLabel.setVisible(false);
        Color muted = UIManager.getColor("Label.disabledForeground");
        if (muted != null) {
            descriptionLabel.setForeground(muted);
        }

        JComponent scrolledContent = content instanceof JScrollPane
                ? content
                : wrapInScrollPane(content);
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(descriptionLabel, BorderLayout.NORTH);
        body.add(scrolledContent, BorderLayout.CENTER);

        errorLabel = new JLabel();
        errorLabel.setForeground(ERROR);
        errorLabel.setVisible(false);

        cancelButton = new JButton(cancelText);
        cancelButton.putClientProperty(
                FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        cancelButton.addActionListener(event -> cancel());

        okButton = new JButton(okText);
        okButton.putClientProperty(FlatClientProperties.STYLE,
                "background: #2563eb; foreground: #ffffff; "
                        + "hoverBackground: #1d4ed8; pressedBackground: #1e40af");
        okButton.addActionListener(event -> confirm());

        JPanel footerButtons = new JPanel(new MigLayout(
                "insets 0, gap 8", "[]8[]", "[]"));
        footerButtons.setOpaque(false);
        footerButtons.add(cancelButton, "w 80!, h 32!");
        footerButtons.add(okButton, "w 88!, h 32!");

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(errorLabel, BorderLayout.CENTER);
        footer.add(footerButtons, BorderLayout.EAST);

        add(body, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private static JComponent wrapInScrollPane(JComponent content) {
        JScrollPane scroll = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public JComponent getContent() {
        return content;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description;
        descriptionLabel.setText(this.description);
        descriptionLabel.setVisible(!this.description.isBlank());
        revalidate();
    }

    public String getOkText() {
        return okText;
    }

    public String getCancelText() {
        return cancelText;
    }

    public JModal setButtonTexts(String cancelText, String okText) {
        this.cancelText = cancelText == null ? "" : cancelText;
        this.okText = okText == null ? "" : okText;
        cancelButton.setText(this.cancelText);
        okButton.setText(this.okText);
        return this;
    }

    public int getPreferredWidth() {
        return preferredWidth;
    }

    public JModal setPreferredWidth(int preferredWidth) {
        this.preferredWidth = Math.max(360, preferredWidth);
        return this;
    }

    public boolean isResizable() {
        return resizable;
    }

    public JModal setResizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    public Window getOwner() {
        return owner;
    }

    public JModal setOwner(Window owner) {
        this.owner = owner;
        return this;
    }

    /**
     * 关闭前回调。返回 null/空白允许关闭；返回错误文字会阻止关闭并显示该文字。
     *
     * <p>回调可以访问内容组件，例如调用 {@link JForm#submit()}。</p>
     *
     * @param beforeClose 回调
     * @return {@code this}
     */
    public JModal beforeClose(Function<JComponent, String> beforeClose) {
        this.beforeClose = beforeClose;
        return this;
    }

    public JModal beforeClose(Supplier<String> beforeClose) {
        Objects.requireNonNull(beforeClose, "beforeClose");
        return beforeClose(content -> beforeClose.get());
    }

    public Function<JComponent, String> getBeforeClose() {
        return beforeClose;
    }

    /**
     * 关闭前回调通过后执行。
     *
     * @param onConfirm 确认动作
     * @return {@code this}
     */
    public JModal onConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
        return this;
    }

    /**
     * 取消、Esc 或窗口关闭时执行。
     *
     * @param onCancel 取消动作
     * @return {@code this}
     */
    public JModal onCancel(Runnable onCancel) {
        this.onCancel = onCancel;
        return this;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    String errorTextForTest() {
        return errorLabel.getText();
    }

    // ------------------------------------------------------------------
    // 显示
    // ------------------------------------------------------------------

    /**
     * 以模态对话框显示。返回 true 表示确认关闭，false 表示取消/关闭。
     * 应在 EDT 调用。
     *
     * @return 是否确认
     */
    public boolean showAndWait() {
        confirmed = false;
        JDialog dialog = createDialog();
        dialog.setVisible(true);
        dialog.dispose();
        return confirmed;
    }

    private JDialog createDialog() {
        Window activeOwner = owner != null ? owner : activeWindow();
        JDialog dialog = new JDialog(activeOwner, title,
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setResizable(resizable);
        Container parent = getParent();
        if (parent != null) {
            parent.remove(this);
        }
        dialog.setContentPane(this);
        dialog.pack();
        int width = Math.max(preferredWidth, dialog.getWidth());
        int height = Math.min(640, Math.max(220, dialog.getHeight()));
        dialog.setSize(width, height);
        dialog.setMinimumSize(new Dimension(Math.min(preferredWidth, width), 220));
        dialog.setLocationRelativeTo(activeOwner);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "modalCancel");
        dialog.getRootPane().getActionMap().put("modalCancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                cancel();
            }
        });
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                cancel();
            }
        });
        SwingUtilities.invokeLater(this::focusFirstComponent);
        return dialog;
    }

    // ------------------------------------------------------------------
    // 确认 / 取消
    // ------------------------------------------------------------------

    void confirm() {
        hideError();
        try {
            if (beforeClose != null) {
                String error = beforeClose.apply(content);
                if (error != null && !error.isBlank()) {
                    showError(error);
                    focusFirstComponent();
                    return;
                }
            }
            if (onConfirm != null) {
                onConfirm.run();
            }
        } catch (RuntimeException ex) {
            showError(messageOf(ex));
            focusFirstComponent();
            return;
        }
        confirmed = true;
        closeDialog();
    }

    void cancel() {
        confirmed = false;
        if (onCancel != null) {
            try {
                onCancel.run();
            } catch (RuntimeException ignored) {
                // 取消动作异常不阻止关闭
            }
        }
        closeDialog();
    }

    private void closeDialog() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog dialog) {
            dialog.dispose();
        }
    }

    private void focusFirstComponent() {
        Component first = focusable(content);
        if (first != null) {
            first.requestFocusInWindow();
        } else {
            okButton.requestFocusInWindow();
        }
    }

    private static Component focusable(Component component) {
        if (component.isVisible() && component.isEnabled() && component.isFocusable()) {
            return component;
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                Component result = focusable(child);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(message != null && !message.isBlank());
        revalidate();
        repaint();
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }

    private static String messageOf(Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        String message = cause.getMessage();
        return message == null || message.isBlank()
                ? cause.getClass().getSimpleName()
                : message;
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
}
