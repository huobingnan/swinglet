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
import java.util.Optional;

/**
 * 模态框外壳。
 *
 * <p>负责窗口、标题、滚动、底部按钮、确认/取消和结果返回；Bean 字段绑定、值转换、
 * 回填和校验全部由 {@link JForm} 完成。这样 JForm 可以独立嵌入页面，JModal 只负责
 * 模态生命周期。</p>
 *
 * <pre>{@code
 * JForm<User> form = SwingNext.form(user)
 *         .field("name", "姓名", nameField)
 *         .beforeSubmit(candidate -> candidate.getName().isBlank()
 *                 ? "姓名不能为空" : null)
 *         .build();
 *
 * User edited = SwingNext.modal(form)
 *         .owner(frame)
 *         .title("编辑用户")
 *         .showAndWait();
 * }</pre>
 *
 * @param <T> Bean 类型
 */
public final class JModal<T> extends JPanel {

    private static final Color ERROR = new Color(0xDC2626);

    private final JForm<T> form;
    private final JScrollPane scroll;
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
    private T result;

    public JModal(Window owner, JForm<T> form) {
        super(new BorderLayout(0, 12));
        this.owner = owner;
        this.form = Objects.requireNonNull(form, "form");
        setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        setOpaque(false);

        scroll = new JScrollPane(form,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        descriptionLabel = new JLabel();
        descriptionLabel.setVisible(false);
        Color muted = UIManager.getColor("Label.disabledForeground");
        if (muted != null) {
            descriptionLabel.setForeground(muted);
        }

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(descriptionLabel, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);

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

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public JForm<T> getForm() {
        return form;
    }

    public T getBean() {
        return form.getBean();
    }

    public T getResult() {
        return result;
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

    public JModal<T> setButtonTexts(String cancelText, String okText) {
        this.cancelText = cancelText == null ? "" : cancelText;
        this.okText = okText == null ? "" : okText;
        cancelButton.setText(this.cancelText);
        okButton.setText(this.okText);
        return this;
    }

    public int getPreferredWidth() {
        return preferredWidth;
    }

    public JModal<T> setPreferredWidth(int preferredWidth) {
        this.preferredWidth = Math.max(360, preferredWidth);
        return this;
    }

    public boolean isResizable() {
        return resizable;
    }

    public JModal<T> setResizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    public Window getOwner() {
        return owner;
    }

    public JModal<T> setOwner(Window owner) {
        this.owner = owner;
        return this;
    }

    String errorTextForTest() {
        return errorLabel.getText();
    }

    // ------------------------------------------------------------------
    // 显示
    // ------------------------------------------------------------------

    /**
     * 以模态对话框显示。确定时调用 {@link JForm#submit()}，成功后返回 Bean；
     * 取消/关闭返回 null。应在 EDT 调用。
     *
     * @return 编辑后的 Bean；取消返回 null
     */
    public T showAndWait() {
        result = null;
        form.resetFromBean();
        JDialog dialog = createDialog();
        dialog.setVisible(true);
        dialog.dispose();
        return result;
    }

    public Optional<T> showAndWaitOptional() {
        return Optional.ofNullable(showAndWait());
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
        SwingUtilities.invokeLater(form::focusFirstField);
        return dialog;
    }

    // ------------------------------------------------------------------
    // 确认 / 取消
    // ------------------------------------------------------------------

    void confirm() {
        hideError();
        if (!form.submit()) {
            showError(form.getErrorMessage());
            form.focusFirstField();
            return;
        }
        result = form.getBean();
        closeDialog();
    }

    void cancel() {
        result = null;
        closeDialog();
    }

    private void closeDialog() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog dialog) {
            dialog.dispose();
        }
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
