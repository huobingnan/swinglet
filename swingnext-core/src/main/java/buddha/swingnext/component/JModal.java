package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
import java.util.Optional;
import java.util.function.Function;

/**
 * Bean 编辑模态框。
 *
 * <p>字段通过属性名绑定到 Bean 的 getter/setter；打开时从 Bean 读取值写入组件，
 * 确认时把组件值转换回属性类型并写回 Bean。关闭后返回 Bean 本身。</p>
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
 * <p>本类自身是 JPanel，便于无头测试和预览；{link #showAndWait()} 才会创建模态
 * JDialog。Bean 应该是可写的 JavaBean（有 getter/setter），record 不支持直接编辑。</p>
 *
 * @param <T> Bean 类型
 */
public final class JModal<T> extends JPanel {

    private static final Color ACCENT = new Color(0x2563EB);
    private static final Color ERROR = new Color(0xDC2626);

    private final T bean;
    private final Map<String, PropertyDescriptor> properties;
    private final List<ModalField> fields = new ArrayList<>();
    private final List<Binding> bindings = new ArrayList<>();
    private final JPanel form;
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
    private Function<T, String> beforeClose;
    private T result;

    public JModal(Window owner, T bean) {
        super(new BorderLayout(0, 12));
        this.owner = owner;
        this.bean = Objects.requireNonNull(bean, "bean");
        this.properties = introspect(bean.getClass());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        setOpaque(false);

        form = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 2", "[110!][grow,fill]", "[]12[]"));
        form.setOpaque(false);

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

    public T getBean() {
        return bean;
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

    /**
     * 在确认关闭前执行的回调。返回 null 或空白表示允许关闭；返回提示文字表示
     * 阻止关闭并显示该错误。取消按钮不触发此回调。
     *
     * <p>回调执行时 Bean 已经写入本次编辑值；如果回调返回错误，本次所有字段写入
     * 会回滚到打开前的值，Modal 保持打开，便于用户修正。</p>
     *
     * @param beforeClose 校验回调
     * @return {@code this}
     */
    public JModal<T> setBeforeClose(Function<T, String> beforeClose) {
        this.beforeClose = beforeClose;
        return this;
    }

    public Function<T, String> getBeforeClose() {
        return beforeClose;
    }

    public int getFieldCount() {
        return fields.size();
    }

    public void addField(ModalField field) {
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
            form.add(field.getComponent(), "span 2, growx");
        } else {
            form.add(label, "aligny top");
            form.add(field.getComponent(), "growx");
        }
        initializeField(binding);
        revalidate();
    }

    /**
     * 从 Bean 重新填充所有字段。
     */
    public void resetFromBean() {
        hideError();
        for (Binding binding : bindings) {
            try {
                writeComponent(binding, readBean(binding));
            } catch (RuntimeException ex) {
                showError(messageOf(ex));
            }
        }
    }

    // ------------------------------------------------------------------
    // 显示
    // ------------------------------------------------------------------

    /**
     * 以模态对话框显示，确认时返回 Bean，取消/关闭时返回 null。
     *
     * <p>应在 EDT 调用。</p>
     *
     * @return 编辑后的 Bean；取消返回 null
     */
    public T showAndWait() {
        result = null;
        resetFromBean();
        JDialog dialog = createDialog();
        dialog.setVisible(true);
        dialog.dispose();
        return result;
    }

    public Optional<T> showAndWaitOptional() {
        return Optional.ofNullable(showAndWait());
    }

    public T getResult() {
        return result;
    }

    String errorTextForTest() {
        return errorLabel.getText();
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
        SwingUtilities.invokeLater(this::focusFirstField);
        return dialog;
    }

    // ------------------------------------------------------------------
    // 确认 / 取消
    // ------------------------------------------------------------------

    void confirm() {
        hideError();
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
                showError("字段「" + binding.field.getLabel() + "」："
                        + messageOf(ex));
                focus(binding);
                return;
            }
        }

        List<Update> applied = new ArrayList<>();
        try {
            for (Update update : updates) {
                writeBean(update.binding, update.newValue);
                applied.add(update);
            }
            if (beforeClose != null) {
                String error = beforeClose.apply(bean);
                if (error != null && !error.isBlank()) {
                    rollback(applied);
                    showError(error);
                    return;
                }
            }
        } catch (RuntimeException ex) {
            rollback(applied);
            showError(messageOf(ex));
            return;
        }

        result = bean;
        closeDialog();
    }

    void cancel() {
        result = null;
        closeDialog();
    }

    private void rollback(List<Update> applied) {
        for (int i = applied.size() - 1; i >= 0; i--) {
            Update update = applied.get(i);
            try {
                writeBean(update.binding, update.oldValue);
            } catch (RuntimeException ignored) {
                // 回滚失败时保留原异常路径的提示
            }
        }
    }

    private void closeDialog() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog dialog) {
            dialog.dispose();
        }
    }

    private void focusFirstField() {
        for (ModalField field : fields) {
            JComponent component = field.getComponent();
            if (component.isShowing() && component.isEnabled() && component.isFocusable()) {
                component.requestFocusInWindow();
                return;
            }
        }
        okButton.requestFocusInWindow();
    }

    private void focus(Binding binding) {
        JComponent component = binding.field.getComponent();
        if (component.isShowing() && component.isFocusable()) {
            component.requestFocusInWindow();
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

    // ------------------------------------------------------------------
    // Bean 绑定
    // ------------------------------------------------------------------

    private Binding resolve(ModalField field) {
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
                // 公共方法不需要 setAccessible；失败时交给 invoke 报错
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
            showError("字段「" + binding.field.getLabel() + "」初始化失败："
                    + messageOf(ex));
        }
    }

    private Object readComponent(Binding binding) {
        ModalField field = binding.field;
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
        ModalField field = binding.field;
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

    private record Binding(ModalField field, PropertyDescriptor descriptor,
                           Method getter, Method setter) {
    }

    private record Update(Binding binding, Object oldValue, Object newValue) {
    }
}
