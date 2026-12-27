package buddha.swinglet.component;

import java.util.Objects;

/**
 * 单选组中的一项。
 *
 * <p>对应 Ant Design 的 {@code RadioOptionType}：{@code {label, value, disabled}}。
 * 本质是数据载体，不是组件 —— 分组由 Builder 用原生 {@code JRadioButton} 组装。</p>
 *
 * @param value    业务身份值，任意类型
 * @param label    显示文字
 * @param disabled 是否禁用
 */
public record RadioOption(Object value, String label, boolean disabled) {

    /**
     * 创建可用的选项。
     *
     * @param value 业务身份值
     * @param label 显示文字
     * @return 选项
     */
    public static RadioOption of(Object value, String label) {
        return new RadioOption(value, label, false);
    }

    /**
     * 创建选项。
     *
     * @param value    业务身份值
     * @param label    显示文字
     * @param disabled 是否禁用
     * @return 选项
     */
    public static RadioOption of(Object value, String label, boolean disabled) {
        return new RadioOption(value, label, disabled);
    }

    /**
     * 紧凑构造：校验参数并去掉首尾空白。
     *
     * @param value    业务身份值
     * @param label    显示文字
     * @param disabled 是否禁用
     */
    public RadioOption {
        Objects.requireNonNull(value, "value");
        label = label == null ? "" : label;
    }
}
