package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsConfiguration;
import java.awt.Point;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * 日期时间选择器的弹出层。
 */
final class DateTimePickerPopup extends JPopupMenu {

    private final JDateTimePicker picker;
    private final DateTimePickerMode mode;
    private final boolean seconds;
    private final CalendarPanel calendar;
    private final TimePanel timePanel;
    private final JButton todayButton;
    private final JButton clearButton;
    private final JButton cancelButton;
    private final JButton okButton;

    DateTimePickerPopup(JDateTimePicker picker) {
        this.picker = Objects.requireNonNull(picker, "picker");
        this.mode = picker.mode();
        this.seconds = picker.seconds();
        setFocusable(true);
        setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout(0, UIScale.scale(8)));
        root.setBorder(BorderFactory.createEmptyBorder(
                UIScale.scale(10), UIScale.scale(10), UIScale.scale(10), UIScale.scale(10)));
        root.setOpaque(false);

        JPanel body = new JPanel(new BorderLayout(0, UIScale.scale(8)));
        body.setOpaque(false);

        if (mode == DateTimePickerMode.TIME) {
            calendar = null;
            JLabel title = new JLabel("选择时间");
            title.setFont(title.getFont().deriveFont(Font.BOLD));
            body.add(title, BorderLayout.NORTH);
            timePanel = new TimePanel(seconds);
            body.add(timePanel, BorderLayout.CENTER);
        } else {
            calendar = new CalendarPanel(this::onDateSelected);
            calendar.setDateRange(picker.minDate(), picker.maxDate());
            calendar.setAccent(picker.accent());
            body.add(calendar, BorderLayout.CENTER);
            if (mode == DateTimePickerMode.DATE_TIME) {
                timePanel = new TimePanel(seconds);
                JPanel timeRow = new JPanel(new MigLayout(
                        "insets 0, fillx", "[]8[grow,fill]", "[]"));
                timeRow.setOpaque(false);
                timeRow.add(new JLabel("时间"), "aligny center");
                timeRow.add(timePanel, "growx");
                body.add(timeRow, BorderLayout.SOUTH);
            } else {
                timePanel = null;
            }
        }
        root.add(body, BorderLayout.CENTER);

        todayButton = footerButton(mode == DateTimePickerMode.TIME ? "现在" : "今天", false);
        clearButton = footerButton("清除", false);
        cancelButton = footerButton("取消", false);
        okButton = footerButton("确定", true);

        todayButton.addActionListener(event -> chooseNow());
        clearButton.addActionListener(event -> clearValue());
        cancelButton.addActionListener(event -> close(false));
        okButton.addActionListener(event -> confirm());

        JPanel footer = new JPanel(new MigLayout(
                "insets 0, fillx", "[]4[]4[grow]4[]4[]", "[]"));
        footer.setOpaque(false);
        footer.add(todayButton, "w 64!");
        footer.add(clearButton, "w 64!");
        footer.add(new JLabel(""), "growx");
        if (mode != DateTimePickerMode.DATE) {
            footer.add(cancelButton, "w 64!");
            footer.add(okButton, "w 72!");
        }
        root.add(footer, BorderLayout.SOUTH);
        add(root);

