package buddha.swingnext.component;

import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.text.DecimalFormat;
import java.time.LocalTime;

/**
 * 时/分/秒选择行。
 */
final class TimePanel extends JPanel {

    private final boolean seconds;
    private final JSpinner hourSpinner;
    private final JSpinner minuteSpinner;
    private final JSpinner secondSpinner;

    TimePanel(boolean seconds) {
        super(new MigLayout("insets 0, alignx center, aligny center, gap 4",
                seconds ? "[]2[]8[]2[]8[]2[]" : "[]2[]8[]2[]", "[]"));
        this.seconds = seconds;
        setOpaque(false);

        hourSpinner = spinner(0, 23);
        minuteSpinner = spinner(0, 59);
        secondSpinner = spinner(0, 59);
        hourSpinner.getAccessibleContext().setAccessibleName("小时");
        minuteSpinner.getAccessibleContext().setAccessibleName("分钟");
        secondSpinner.getAccessibleContext().setAccessibleName("秒钟");

        JLabel hourLabel = label("时");
        hourLabel.setLabelFor(hourSpinner);
        JLabel minuteLabel = label("分");
        minuteLabel.setLabelFor(minuteSpinner);
        add(hourSpinner, "w " + UIScale.scale(58) + "!");
        add(hourLabel);
        add(minuteSpinner, "w " + UIScale.scale(58) + "!");
        add(minuteLabel);
        if (seconds) {
            JLabel secondLabel = label("秒");
            secondLabel.setLabelFor(secondSpinner);
            add(secondSpinner, "w " + UIScale.scale(58) + "!");
            add(secondLabel);
        } else {
            secondSpinner.setVisible(false);
        }
    }

    void setTime(LocalTime time) {
        LocalTime value = time == null ? LocalTime.MIDNIGHT : time;
        hourSpinner.setValue(value.getHour());
        minuteSpinner.setValue(value.getMinute());
        secondSpinner.setValue(seconds ? value.getSecond() : 0);
    }

    LocalTime getTime() {
        int hour = ((Number) hourSpinner.getValue()).intValue();
        int minute = ((Number) minuteSpinner.getValue()).intValue();
        return seconds
                ? LocalTime.of(hour, minute, ((Number) secondSpinner.getValue()).intValue())
                : LocalTime.of(hour, minute);
    }

    void focusHour() {
        hourSpinner.requestFocusInWindow();
    }

    void commitEditors() {
        commit(hourSpinner);
        commit(minuteSpinner);
        commit(secondSpinner);
    }

    private static void commit(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (java.text.ParseException ex) {
            // 非法输入时保留 spinner 当前值
        }
    }

    private static JSpinner spinner(int min, int max) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(min, min, max, 1));
        spinner.setEditor(new JSpinner.NumberEditor(spinner, "00"));
        JSpinner.NumberEditor editor = (JSpinner.NumberEditor) spinner.getEditor();
        DecimalFormat format = editor.getFormat();
        format.applyPattern("00");
        return spinner;
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(javax.swing.UIManager.getColor("Label.disabledForeground"));
        return label;
    }
}
