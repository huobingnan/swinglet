package buddha.swingnext.builder;

import buddha.swingnext.component.DateTimePickerMode;
import buddha.swingnext.component.JDateTimePicker;

import java.awt.Color;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JDateTimePicker} 的链式 Builder。
 *
 * <p>通常通过 {@code SwingNext.datePicker()} / {@code dateTimePicker()} /
 * {@code timePicker()} 创建。</p>
 */
public final class DateTimePickerBuilder
        extends ComponentBuilder<JDateTimePicker, DateTimePickerBuilder> {

    private final DateTimePickerMode mode;
    private boolean seconds;
    private Object value;
    private LocalDate minDate;
    private LocalDate maxDate;
    private String placeholder;
    private Color accent;
    private Boolean editable;
    private final List<Consumer<Object>> valueHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.*Picker()} 创建。
     *
     * @param mode 选择器模式
     */
    public DateTimePickerBuilder(DateTimePickerMode mode) {
        this.mode = Objects.requireNonNull(mode, "mode");
    }

    /**
     * 设置初始日期，仅 DATE 模式可用。
     *
     * @param date 日期
     * @return {@code this}
     */
    public DateTimePickerBuilder date(LocalDate date) {
        requireMode(DateTimePickerMode.DATE);
        this.value = date;
        return this;
    }

    /**
     * 设置初始日期时间，仅 DATE_TIME 模式可用。
     *
     * @param dateTime 日期时间
     * @return {@code this}
     */
    public DateTimePickerBuilder dateTime(LocalDateTime dateTime) {
        requireMode(DateTimePickerMode.DATE_TIME);
        this.value = dateTime;
        return this;
    }

    /**
     * 设置初始时间，仅 TIME 模式可用。
     *
     * @param time 时间
     * @return {@code this}
     */
    public DateTimePickerBuilder time(LocalTime time) {
        requireMode(DateTimePickerMode.TIME);
        this.value = time;
        return this;
    }

    /**
     * 是否显示秒。仅 DATE_TIME / TIME 模式可用。
     *
     * @param seconds 是否显示秒
     * @return {@code this}
     */
    public DateTimePickerBuilder seconds(boolean seconds) {
        if (mode == DateTimePickerMode.DATE && seconds) {
            throw new IllegalStateException("DATE 模式不支持秒");
        }
        this.seconds = seconds;
        return this;
    }

    public DateTimePickerBuilder minDate(LocalDate minDate) {
        this.minDate = minDate;
        return this;
    }

    public DateTimePickerBuilder maxDate(LocalDate maxDate) {
        this.maxDate = maxDate;
        return this;
    }

    public DateTimePickerBuilder placeholder(String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    public DateTimePickerBuilder accent(Color accent) {
        this.accent = accent;
        return this;
    }

    /**
     * 是否允许直接编辑文本。
     *
     * @param editable 是否可编辑
     * @return {@code this}
     */
    public DateTimePickerBuilder editable(boolean editable) {
        this.editable = editable;
        return this;
    }

    /**
     * 监听值变化。
     *
     * @param handler 值处理逻辑，类型与模式一致
     * @return {@code this}
     */
    public DateTimePickerBuilder onChange(Consumer<Object> handler) {
        valueHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JDateTimePicker create() {
        return new JDateTimePicker(mode, seconds);
    }

    @Override
    protected void apply(JDateTimePicker picker) {
        super.apply(picker);
        if (placeholder != null) {
            picker.setPlaceholder(placeholder);
        }
        picker.setMinDate(minDate);
        picker.setMaxDate(maxDate);
        if (accent != null) {
            picker.setAccent(accent);
        }
        if (editable != null) {
            picker.getEditor().setEditable(editable);
        }
        if (value != null) {
            picker.setValue(value);
        }
        valueHandlers.forEach(picker::addValueListener);
    }

    private void requireMode(DateTimePickerMode expected) {
        if (mode != expected) {
            throw new IllegalStateException("当前 Builder 模式是 " + mode);
        }
    }
}
