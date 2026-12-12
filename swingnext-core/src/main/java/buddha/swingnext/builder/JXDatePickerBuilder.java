package buddha.swingnext.builder;

import org.jdesktop.swingx.JXDatePicker;

import javax.swing.JFormattedTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;
import java.util.Date;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * SwingX {@link JXDatePicker} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xDatePicker(...)} 创建。</p>
 */
public final class JXDatePickerBuilder extends ComponentBuilder<JXDatePicker, JXDatePickerBuilder> {

    private Date date;
    private String[] formats;
    private Boolean editable;
    private Consumer<Date> onChange;

    public JXDatePickerBuilder() {
    }

    public JXDatePickerBuilder(Date date) {
        this.date = date;
    }

    public JXDatePickerBuilder date(Date date) {
        this.date = date;
        return this;
    }

    public JXDatePickerBuilder formats(String... formats) {
        this.formats = formats == null ? null : formats.clone();
        return this;
    }

    public JXDatePickerBuilder editable(boolean editable) {
        this.editable = editable;
        return this;
    }

    /**
     * 日期变化监听。
     *
     * @param handler 处理新的日期，可能为 {@code null}
     * @return {@code this}
     */
    public JXDatePickerBuilder onChange(Consumer<Date> handler) {
        this.onChange = Objects.requireNonNull(handler, "handler");
        return this;
    }

    @Override
    protected JXDatePicker create() {
        return new JXDatePicker();
    }

    @Override
    protected void apply(JXDatePicker picker) {
        super.apply(picker);
        if (date != null) {
            picker.setDate(date);
        }
        if (formats != null && formats.length > 0) {
            picker.setFormats(formats);
        }
        if (editable != null) {
            picker.setEditable(editable);
        }
        if (onChange != null) {
            picker.addPropertyChangeListener("date",
                    event -> onChange.accept((Date) event.getNewValue()));
        }
        styleEditor(picker);
    }

    private static void styleEditor(JXDatePicker picker) {
        JFormattedTextField editor = picker.getEditor();
        if (editor == null) {
            return;
        }
        Font font = UIManager.getFont("TextField.font");
        if (font != null) {
            editor.setFont(font);
        }
        Color background = UIManager.getColor("TextField.background");
        if (background != null) {
            editor.setBackground(background);
        }
        Color foreground = UIManager.getColor("TextField.foreground");
        if (foreground != null) {
            editor.setForeground(foreground);
        }
        Border border = UIManager.getBorder("TextField.border");
        if (border != null) {
            editor.setBorder(border);
        }
    }
}
