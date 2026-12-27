package buddha.swinglet.component;

import javax.swing.AbstractButton;

/**
 * 选择类组件（复选框 / 单选框）承载业务身份值的工具。
 *
 * <p>Ant Design 的 {@code Checkbox} / {@code Radio} 都有一个 {@code value} 属性，
 * 用来在分组中标识「是哪一项」。Swing 原生没有对应概念，这里借用
 * {@link javax.swing.JComponent#putClientProperty(Object, Object)} 客户端属性
 * 承载 —— 属于「增强优先」原则里的 L1 层级，不需要为此自研组件类。</p>
 */
public final class SelectionValues {

    /**
     * 承载业务身份值的客户端属性键。
     */
    public static final String VALUE_PROPERTY = "swinglet.value";

    private SelectionValues() {
    }

    /**
     * 读取组件携带的业务身份值。
     *
     * @param button 选择类组件
     * @return 业务身份值；未设置时返回 {@code null}
     */
    public static Object valueOf(AbstractButton button) {
        return button == null ? null : button.getClientProperty(VALUE_PROPERTY);
    }

    /**
     * 写入业务身份值。
     *
     * @param button 选择类组件
     * @param value  业务身份值；传 {@code null} 表示清除
     */
    public static void setValue(AbstractButton button, Object value) {
        if (button == null) {
            return;
        }
        // JComponent.putClientProperty 传 null 等价于移除该属性
        button.putClientProperty(VALUE_PROPERTY, value);
    }
}
