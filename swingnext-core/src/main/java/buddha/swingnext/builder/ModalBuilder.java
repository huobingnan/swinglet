package buddha.swingnext.builder;

import buddha.swingnext.component.JForm;
import buddha.swingnext.component.JModal;

import java.awt.Window;
import java.util.Objects;
import java.util.Optional;

/**
 * {@link JModal} 的链式 Builder。
 *
 * <p>Modal 只负责窗口和按钮，Bean 表单交给 {@link JForm}：</p>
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
public final class ModalBuilder<T> {

    private final JForm<T> form;
    private Window owner;
    private String title = "编辑";
    private String description;
    private String okText = "确定";
    private String cancelText = "取消";
    private int width = 520;
    private boolean resizable;

    /**
     * 通常通过 {@code SwingNext.modal(form)} 创建。
     *
     * @param form 表单
     */
    public ModalBuilder(JForm<T> form) {
        this.form = Objects.requireNonNull(form, "form");
    }

    public ModalBuilder<T> owner(Window owner) {
        this.owner = owner;
        return this;
    }

    public ModalBuilder<T> title(String title) {
        this.title = title;
        return this;
    }

    public ModalBuilder<T> description(String description) {
        this.description = description;
        return this;
    }

    public ModalBuilder<T> okText(String okText) {
        this.okText = okText;
        return this;
    }

    public ModalBuilder<T> cancelText(String cancelText) {
        this.cancelText = cancelText;
        return this;
    }

    public ModalBuilder<T> width(int width) {
        if (width < 360) {
            throw new IllegalArgumentException("width must be at least 360");
        }
        this.width = width;
        return this;
    }

    public ModalBuilder<T> resizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    public JModal<T> build() {
        JModal<T> modal = new JModal<>(owner, form);
        modal.setTitle(title);
        if (description != null) {
            modal.setDescription(description);
        }
        modal.setButtonTexts(cancelText, okText);
        modal.setPreferredWidth(width);
        modal.setResizable(resizable);
        return modal;
    }

    /**
     * 构建并显示，返回编辑后的 Bean；取消返回 null。
     *
     * @return Bean 或 null
     */
    public T showAndWait() {
        return build().showAndWait();
    }

    public Optional<T> showAndWaitOptional() {
        return Optional.ofNullable(showAndWait());
    }
}
