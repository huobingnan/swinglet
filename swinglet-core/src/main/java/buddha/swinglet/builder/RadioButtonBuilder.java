package buddha.swinglet.builder;

import buddha.swinglet.component.SelectionValues;

import javax.swing.JRadioButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 单选框的链式 Builder，构建原生 {@link JRadioButton}。
 *
 * <p>遵循「增强优先，必要时才自研」原则：不新建组件类，全部增强通过客户端属性
 * （L1）与监听器注册（L2）挂到原生 {@code JRadioButton} 上。</p>
 *
 * <pre>{@code
 * JRadioButton radio = Swinglet.radioButton("男")
 *         .value("male")
 *         .selected(true)
 *         .onChange(selected -> status.setText("已选: " + selected))
 *         .build();
 * }</pre>
 */
public final class RadioButtonBuilder extends ComponentBuilder<JRadioButton, RadioButtonBuilder> {

    private final String text;
    private Boolean selected;
    private Object value;
    private final List<Consumer<Boolean>> changeHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code Swinglet.radioButton(...)} 创建。
     *
     * @param text 显示文字，可为空
     */
    public RadioButtonBuilder(String text) {
        this.text = text == null ? "" : text;
    }

    /**
     * 初始选中状态。
     *
     * @param selected 是否选中
     * @return {@code this}
     */
    public RadioButtonBuilder selected(boolean selected) {
        this.selected = selected;
        return this;
    }

    /**
     * 初始选中状态，Ant Design 词汇别名。
     *
     * @param checked 是否选中
     * @return {@code this}
     */
    public RadioButtonBuilder checked(boolean checked) {
        return selected(checked);
    }

    /**
     * 业务身份值，分组时按该值匹配。
     *
     * @param value 任意类型的值
     * @return {@code this}
     */
    public RadioButtonBuilder value(Object value) {
        this.value = value;
        return this;
    }

    /**
     * 选中状态变化回调。
     *
     * <p>只在用户交互时触发，程序化设置选中状态不会触发 —— 与 Ant Design 一致。</p>
     *
     * @param handler 参数为新的选中状态
     * @return {@code this}
     */
    public RadioButtonBuilder onChange(Consumer<Boolean> handler) {
        changeHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JRadioButton create() {
        return new JRadioButton(text);
    }

    @Override
    protected void apply(JRadioButton radio) {
        super.apply(radio);

        if (selected != null) {
            radio.setSelected(selected);
        }
        if (value != null) {
            SelectionValues.setValue(radio, value);
        }
        for (Consumer<Boolean> handler : changeHandlers) {
            radio.addActionListener(event -> handler.accept(radio.isSelected()));
        }
    }
}
