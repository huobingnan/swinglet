package buddha.swingnext.component;

import javax.swing.JComponent;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * JModal 中的一个字段。
 *
 * <p>字段绑定到 Bean 的属性名；组件可以是文本框、开关、下拉框、日期选择器、
 * 只读标签或任意 {@link JComponent}。自定义组件可以通过 {@link #reader} 和
 * {@link #writer} 指定取值/赋值方式。</p>
 */
public final class ModalField {

    private final String property;
    private final String label;
    private final JComponent component;
    private boolean readOnly;
    private Function<JComponent, Object> reader;
    private BiConsumer<JComponent, Object> writer;

    private ModalField(String property, String label, JComponent component) {
        this.property = Objects.requireNonNull(property, "property");
        this.label = label == null ? property : label;
        this.component = Objects.requireNonNull(component, "component");
    }

    public static ModalField of(String property, String label, JComponent component) {
        return new ModalField(property, label, component);
    }

    /**
     * 只读展示字段：打开时从 Bean 读取并写入组件，确认时不回写。
     *
     * @return {@code this}
     */
    public ModalField readOnly() {
        this.readOnly = true;
        return this;
    }

    /**
     * 自定义组件取值逻辑。
     *
     * @param reader 从组件读取值
     * @return {@code this}
     */
    public ModalField reader(Function<JComponent, Object> reader) {
        this.reader = reader;
        return this;
    }

    /**
     * 自定义组件写值逻辑。
     *
     * @param writer 把 Bean 值写入组件
     * @return {@code this}
     */
    public ModalField writer(BiConsumer<JComponent, Object> writer) {
        this.writer = writer;
        return this;
    }

    public String getProperty() {
        return property;
    }

    public String getLabel() {
        return label;
    }

    public JComponent getComponent() {
        return component;
    }

    public boolean isReadOnly() {
        return readOnly;
    }

    public Function<JComponent, Object> getReader() {
        return reader;
    }

    public BiConsumer<JComponent, Object> getWriter() {
        return writer;
    }
}
