package buddha.swingnext.component;

import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Bean 表单。
 *
 * <p>负责 Bean 属性与 Swing 组件的双向绑定、值转换、回填、提交校验和回滚。它不包含
 * 窗口、按钮或生命周期；可以单独嵌入页面，也可以交给 {@link JModal} 作为模态框内容。</p>
 *
 * <pre>{@code
 * JForm<User> form = SwingNext.form(user)
 *         .field("name", "姓名", nameField)
 *         .field("role", "角色", roleCombo)
 *         .beforeSubmit(candidate -> candidate.getName().isBlank()
 *                 ? "姓名不能为空" : null)
 *         .build();
 *
 * if (form.submit()) {
 *     User edited = form.getBean();
 * }
 * }</pre>
 *
 * @param <T> Bean 类型
 */
public final class JForm<T> extends JPanel {

    private final T bean;
    private final Map<String, PropertyDescriptor> properties;
    private final List<FormField> fields = new ArrayList<>();
    private final List<Binding> bindings = new ArrayList<>();
    private Function<T, String> beforeSubmit;
    private String errorMessage = "";

    public JForm(T bean) {
        super(new MigLayout("insets 0, fillx, wrap 2",
                "[110!][grow,fill]", "[]12[]"));
        this.bean = Objects.requireNonNull(bean, "bean");
        this.properties = introspect(bean.getClass());
        setOpaque(false);
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public T getBean() {
        return bean;
    }

    public int getFieldCount() {
        return fields.size();
    }

    public List<FormField> getFields() {
        return java.util.Collections.unmodifiableList(new ArrayList<>(fields));
    }

    public void addField(FormField field) {
        Objects.requireNonNull(field, "field");
        Binding binding = resolve(field);
        fields.add(field);
        bindings.add(binding);

        JLabel label = new JLabel(field.getLabel());
        label.setVerticalAlignment(JLabel.TOP);
        Color muted = UIManager.getColor("Label.disabledForeground");
        if (muted != null) {
            label.setForeground(muted);
        }
        if (field.getLabel().isBlank()) {
            add(field.getComponent(), "span 2, growx");
        } else {
            add(label, "aligny top");
            add(field.getComponent(), "growx");
        }
        initializeField(binding);
        revalidate();
    }

    /**
     * 提交前的校验钩子。返回 null/空白允许提交；返回文字阻止提交并回滚本次写入。
     *
     * @param beforeSubmit 校验回调
     * @return {@code this}
     */
    public JForm<T> beforeSubmit(Function<T, String> beforeSubmit) {
        this.beforeSubmit = beforeSubmit;
        return this;
    }

    public Function<T, String> getBeforeSubmit() {
        return beforeSubmit;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void clearError() {
        errorMessage = "";
    }

    // ------------------------------------------------------------------
    // 回填 / 提交
    // ------------------------------------------------------------------

    /**
     * 从 Bean 重新填充所有字段。
     */
    public void resetFromBean() {
        clearError();
        for (Binding binding : bindings) {
            try {
                writeComponent(binding, readBean(binding));
            } catch (RuntimeException ex) {
                errorMessage = "字段「" + binding.field.getLabel() + "」初始化失败："
                        + messageOf(ex);
            }
        }
    }

    /**
     * 校验、类型转换并写回 Bean。
     *
     * @return 成功返回 true；失败返回 false，错误信息见 {@link #getErrorMessage()}
     */
    public boolean submit() {
        clearError();
        List<Update> updates = new ArrayList<>();
        for (Binding binding : bindings) {
            if (binding.field.isReadOnly()) {
                continue;
            }
            try {
                Object raw = readComponent(binding);
                Object value = convertValue(raw, binding.descriptor.getPropertyType());
                Object old = readBean(binding);
                updates.add(new Update(binding, old, value));
            } catch (RuntimeException ex) {
                errorMessage = "字段「" + binding.field.getLabel() + "」："
                        + messageOf(ex);
                focus(binding);
                return false;
            }
        }

        List<Update> applied = new ArrayList<>();
        try {
            for (Update update : updates) {
                writeBean(update.binding, update.newValue);
                applied.add(update);
            }
            if (beforeSubmit != null) {
                String error = beforeSubmit.apply(bean);
                if (error != null && !error.isBlank()) {
                    rollback(applied);
                    errorMessage = error;
                    focusFirstField();
                    return false;
                }
            }
        } catch (RuntimeException ex) {
            rollback(applied);
            errorMessage = messageOf(ex);
            return false;
        }
        return true;
    }

    public void focusFirstField() {
        for (FormField field : fields) {
            JComponent component = field.getComponent();
            if (component.isShowing() && component.isEnabled() && component.isFocusable()) {
                component.requestFocusInWindow();
                return;
            }
        }
        requestFocusInWindow();
    }

    private void rollback(List<Update> applied) {
        for (int i = applied.size() - 1; i >= 0; i--) {
            Update update = applied.get(i);
            try {
                writeBean(update.binding, update.oldValue);
            } catch (RuntimeException ignored) {
                // 回滚失败时保留原校验错误
            }
        }
    }

    private void focus(Binding binding) {
        JComponent component = binding.field.getComponent();
        if (component.isShowing() && component.isFocusable()) {
            component.requestFocusInWindow();
        }
    }

    // ------------------------------------------------------------------
    // Bean 绑定
    // ------------------------------------------------------------------

    private Binding resolve(FormField field) {
        PropertyDescriptor descriptor = properties.get(field.getProperty());
        if (descriptor == null) {
            throw new IllegalArgumentException("Bean 属性不存在: " + field.getProperty());
        }
        Method getter = descriptor.getReadMethod();
        Method setter = descriptor.getWriteMethod();
        if (!field.isReadOnly() && setter == null) {
            throw new IllegalArgumentException("Bean 属性不可写: " + field.getProperty());
        }
        makeAccessible(getter);
        makeAccessible(setter);
        return new Binding(field, descriptor, getter, setter);
    }

    private static void makeAccessible(Method method) {
        if (method != null) {
            try {
                method.setAccessible(true);
            } catch (RuntimeException ignored) {
                // 公共方法无需设置
            }
        }
    }

    private static Map<String, PropertyDescriptor> introspect(Class<?> type) {
        try {
            BeanInfo info = Introspector.getBeanInfo(type, Object.class);
            Map<String, PropertyDescriptor> map = new HashMap<>();
            for (PropertyDescriptor descriptor : info.getPropertyDescriptors()) {
                map.put(descriptor.getName(), descriptor);
            }
            return map;
        } catch (IntrospectionException ex) {
            throw new IllegalArgumentException("无法读取 Bean 属性: " + type.getName(), ex);
        }
    }

    private Object readBean(Binding binding) {
        if (binding.getter == null) {
            return null;
        }
        try {
            return binding.getter.invoke(bean);
        } catch (IllegalAccessException | InvocationTargetException ex) {
            throw new IllegalStateException("读取 Bean 属性失败: "
                    + binding.field.getProperty(), cause(ex));
        }
    }

    private void writeBean(Binding binding, Object value) {
        if (binding.setter == null) {
            return;
        }
        try {
            binding.setter.invoke(bean, value);
        } catch (IllegalAccessException | InvocationTargetException ex) {
            throw new IllegalArgumentException("写入 Bean 属性失败: "
                    + binding.field.getProperty(), cause(ex));
        }
    }

    private void initializeField(Binding binding) {
        try {
            writeComponent(binding, readBean(binding));
        } catch (RuntimeException ex) {
            errorMessage = "字段「" + binding.field.getLabel() + "」初始化失败："
                    + messageOf(ex);
        }
    }

    private Object readComponent(Binding binding) {
        FormField field = binding.field;
        if (field.getReader() != null) {
            return field.getReader().apply(field.getComponent());
        }
        JComponent component = field.getComponent();
        if (component instanceof JSwitch value) {
            return value.isSelected();
        }
        if (component instanceof JCheckBox value) {
            return value.isSelected();
        }
        if (component instanceof JToggleButton value) {
            return value.isSelected();
        }
        if (component instanceof JComboBox<?> value) {
            return value.getSelectedItem();
        }
        if (component instanceof JSpinner value) {
            return value.getValue();
        }
        if (component instanceof JSlider value) {
            return value.getValue();
        }
        if (component instanceof JDateTimePicker value) {
            return value.getValue();
        }
        if (component instanceof JFormattedTextField value) {
            return value.getValue();
        }
        if (component instanceof JPasswordField value) {
            return new String(value.getPassword());
        }
        if (component instanceof JTextComponent value) {
            return value.getText();
        }
        if (component instanceof JLabel value) {
            return value.getText();
        }
        throw new IllegalArgumentException("不支持的组件，请为字段提供 reader");
    }

    private void writeComponent(Binding binding, Object value) {
        FormField field = binding.field;
        if (field.getWriter() != null) {
            field.getWriter().accept(field.getComponent(), value);
            return;
        }
        JComponent component = field.getComponent();
        if (component instanceof JSwitch toggle) {
            toggle.setSelected(Boolean.TRUE.equals(value));
            return;
        }
        if (component instanceof JCheckBox checkBox) {
            checkBox.setSelected(Boolean.TRUE.equals(value));
            return;
        }
        if (component instanceof JToggleButton toggle) {
            toggle.setSelected(Boolean.TRUE.equals(value));
            return;
        }
        if (component instanceof JComboBox<?> comboBox) {
            comboBox.setSelectedItem(value);
            return;
        }
        if (component instanceof JSpinner spinner) {
            if (value != null) {
                spinner.setValue(value);
            }
            return;
        }
        if (component instanceof JSlider slider) {
            if (value instanceof Number number) {
                slider.setValue(number.intValue());
            }
            return;
        }
        if (component instanceof JDateTimePicker picker) {
            picker.setValue(value);
            return;
        }
        if (component instanceof JFormattedTextField formatted) {
            formatted.setValue(value);
            return;
        }
        if (component instanceof JPasswordField password) {
            password.setText(value == null ? "" : String.valueOf(value));
            return;
        }
        if (component instanceof JTextComponent text) {
            text.setText(value == null ? "" : String.valueOf(value));
            return;
        }
        if (component instanceof JLabel label) {
            label.setText(value == null ? "" : String.valueOf(value));
            return;
        }
        if (field.isReadOnly()) {
            return;
        }
        throw new IllegalArgumentException("不支持的组件，请为字段提供 writer");
    }

    static Object convertValue(Object value, Class<?> targetType) {
        if (targetType == null || targetType == Object.class) {
            return value;
        }
        Class<?> target = wrap(targetType);
        if (value == null) {
            if (targetType.isPrimitive()) {
                throw new IllegalArgumentException("值不能为空");
            }
            return null;
        }
        if (target.isInstance(value)) {
            return value;
        }
        if (target == String.class) {
            return String.valueOf(value);
        }

        String text = value instanceof CharSequence sequence
                ? sequence.toString().trim()
                : null;
        if (target == Boolean.class) {
            if (value instanceof Boolean bool) {
                return bool;
            }
            if (text != null) {
                if (text.equalsIgnoreCase("true") || text.equals("1")
                        || text.equalsIgnoreCase("yes")) {
                    return true;
                }
                if (text.equalsIgnoreCase("false") || text.equals("0")
                        || text.equalsIgnoreCase("no")) {
                    return false;
                }
            }
            throw new IllegalArgumentException("无法转换为布尔值");
        }
        if (target == Character.class) {
            if (text != null && text.length() == 1) {
                return text.charAt(0);
            }
            throw new IllegalArgumentException("需要一个字符");
        }
        if (Number.class.isAssignableFrom(target)) {
            if (text != null && text.isBlank()) {
                throw new IllegalArgumentException("值不能为空");
            }
            try {
                if (target == Integer.class) {
                    return value instanceof Number number
                            ? number.intValue() : Integer.parseInt(text);
                }
                if (target == Long.class) {
                    return value instanceof Number number
                            ? number.longValue() : Long.parseLong(text);
                }
                if (target == Double.class) {
                    return value instanceof Number number
                            ? number.doubleValue() : Double.parseDouble(text);
                }
                if (target == Float.class) {
                    return value instanceof Number number
                            ? number.floatValue() : Float.parseFloat(text);
                }
                if (target == Short.class) {
                    return value instanceof Number number
                            ? number.shortValue() : Short.parseShort(text);
                }
                if (target == Byte.class) {
                    return value instanceof Number number
                            ? number.byteValue() : Byte.parseByte(text);
                }
                if (target == BigDecimal.class) {
                    return value instanceof BigDecimal decimal
                            ? decimal
                            : new BigDecimal(text != null ? text : value.toString());
                }
                if (target == BigInteger.class) {
                    return value instanceof BigInteger integer
                            ? integer
                            : new BigInteger(text != null ? text : value.toString());
                }
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("不是有效数字: " + value, ex);
            }
        }
        if (target.isEnum()) {
            if (text != null) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object enumValue = Enum.valueOf((Class<? extends Enum>) target, text);
                return enumValue;
            }
            throw new IllegalArgumentException("无法转换为枚举: " + target.getSimpleName());
        }
        if (target == LocalDate.class) {
            return value instanceof LocalDate date
                    ? date : LocalDate.parse(requireText(value));
        }
        if (target == LocalDateTime.class) {
            return value instanceof LocalDateTime dateTime
                    ? dateTime : LocalDateTime.parse(requireText(value));
        }
        if (target == LocalTime.class) {
            return value instanceof LocalTime time
                    ? time : LocalTime.parse(requireText(value));
        }
        throw new IllegalArgumentException("无法转换为 " + target.getSimpleName());
    }

    private static String requireText(Object value) {
        if (value instanceof CharSequence sequence && !sequence.toString().isBlank()) {
            return sequence.toString().trim();
        }
        throw new IllegalArgumentException("值不能为空");
    }

    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == int.class) {
            return Integer.class;
        }
        if (type == long.class) {
            return Long.class;
        }
        if (type == double.class) {
            return Double.class;
        }
        if (type == float.class) {
            return Float.class;
        }
        if (type == boolean.class) {
            return Boolean.class;
        }
        if (type == short.class) {
            return Short.class;
        }
        if (type == byte.class) {
            return Byte.class;
        }
        if (type == char.class) {
            return Character.class;
        }
        return type;
    }

    private static Throwable cause(Exception exception) {
        if (exception instanceof InvocationTargetException invocation
                && invocation.getCause() != null) {
            return invocation.getCause();
        }
        return exception;
    }

    private static String messageOf(Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        String message = cause.getMessage();
        return message == null || message.isBlank()
                ? cause.getClass().getSimpleName()
                : message;
    }

    private record Binding(FormField field, PropertyDescriptor descriptor,
                           Method getter, Method setter) {
    }

    private record Update(Binding binding, Object oldValue, Object newValue) {
    }
}