        applyAccent(picker.accent());
        int width = mode == DateTimePickerMode.TIME ? 310 : 326;
        int height = switch (mode) {
            case DATE -> 330;
            case DATE_TIME -> 378;
            case TIME -> 165;
        };
        setPopupSize(new Dimension(UIScale.scale(width), UIScale.scale(height)));
    }

    void showFor(JDateTimePicker picker) {
        JTextField editor = picker.getEditor();
        if (!editor.isShowing()) {
            return;
        }
        refreshFromValue();
        Point location = editor.getLocationOnScreen();
        int popupHeight = getPreferredSize().height;
        int y = location.y + editor.getHeight() + UIScale.scale(2);
        GraphicsConfiguration configuration = editor.getGraphicsConfiguration();
        if (configuration != null) {
            Rectangle bounds = configuration.getBounds();
            if (y + popupHeight > bounds.y + bounds.height) {
                y = location.y - popupHeight - UIScale.scale(2);
            }
        }
        show(editor, 0, y - location.y);
        SwingUtilities.invokeLater(() -> {
            if (calendar != null) {
                calendar.focusSelected();
            } else {
                timePanel.focusHour();
            }
        });
    }

    void prepareForSnapshot() {
        refreshFromValue();
    }

    void showMonthViewForSnapshot() {
        if (calendar != null) {
            calendar.showMonthView();
        }
    }

    void showYearViewForSnapshot() {
        if (calendar != null) {
            calendar.showYearView();
        }
    }

    void refreshRange() {
        if (calendar != null) {
            calendar.setDateRange(picker.minDate(), picker.maxDate());
        }
        refreshFooterState();
    }

    void setAccent(Color accent) {
        applyAccent(accent);
        if (calendar != null) {
            calendar.setAccent(accent);
        }
    }

    private void refreshFromValue() {
        refreshFooterState();
        if (calendar != null) {
            calendar.showDayView();
            calendar.setDateRange(picker.minDate(), picker.maxDate());
        }
        if (mode == DateTimePickerMode.DATE) {
            LocalDate date = picker.getDate();
            calendar.setSelectedDate(date != null ? date : LocalDate.now());
        } else if (mode == DateTimePickerMode.DATE_TIME) {
            LocalDateTime value = picker.getDateTime();
            LocalDate date = value != null ? value.toLocalDate() : LocalDate.now();
            LocalTime time = value != null ? value.toLocalTime() : LocalTime.now().withNano(0);
            calendar.setSelectedDate(date);
            timePanel.setTime(time);
        } else {
            LocalTime time = picker.getTime();
            timePanel.setTime(time != null ? time : LocalTime.now().withNano(0));
        }
    }

    private void refreshFooterState() {
        todayButton.setEnabled(mode == DateTimePickerMode.TIME
                || picker.isDateInRange(LocalDate.now()));
        clearButton.setEnabled(picker.getValue() != null);
    }

    private void onDateSelected(LocalDate date) {
        if (!picker.isDateInRange(date)) {
            return;
        }
        if (mode == DateTimePickerMode.DATE) {
            picker.setValueFromPopup(date);
            close(true);
        }
    }

    private void chooseNow() {
        if (mode == DateTimePickerMode.TIME) {
            timePanel.setTime(LocalTime.now().withNano(0));
            return;
        }
        LocalDate today = LocalDate.now();
        if (!picker.isDateInRange(today)) {
            return;
        }
        if (mode == DateTimePickerMode.DATE) {
            picker.setValueFromPopup(today);
            close(true);
        } else {
            calendar.setSelectedDate(today);
        }
    }

    private void clearValue() {
        picker.clear();
        close(true);
    }

    private void confirm() {
        if (timePanel != null) {
            timePanel.commitEditors();
        }
        if (mode == DateTimePickerMode.DATE_TIME) {
            LocalDate date = calendar.getSelectedDate();
            if (date == null) {
                date = LocalDate.now();
            }
            picker.setValueFromPopup(LocalDateTime.of(date, timePanel.getTime()));
        } else if (mode == DateTimePickerMode.TIME) {
            picker.setValueFromPopup(timePanel.getTime());
        }
        close(true);
    }

    private void close(boolean focusEditor) {
        setVisible(false);
        if (focusEditor) {
            SwingUtilities.invokeLater(() -> picker.getEditor().requestFocusInWindow());
        }
    }

    private void applyAccent(Color accent) {
        Color hover = accent.darker();
        okButton.putClientProperty(FlatClientProperties.STYLE,
                "background: " + hex(accent)
                        + "; foreground: #ffffff"
                        + "; hoverBackground: " + hex(hover)
                        + "; pressedBackground: " + hex(hover.darker()));
    }

    private static JButton footerButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFocusable(true);
        if (!primary) {
            button.putClientProperty(
                    FlatClientProperties.BUTTON_TYPE,
                    FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        } else {
            button.putClientProperty(
                    FlatClientProperties.BUTTON_TYPE,
                    FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        }
        return button;
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }
}
