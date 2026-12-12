package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;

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
        SwingNext.install();
        SwingNext.onEdt(DemoApp::show);
    }

    private static void show() {
        SwingNext.frame("swingnext · M0")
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
        JLabel greeting = SwingNext.label("Hello, swingnext").title().build();
        JLabel hint = SwingNext.label("Builder 构建，返回原生 Swing 组件").muted().build();

        JTextField name = SwingNext.textField()
                .placeholder("输入你的名字")
                .clearButton(true)
                .build();

        JButton greet = SwingNext.button("打招呼")
                .primary()
                .onClick(event -> {
                    String value = name.getText().strip();
                    greeting.setText("你好，" + (value.isEmpty() ? "Swing" : value));
                })
                .build();

        return SwingNext.panel("fill, insets 24", "[grow,fill]", "[]6[]18[]18[]")
                .add(greeting, "growx, wrap")
                .add(hint, "growx, wrap")
                .add(name, "growx, wrap")
                .add(greet, "right, w pref!")
                .build();
    }
}
