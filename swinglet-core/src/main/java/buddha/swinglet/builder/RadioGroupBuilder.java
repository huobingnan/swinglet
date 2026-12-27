package buddha.swinglet.builder;

import buddha.swinglet.component.RadioOption;
import buddha.swinglet.component.SelectionValues;
import net.miginfocom.swing.MigLayout;

import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 单选组的链式 Builder，构建原生 {@link JPanel}，内含若干 {@link JRadioButton}。
 *
 * <p>对应 Ant Design 的 {@code Radio.Group}：用 {@code options} 批量声明，
 * 用 {@code value} 给初值，用 {@code onChange} 接收变化。</p>
 *
 * <p>遵循「增强优先，必要时才自研」原则：单选互斥直接用 Swing 原生的
 * {@link ButtonGroup}（L3），分组容器用 MigLayout 组合原生 {@code JRadioButton}，
 * 无需自研组件类。</p>
 *
 * <pre>{@code
 * JPanel group = Swinglet.radioGroup()
 *         .options(List.of(
 *                 RadioOption.of("male", "男"),
 *                 RadioOption.of("female", "女")))
 *         .value("male")
 *         .onChange(value -> status.setText("已选: " + value))
 *         .build();
 * }</pre>
 */
public final class RadioGroupBuilder extends ComponentBuilder<JPanel, RadioGroupBuilder> {

    private final List<RadioOption> options = new ArrayList<>();
    private Object value;
    private Boolean disabled;
    private boolean vertical = true;
    private Consumer<Object> changeHandler;

    /**
     * 通常通过 {@code Swinglet.radioGroup()} 创建。
     */
    public RadioGroupBuilder() {
    }

    /**
     * 声明选项。
     *
     * @param options 选项列表
     * @return {@code this}
     */
    public RadioGroupBuilder options(Collection<RadioOption> options) {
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
    public RadioGroupBuilder option(RadioOption option) {
        options.add(Objects.requireNonNull(option, "option"));
        return this;
    }

    /**
     * 初始选中的业务身份值，按值匹配而非下标。
     *
     * @param value 业务身份值
     * @return {@code this}
     */
    public RadioGroupBuilder value(Object value) {
        this.value = value;
        return this;
    }

    /**
     * 禁用整组。
     *
     * @param disabled 是否禁用
     * @return {@code this}
     */
    public RadioGroupBuilder disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    /**
     * 排列方向。
     *
     * @param vertical 是否竖排
     * @return {@code this}
     */
    public RadioGroupBuilder vertical(boolean vertical) {
        this.vertical = vertical;
        return this;
    }

    /**
     * 选中项变化回调，参数为当前选中项的业务身份值。
     *
     * @param handler 回调
     * @return {@code this}
     */
    public RadioGroupBuilder onChange(Consumer<Object> handler) {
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

        // Swing 原生互斥机制，不自己实现单选逻辑
        ButtonGroup group = new ButtonGroup();
        List<JRadioButton> radios = new ArrayList<>();

        for (RadioOption option : options) {
            JRadioButton radio = new JRadioButton(option.label());
            radio.setEnabled(!option.disabled() && !Boolean.TRUE.equals(disabled));
            SelectionValues.setValue(radio, option.value());
            if (Objects.equals(value, option.value())) {
                radio.setSelected(true);
            }
            group.add(radio);
            radios.add(radio);
            panel.add(radio);
        }

        if (changeHandler != null) {
            // 监听注册在初值设置之后，避免构建过程触发回调
            for (JRadioButton radio : radios) {
                radio.addActionListener(event -> changeHandler.accept(selectedValue(radios)));
            }
        }
    }

    private static Object selectedValue(List<JRadioButton> radios) {
        for (JRadioButton radio : radios) {
            if (radio.isSelected()) {
                return SelectionValues.valueOf(radio);
            }
        }
        return null;
    }
}
