package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 自研日期/日期时间/时间选择器。
 *
 * <p>三种模式共用同一个组件：文本编辑 + 弹出层。日期模式点击日期立即回填并关闭；
 * 日期时间/时间模式在弹出层底部确认。日期弹出层支持点击年份/月份进入年月网格。</p>
 *
 * <p>通常通过 {@code SwingNext.datePicker()} / {@code dateTimePicker()} /
 * {@code timePicker()} 创建。</p>
 */
public final class JDateTimePicker extends JPanel {

    private static final Color DEFAULT_ACCENT = new Color(0x2563EB);
    private static final String ERROR_STYLE =
            "borderColor: $Component.error.focusedBorderColor"
                    + "; focusedBorderColor: $Component.error.focusedBorderColor"
                    + "; focusColor: $Component.error.focusedBorderColor";

    private final DateTimePickerMode mode;
    private final boolean seconds;
    private final JTextField editor;
    private final JButton popupButton;
    private final DateTimePickerPopup popup;

    private Object value;
    private LocalDate minDate;
    private LocalDate maxDate;
    private Color accent = DEFAULT_ACCENT;
    private String placeholder;
    private String baseTooltip;
    private String baseStyle;
    private boolean error;
    private boolean updatingEditor;

    private final List<Consumer<Object>> valueListeners = new CopyOnWriteArrayList<>();

    public JDateTimePicker(DateTimePickerMode mode) {
        this(mode, false);
    }

    public JDateTimePicker(DateTimePickerMode mode, boolean seconds) {
        super(new BorderLayout());
        this.mode = Objects.requireNonNull(mode, "mode");
        if (mode == DateTimePickerMode.DATE && seconds) {
            throw new IllegalArgumentException("DATE 模式不支持秒");
        }
        this.seconds = seconds;
        setOpaque(false);

        editor = new JTextField();
        editor.setFocusable(true);
        editor.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                DateTimeFormats.placeholder(mode, seconds));
        editor.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        editor.getAccessibleContext().setAccessibleName(accessibleName());
        editor.setToolTipText(DateTimeFormats.placeholder(mode, seconds));
        placeholder = DateTimeFormats.placeholder(mode, seconds);

        popupButton = new JButton(mode == DateTimePickerMode.TIME
                ? DateTimePickerIcons.clock(UIScale.scale(16))
                : DateTimePickerIcons.calendar(UIScale.scale(16)));
        popupButton.setFocusable(true);
        popupButton.putClientProperty(
                FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        popupButton.setPreferredSize(new Dimension(UIScale.scale(24), UIScale.scale(24)));
        popupButton.setToolTipText(mode == DateTimePickerMode.TIME ? "打开时间选择" : "打开日期选择");
        popupButton.getAccessibleContext().setAccessibleName(
                mode == DateTimePickerMode.TIME ? "打开时间选择" : "打开日期选择");
        popupButton.addActionListener(event -> togglePopup());
        editor.putClientProperty(
                FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, popupButton);
        editor.putClientProperty(FlatClientProperties.TEXT_FIELD_CLEAR_CALLBACK,
                (Runnable) () -> {
                    editor.setText("");
                    setValueInternal(null, true);
                });

        add(editor, BorderLayout.CENTER);
        setPreferredSize(preferredSizeForMode());
        setMinimumSize(new Dimension(UIScale.scale(110), UIScale.scale(30)));

        installFocusListener();
        installKeyBindings();
        popup = new DateTimePickerPopup(this);

        editor.addActionListener(event -> commitEditorText());
    }

    // ------------------------------------------------------------------
    // 公开 API
    // ------------------------------------------------------------------

    public DateTimePickerMode getMode() {
        return mode;
    }

    public boolean isSecondsEnabled() {
        return seconds;
    }

    public Object getValue() {
        return value;
    }

