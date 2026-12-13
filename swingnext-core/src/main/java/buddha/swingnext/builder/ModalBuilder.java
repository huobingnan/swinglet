package buddha.swingnext.builder;

import buddha.swingnext.component.JModal;
import buddha.swingnext.component.ModalField;

import javax.swing.JComponent;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * {@link JModal} 的链式 Builder。
 *
 * <pre>{@code
 * User edited = SwingNext.modal(user)
 *         .title("编辑用户")
 *         .field("name", "姓名", nameField)
 *         .field("role", "角色", roleCombo)
 *         .display("id", "用户 ID", idLabel)
 *         .beforeClose(candidate -> candidate.getName().isBlank()
 *                 ? "姓名不能为空" : null)
 *         .showAndWait();
 * }</pre>
 *
 * @param <T> Bean 类型
 */
public final class ModalBuilder<T> {

    private final T bean;
    private final java.util.List<ModalField> fields = new ArrayList<>();
    private Window owner;
    private String title = "编辑";
    private String description;
    private String okText = "确定";
    private String cancelText = "取消";
    private int width = 520;
    private boolean resizable;
    private Function<T, String> beforeClose;

    /**
     * 通常通过 {@code SwingNext.modal(bean)} 创建。
     *
     * @param bean Bean 对象
     */
    public ModalBuilder(T bean) {
        this.bean = Objects.requireNonNull(bean, "bean");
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

    /**
     * 绑定一个可编辑字段。
     *
     * @param property  Bean 属性名
     * @param label     显示标签
     * @param component 编辑组件
     * @return {@code this}
     */
    public ModalBuilder<T> field(String property, String label, JComponent component) {
        fields.add(ModalField.of(property, label, component));
        return this;
    }

    /**
     * 绑定一个自定义 reader/writer 的字段。
     *
     * @param property Bean 属性名
     * @param label    显示标签
     * @param component 组件
     * @param reader   从组件读取值
     * @param writer   把 Bean 值写入组件
     * @return {@code this}
     */
    public ModalBuilder<T> field(String property, String label, JComponent component,
                                 Function<JComponent, Object> reader,
                                 BiConsumer<JComponent, Object> writer) {
        fields.add(ModalField.of(property, label, component)
                .reader(reader)
                .writer(writer));
        return this;
    }

    /**
     * 只读展示字段。
     *
     * @param property  Bean 属性名
     * @param label     显示标签
     * @param component 展示组件
     * @return {@code this}
     */
    public ModalBuilder<T> display(String property, String label, JComponent component) {
        fields.add(ModalField.of(property, label, component).readOnly());
        return this;
    }

    public ModalBuilder<T> field(ModalField field) {
        fields.add(Objects.requireNonNull(field, "field"));
        return this;
    }

    /**
     * 确认关闭前的校验钩子。返回 null/空白允许关闭；返回文字阻止关闭并显示错误。
     *
     * @param beforeClose 校验回调
     * @return {@code this}
     */
    public ModalBuilder<T> beforeClose(Function<T, String> beforeClose) {
        this.beforeClose = beforeClose;
        return this;
    }

    public JModal<T> build() {
        JModal<T> modal = new JModal<>(owner, bean);
        modal.setTitle(title);
        if (description != null) {
            modal.setDescription(description);
        }
        modal.setButtonTexts(cancelText, okText);
        modal.setPreferredWidth(width);
        modal.setResizable(resizable);
        modal.setBeforeClose(beforeClose);
        for (ModalField field : fields) {
            modal.addField(field);
        }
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

    public java.util.Optional<T> showAndWaitOptional() {
        return java.util.Optional.ofNullable(showAndWait());
    }
}
