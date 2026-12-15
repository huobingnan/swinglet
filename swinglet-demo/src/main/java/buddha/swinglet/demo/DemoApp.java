package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * M0 最小示例：验证 Builder 的写法与原生组件的互操作。
 */
public final class DemoApp {

    private DemoApp() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(DemoApp::show);
    }

    private static void show() {
        Swinglet.frame("swinglet · M0")
                .size(560, 300)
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
        JLabel greeting = Swinglet.label("Hello, swinglet").title().build();
        JLabel hint = Swinglet.label("Builder 构建，返回原生 Swing 组件").muted().build();

        JTextField name = Swinglet.textField()
                .placeholder("输入你的名字")
                .clearButton(true)
                .build();

        JButton greet = Swinglet.button("打招呼")
                .primary()
                .onClick(event -> {
                    String value = name.getText().strip();
                    greeting.setText("你好，" + (value.isEmpty() ? "Swing" : value));
                })
                .build();

        return Swinglet.panel("fill, insets 24", "[grow,fill]", "[]6[]18[]18[]")
                .add(greeting, "growx, wrap")
                .add(hint, "growx, wrap")
                .add(name, "growx, wrap")
                .add(greet, "right, w pref!")
                .build();
    }
}
