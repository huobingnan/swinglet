package buddha.swingnext.builder;

import buddha.swingnext.component.FormField;
import buddha.swingnext.component.JForm;

import javax.swing.JComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * {@link JForm} 的链式 Builder。
 *
 * <pre>{@code
 * JForm<User> form = SwingNext.form(user)
 *         .field("name", "姓名", nameField)
 *         .field("role", "角色", roleCombo)
 *         .display("id", "ID", idLabel)
 *         .beforeSubmit(candidate -> candidate.getName().isBlank()
 *                 ? "姓名不能为空" : null)
 *         .build();
 * }</pre>
 *
 * @param <T> Bean 类型
 */
public final class FormBuilder<T> {

    private final T bean;
    private final List<FormField> fields = new ArrayList<>();
    private Function<T, String> beforeSubmit;

    /**
     * 通常通过 {@code SwingNext.form(bean)} 创建。
     *
     * @param bean Bean 对象
     */
    public FormBuilder(T bean) {
        this.bean = Objects.requireNonNull(bean, "bean");
    }

    public FormBuilder<T> field(String property, String label, JComponent component) {
        fields.add(FormField.of(property, label, component));
        return this;
    }

    public FormBuilder<T> field(String property, String label, JComponent component,
                                Function<JComponent, Object> reader,
                                BiConsumer<JComponent, Object> writer) {
        fields.add(FormField.of(property, label, component)
                .reader(reader)
                .writer(writer));
        return this;
    }

    public FormBuilder<T> display(String property, String label, JComponent component) {
        fields.add(FormField.of(property, label, component).readOnly());
        return this;
    }

    public FormBuilder<T> field(FormField field) {
        fields.add(Objects.requireNonNull(field, "field"));
        return this;
    }

    /**
     * 提交前的校验钩子。返回 null/空白允许提交；返回错误文字阻止提交并回滚本次写入。
     *
     * @param beforeSubmit 校验回调
     * @return {@code this}
     */
    public FormBuilder<T> beforeSubmit(Function<T, String> beforeSubmit) {
        this.beforeSubmit = beforeSubmit;
        return this;
    }

    public JForm<T> build() {
        JForm<T> form = new JForm<>(bean);
        form.beforeSubmit(beforeSubmit);
        for (FormField field : fields) {
            form.addField(field);
        }
        return form;
    }
}
