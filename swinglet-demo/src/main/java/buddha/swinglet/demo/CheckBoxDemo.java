package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.CheckOption;
import buddha.swinglet.component.RadioOption;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.List;

/**
 * 复选框 / 单选框示例：三态复选框、复选框组、单选组、禁用态。
 *
 * <p>所有组件都是原生 Swing（{@code JCheckBox} / {@code JRadioButton}），
 * 增强逻辑由 Builder 在构造时注册。</p>
 */
public final class CheckBoxDemo {

    private CheckBoxDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · CheckBox / RadioButton")
                    .size(640, 520)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    public static JPanel createContent() {
        JLabel status = Swinglet.label("点击任意选项查看状态变化").caption().build();

        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]16[]16[]16[]16[]")
                .add(Swinglet.label("单个复选框").subtitle().build(), "growx, wrap")
                .add(singleCheckBoxes(status), "growx, wrap")
                .add(Swinglet.label("复选框组").subtitle().build(), "growx, wrap")
                .add(checkBoxGroup(status), "growx, wrap")
                .add(Swinglet.label("单选组").subtitle().build(), "growx, wrap")
                .add(radioGroup(status), "growx, wrap")
                .add(status, "growx")
                .build();
    }

    private static JPanel singleCheckBoxes(JLabel status) {
        JPanel panel = Swinglet.panel("fill, insets 0, wrap 1", "[grow,fill]", "[]8[]8[]")
                .add(Swinglet.checkBox("记住我")
                        .checked(true)
                        .onChange(checked -> status.setText("记住我: " + checked))
                        .build(), "growx, wrap")
                .add(Swinglet.checkBox("半选状态")
                        .indeterminate(true)
                        .onChange(checked -> status.setText("半选状态: " + checked))
                        .build(), "growx, wrap")
                .add(Swinglet.checkBox("禁用选项")
                        .enabled(false)
                        .build(), "growx")
                .build();
        return panel;
    }

    private static JPanel checkBoxGroup(JLabel status) {
        return Swinglet.panel("fill, insets 0", "[grow,fill]", "[]")
                .add(Swinglet.checkBoxGroup()
                        .options(List.of(
                                CheckOption.of("read", "读取"),
                                CheckOption.of("write", "写入"),
                                CheckOption.of("delete", "删除", true)))
                        .values(List.of("read"))
                        .onChange(values -> status.setText("已选权限: " + values))
                        .build(), "growx")
                .build();
    }

    private static JPanel radioGroup(JLabel status) {
        return Swinglet.panel("fill, insets 0", "[grow,fill]", "[]")
                .add(Swinglet.radioGroup()
                        .options(List.of(
                                RadioOption.of("male", "男"),
                                RadioOption.of("female", "女"),
                                RadioOption.of("other", "其他", true)))
                        .value("male")
                        .onChange(value -> status.setText("已选性别: " + value))
                        .build(), "growx")
                .build();
    }
}
