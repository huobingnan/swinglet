package buddha.swingnext.builder;

import buddha.swingnext.component.JModal;

import javax.swing.JComponent;
import java.awt.Window;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * {@link JModal} 的链式 Builder。
 *
 * <pre>{@code
 * JForm<User> form = SwingNext.form(user)
 *         .field("name", "姓名", nameField)
 *         .beforeSubmit(candidate -> candidate.getName().isBlank()
 *                 ? "姓名不能为空" : null)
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
 */
public final class ModalBuilder {

    private final JComponent content;
    private Window owner;
    private String title = "编辑";
    private String description;
    private String okText = "确定";
    private String cancelText = "取消";
    private int width = 520;
    private boolean resizable;
    private Function<JComponent, String> beforeClose;
    private Runnable onConfirm;
    private Runnable onCancel;

    /**
     * 通常通过 {@code SwingNext.modal(content)} 创建。
     *
     * @param content 任意内容组件
     */
    public ModalBuilder(JComponent content) {
        this.content = Objects.requireNonNull(content, "content");
    }

    public ModalBuilder owner(Window owner) {
        this.owner = owner;
        return this;
    }

    public ModalBuilder title(String title) {
        this.title = title;
        return this;
    }

    public ModalBuilder description(String description) {
        this.description = description;
        return this;
    }

    public ModalBuilder okText(String okText) {
        this.okText = okText;
        return this;
    }

    public ModalBuilder cancelText(String cancelText) {
        this.cancelText = cancelText;
        return this;
    }

    public ModalBuilder width(int width) {
        if (width < 360) {
            throw new IllegalArgumentException("width must be at least 360");
        }
        this.width = width;
        return this;
    }

    public ModalBuilder resizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    /**
     * 关闭前回调。返回 null/空白允许关闭；返回错误文字阻止关闭并显示错误。
     *
     * @param beforeClose 回调
     * @return {@code this}
     */
    public ModalBuilder beforeClose(Function<JComponent, String> beforeClose) {
        this.beforeClose = beforeClose;
        return this;
    }

    public ModalBuilder beforeClose(Supplier<String> beforeClose) {
        Objects.requireNonNull(beforeClose, "beforeClose");
        return beforeClose(content -> beforeClose.get());
    }

    public ModalBuilder onConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
        return this;
    }

    public ModalBuilder onCancel(Runnable onCancel) {
        this.onCancel = onCancel;
        return this;
    }

    public JModal build() {
        JModal modal = new JModal(owner, content);
        modal.setTitle(title);
        if (description != null) {
            modal.setDescription(description);
        }
        modal.setButtonTexts(cancelText, okText);
        modal.setPreferredWidth(width);
        modal.setResizable(resizable);
        modal.beforeClose(beforeClose);
        modal.onConfirm(onConfirm);
        modal.onCancel(onCancel);
        return modal;
    }

    /**
     * 构建并显示。
     *
     * @return true 表示确认，false 表示取消/关闭
     */
    public boolean showAndWait() {
        return build().showAndWait();
    }
}
