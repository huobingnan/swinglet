package buddha.swinglet.builder;

import buddha.swinglet.component.SelectionValues;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.JCheckBox;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 复选框的链式 Builder，构建原生 {@link JCheckBox}。
 *
 * <p>遵循「增强优先，必要时才自研」原则：不新建组件类，全部增强通过客户端属性
 * （L1）与监听器注册（L2）挂到原生 {@code JCheckBox} 上。</p>
 *
 * <pre>{@code
 * JCheckBox box = Swinglet.checkBox("记住我")
 *         .checked(true)
 *         .indeterminate(false)
 *         .value("remember")
 *         .onChange(checked -> status.setText("已勾选: " + checked))
 *         .build();
 * }</pre>
 */
public final class CheckBoxBuilder extends ComponentBuilder<JCheckBox, CheckBoxBuilder> {

    private final String text;
    private Boolean checked;
    private Boolean indeterminate;
    private Object value;
    private final List<Consumer<Boolean>> changeHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code Swinglet.checkBox(...)} 创建。
     *
     * @param text 显示文字，可为空
     */
    public CheckBoxBuilder(String text) {
        this.text = text == null ? "" : text;
    }

    /**
     * 初始选中状态。
     *
     * @param checked 是否选中
     * @return {@code this}
     */
    public CheckBoxBuilder checked(boolean checked) {
        this.checked = checked;
        return this;
    }

    /**
     * 半选状态（Ant Design 的 {@code indeterminate}）。
     *
     * <p>与选中状态相互独立：半选只影响绘制，不改变 {@code isSelected()}。
     * 通过 FlatLaf 的 {@link FlatClientProperties#SELECTED_STATE} 客户端属性实现，
     * 不需要引入额外的组件类。</p>
     *
     * @param indeterminate 是否半选
     * @return {@code this}
     */
    public CheckBoxBuilder indeterminate(boolean indeterminate) {
        this.indeterminate = indeterminate;
        return this;
    }

    /**
     * 业务身份值，分组时按该值匹配。
     *
     * @param value 任意类型的值
     * @return {@code this}
     */
    public CheckBoxBuilder value(Object value) {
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
    public CheckBoxBuilder onChange(Consumer<Boolean> handler) {
        changeHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JCheckBox create() {
        return new JCheckBox(text);
    }

    @Override
    protected void apply(JCheckBox box) {
        super.apply(box);

        if (checked != null) {
            box.setSelected(checked);
        }
        if (Boolean.TRUE.equals(indeterminate)) {
            box.putClientProperty(FlatClientProperties.SELECTED_STATE,
                    FlatClientProperties.SELECTED_STATE_INDETERMINATE);
        }
        if (value != null) {
            SelectionValues.setValue(box, value);
        }
        for (Consumer<Boolean> handler : changeHandlers) {
            box.addActionListener(event -> handler.accept(box.isSelected()));
        }
    }
}