    /**
     * 设置值。值的类型必须与模式匹配。
     *
     * @param value 值，可为 {@code null}
     */
    public void setValue(Object value) {
        setValueInternal(value, true);
    }

    public LocalDate getDate() {
        return value instanceof LocalDate date ? date : null;
    }

    public void setDate(LocalDate date) {
        requireMode(DateTimePickerMode.DATE);
        setValue(date);
    }

    public LocalDateTime getDateTime() {
        return value instanceof LocalDateTime dateTime ? dateTime : null;
    }

    public void setDateTime(LocalDateTime dateTime) {
        requireMode(DateTimePickerMode.DATE_TIME);
        setValue(dateTime);
    }

    public LocalTime getTime() {
        return value instanceof LocalTime time ? time : null;
    }

    public void setTime(LocalTime time) {
        requireMode(DateTimePickerMode.TIME);
        setValue(time);
    }

    public void clear() {
        setValueInternal(null, true);
    }

    public LocalDate getMinDate() {
        return minDate;
    }

    public void setMinDate(LocalDate minDate) {
        if (minDate != null && maxDate != null && minDate.isAfter(maxDate)) {
            throw new IllegalArgumentException("minDate must not be after maxDate");
        }
        this.minDate = minDate;
        popup.refreshRange();
    }

    public LocalDate getMaxDate() {
        return maxDate;
    }

    public void setMaxDate(LocalDate maxDate) {
        if (maxDate != null && minDate != null && maxDate.isBefore(minDate)) {
            throw new IllegalArgumentException("maxDate must not be before minDate");
        }
        this.maxDate = maxDate;
        popup.refreshRange();
    }

    public JTextField getEditor() {
        return editor;
    }

    public Color getAccent() {
        return accent;
    }

