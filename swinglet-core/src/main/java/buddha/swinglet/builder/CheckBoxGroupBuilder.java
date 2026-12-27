package buddha.swinglet.builder;

import buddha.swinglet.component.CheckOption;
import buddha.swinglet.component.SelectionValues;
import net.miginfocom.swing.MigLayout;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 复选框组的链式 Builder，构建原生 {@link JPanel}，内含若干 {@link JCheckBox}。
 *
 * <p>对应 Ant Design 的 {@code Checkbox.Group}：用 {@code options} 批量声明，
 * 用 {@code values} 给初值，用 {@code onChange} 接收变化。</p>
 *
 * <p>遵循「增强优先，必要时才自研」原则：分组本身没有 Swing 原生对应物，
 * 但只需用 MigLayout 容器组合原生 {@code JCheckBox}（L3），无需自研组件类。</p>
 *
 * <pre>{@code
 * JPanel group = Swinglet.checkBoxGroup()
 *         .options(List.of(
 *                 CheckOption.of("read", "读取"),
 *                 CheckOption.of("write", "写入").disabled()))
 *         .values(List.of("read"))
 *         .onChange(values -> status.setText(values + " 项"))
 *         .build();
 * }</pre>
 */
public final class CheckBoxGroupBuilder extends ComponentBuilder<JPanel, CheckBoxGroupBuilder> {

    private final List<CheckOption> options = new ArrayList<>();
    private final List<Object> values = new ArrayList<>();
    private Boolean disabled;
    private boolean vertical = true;
    private Consumer<List<Object>> changeHandler;

    /**
     * 通常通过 {@code Swinglet.checkBoxGroup()} 创建。
     */
    public CheckBoxGroupBuilder() {
    }

    /**
     * 声明选项。
     *
     * @param options 选项列表
     * @return {@code this}
     */
    public CheckBoxGroupBuilder options(Collection<CheckOption> options) {
        this.options.clear();
        this.options.addAll(Objects.requireNonNull(options, "options"));
        return this;
    }

    /**
     * 添加一个选项。
     *
     * @param option 选项
     * @return {@code this}
     */
    public CheckBoxGroupBuilder option(CheckOption option) {
        options.add(Objects.requireNonNull(option, "option"));
        return this;
    }

    /**
     * 初始选中的值。
     *
     * @param values 业务身份值列表
     * @return {@code this}
     */
    public CheckBoxGroupBuilder values(Collection<?> values) {
        this.values.clear();
        this.values.addAll(Objects.requireNonNull(values, "values"));
        return this;
    }

    /**
     * 禁用整组。
     *
     * @param disabled 是否禁用
     * @return {@code this}
     */
    public CheckBoxGroupBuilder disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    /**
     * 排列方向。
     *
     * @param vertical 是否竖排
     * @return {@code this}
     */
    public CheckBoxGroupBuilder vertical(boolean vertical) {
        this.vertical = vertical;
        return this;
    }

    /**
     * 选中项变化回调，参数为当前所有选中项的业务身份值。
     *
     * @param handler 回调
     * @return {@code this}
     */
    public CheckBoxGroupBuilder onChange(Consumer<List<Object>> handler) {
        this.changeHandler = Objects.requireNonNull(handler, "handler");
        return this;
    }

    @Override
    protected JPanel create() {
        // MigLayout 默认不换行：竖排需要 wrap 1，横排靠空列约束自然流式排列
        return new JPanel(new MigLayout(
                vertical ? "insets 0, gapy 6, wrap 1" : "insets 0, gapx 16",
                vertical ? "[]" : "", "[]"));
    }

    @Override
    protected void apply(JPanel panel) {
        super.apply(panel);

        List<JCheckBox> boxes = new ArrayList<>();
        for (CheckOption option : options) {
            JCheckBox box = new JCheckBox(option.label());
            box.setEnabled(!option.disabled() && !Boolean.TRUE.equals(disabled));
            SelectionValues.setValue(box, option.value());
            if (values.contains(option.value())) {
                box.setSelected(true);
            }
            boxes.add(box);
            panel.add(box);
        }

        if (changeHandler != null) {
            // 监听注册在初值设置之后，避免构建过程触发回调
            for (JCheckBox box : boxes) {
                box.addActionListener(event -> changeHandler.accept(selectedValues(boxes)));
            }
        }
    }

    private static List<Object> selectedValues(List<JCheckBox> boxes) {
        List<Object> result = new ArrayList<>();
        for (JCheckBox box : boxes) {
            if (box.isSelected()) {
                result.add(SelectionValues.valueOf(box));
            }
        }
        return result;
    }
}
