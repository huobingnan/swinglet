package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JDateTimePicker;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 日期/日期时间/时间选择器示例。
 */
public final class DateTimePickerDemo {

    private DateTimePickerDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(DateTimePickerDemo::show);
    }

    private static void show() {
        Swinglet.frame("swinglet · DateTimePicker")
                .size(620, 340)
                .center()
                .content(createContent())
                .show();
    }

    /**
     * 创建示例内容，供窗口和无头截图复用。
     *
     * @return 内容面板
     */
    public static JPanel createContent() {
        JLabel status = Swinglet.label("选择器值会显示在这里").caption().build();

        JDateTimePicker date = Swinglet.datePicker(LocalDate.of(2026, 12, 13))
                .minDate(LocalDate.of(2020, 1, 1))
                .maxDate(LocalDate.of(2030, 12, 31))
                .onChange(value -> status.setText("日期：" + value))
                .build();

        JDateTimePicker dateTime = Swinglet.dateTimePicker(
                        LocalDateTime.of(2026, 12, 13, 14, 30))
                .seconds(true)
                .onChange(value -> status.setText("日期时间：" + value))
                .build();

        JDateTimePicker time = Swinglet.timePicker(LocalTime.of(9, 15))
                .onChange(value -> status.setText("时间：" + value))
                .build();

        return Swinglet.panel("fill, insets 24", "[right]12[grow,fill]",
                        "[]12[]12[]12[]24[]")
                .add(Swinglet.label("日期").muted(), "aligny center")
                .add(date, "growx, wrap")
                .add(Swinglet.label("日期时间").muted(), "aligny center")
                .add(dateTime, "growx, wrap")
                .add(Swinglet.label("时间").muted(), "aligny center")
                .add(time, "growx, wrap")
                .add(status, "span 2, growx")
                .build();
    }
}