    public void setAccent(Color accent) {
        this.accent = accent != null ? accent : DEFAULT_ACCENT;
        popup.setAccent(this.accent);
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        editor.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, this.placeholder);
    }

    public void addValueListener(Consumer<Object> listener) {
        valueListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeValueListener(Consumer<Object> listener) {
        valueListeners.remove(listener);
    }

    public boolean isPopupVisible() {
        return popup.isVisible();
    }

    public void openPopup() {
        if (isEnabled() && !popup.isVisible()) {
            popup.showFor(this);
        }
    }

    public void closePopup() {
        popup.setVisible(false);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (editor != null) {
            editor.setEnabled(enabled);
            popupButton.setEnabled(enabled);
            if (!enabled && popup != null) {
                popup.setVisible(false);
            }
        }
    }

    // ------------------------------------------------------------------
    // 内部
    // ------------------------------------------------------------------

    void setValueFromPopup(Object value) {
        setValueInternal(value, true);
    }

    boolean isDateInRange(LocalDate date) {
        return (minDate == null || !date.isBefore(minDate))
                && (maxDate == null || !date.isAfter(maxDate));
    }

    private void setValueInternal(Object newValue, boolean notify) {
        Object normalized = normalize(newValue);
        validateValue(normalized);
        this.value = normalized;
        updateEditorText();
        clearError();
        if (notify) {
            for (Consumer<Object> listener : valueListeners) {
                listener.accept(normalized);
            }
        }
    }

    private Object normalize(Object candidate) {
        if (candidate instanceof LocalDateTime dateTime) {
            return seconds ? dateTime.withNano(0) : dateTime.withSecond(0).withNano(0);
        }
        if (candidate instanceof LocalTime time) {
            return seconds ? time.withNano(0) : time.withSecond(0).withNano(0);
        }
        return candidate;
    }

    private void validateValue(Object candidate) {
        if (candidate == null) {
            return;
        }
        boolean typeMatches = switch (mode) {
            case DATE -> candidate instanceof LocalDate;
            case DATE_TIME -> candidate instanceof LocalDateTime;
            case TIME -> candidate instanceof LocalTime;
        };
        if (!typeMatches) {
            throw new IllegalArgumentException("值类型与选择器模式不匹配：" + candidate.getClass());
        }
        if (mode == DateTimePickerMode.TIME) {
            return;
        }
        LocalDate date = switch (mode) {
            case DATE -> (LocalDate) candidate;
            case DATE_TIME -> ((LocalDateTime) candidate).toLocalDate();
            case TIME -> null;
        };
        if (date != null && !isDateInRange(date)) {
            throw new IllegalArgumentException("日期超出允许范围：" + date);
        }
    }

    private void updateEditorText() {
        updatingEditor = true;
        try {
            editor.setText(DateTimeFormats.format(value, mode, seconds));
        } finally {
            updatingEditor = false;
        }
    }

    private void commitEditorText() {
        String text = editor.getText().strip();
        if (text.isEmpty()) {
            if (value != null) {
                setValueInternal(null, true);
            }
            clearError();
            return;
        }
        try {
            Object parsed = DateTimeFormats.parse(text, mode, seconds);
            validateValue(parsed);
            setValueInternal(parsed, true);
        } catch (DateTimeParseException ex) {
            showError("格式不正确，请输入 " + exampleFormat());
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        if (!error) {
            baseStyle = (String) editor.getClientProperty(FlatClientProperties.STYLE);
            baseTooltip = editor.getToolTipText();
        }
        error = true;
        editor.putClientProperty(FlatClientProperties.STYLE, ERROR_STYLE);
        editor.setToolTipText(message);
        editor.getAccessibleContext().setAccessibleDescription(message);
    }

    private void clearError() {
        if (!error) {
            return;
        }
        error = false;
        editor.putClientProperty(FlatClientProperties.STYLE, baseStyle);
        editor.setToolTipText(baseTooltip);
        editor.getAccessibleContext().setAccessibleDescription(null);
    }

    private String exampleFormat() {
        return switch (mode) {
            case DATE -> "yyyy-MM-dd";
            case DATE_TIME -> seconds ? "yyyy-MM-dd HH:mm:ss" : "yyyy-MM-dd HH:mm";
            case TIME -> seconds ? "HH:mm:ss" : "HH:mm";
        };
    }

    private void installFocusListener() {
        editor.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                if (!popup.isVisible() && !event.isTemporary()) {
                    commitEditorText();
                }
            }
        });
    }

    private void installKeyBindings() {
        InputMap inputMap = editor.getInputMap(WHEN_FOCUSED);
        ActionMap actionMap = editor.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "openPicker");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN,
                java.awt.event.InputEvent.ALT_DOWN_MASK), "openPicker");
        actionMap.put("openPicker", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                openPopup();
            }
        });

        InputMap popupMap = getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap popupActions = getActionMap();
        popupMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closePicker");
        popupActions.put("closePicker", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                closePopup();
            }
        });
    }

    private void togglePopup() {
        if (popup.isVisible()) {
            closePopup();
        } else {
            openPopup();
        }
    }

    private void requireMode(DateTimePickerMode expected) {
        if (mode != expected) {
            throw new IllegalStateException("当前选择器模式是 " + mode);
        }
    }

    private String accessibleName() {
        return switch (mode) {
            case DATE -> "日期选择器";
            case DATE_TIME -> "日期时间选择器";
            case TIME -> "时间选择器";
        };
    }

    private Dimension preferredSizeForMode() {
        int width = switch (mode) {
            case DATE -> 180;
            case DATE_TIME -> 235;
            case TIME -> seconds ? 155 : 130;
        };
        return new Dimension(UIScale.scale(width), UIScale.scale(32));
    }

    DateTimePickerMode mode() {
        return mode;
    }

    LocalDate minDate() {
        return minDate;
    }

    LocalDate maxDate() {
        return maxDate;
    }

    Color accent() {
        return accent;
    }

    boolean seconds() {
        return seconds;
    }

    Object value() {
        return value;
    }
}
