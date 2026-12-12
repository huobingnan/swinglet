package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * 文本框增强示例：FlatLaf 的前置/后置图标与组件、内边距、清除按钮、数字输入和正则校验。
 */
public final class TextFieldDemo {

    private TextFieldDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> SwingNext.frame("swingnext · TextField")
                .size(620, 480)
                .center()
                .content(createContent())
                .show());
    }

    /**
     * 创建示例内容，供窗口和无头截图复用。
     *
     * @return 内容面板
     */
    public static JPanel createContent() {
        JTextField search = SwingNext.textField("FlatLaf")
                .placeholder("搜索组件、文档…")
                .leadingIcon(icon("icons/search.svg"))
                .trailingComponent(SwingNext.button("搜索").ghost())
                .clearButton(true)
                .build();

        JTextField email = SwingNext.textField()
                .placeholder("you@example.com")
                .leadingIcon(icon("icons/mail.svg"))
                .trailingComponent(SwingNext.label("选填").muted())
                .regex("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+", "邮箱格式不正确")
                .padding(6, 4, 6, 4)
                .build();

        JTextField amount = SwingNext.textField()
                .placeholder("0.00")
                .leadingComponent(SwingNext.label("￥").muted())
                .trailingComponent(SwingNext.label("CNY").muted())
                .horizontalAlignment(JTextField.RIGHT)
                .build();

        JTextField quantity = SwingNext.textField("128")
                .number(false)
                .trailingComponent(SwingNext.label("个").muted())
                .build();

        JTextField phone = SwingNext.textField("1380013")
                .placeholder("11 位手机号")
                .regex("1\\d{10}", "请输入 11 位手机号")
                .clearButton(true)
                .build();

        return SwingNext.panel("fill, insets 24", "[grow,fill]",
                        "[]10[]10[]10[]10[]10[]10[]10[]10[]10[]10[]10[]")
                .add(SwingNext.label("输入框增强").subtitle(), "growx, wrap")
                .add(search, "growx, wrap")
                .add(SwingNext.label("前置图标 + 后置按钮 + 清除按钮").caption(), "growx, wrap")
                .add(email, "growx, wrap")
                .add(SwingNext.label("前置图标 + 后置标签 + 内边距 + 邮箱正则").caption(),
                        "growx, wrap")
                .add(amount, "growx, wrap")
                .add(SwingNext.label("前置组件 + 后置组件").caption(), "growx, wrap")
                .add(SwingNext.label("数字与校验").subtitle(), "growx, wrap")
                .add(quantity, "growx, wrap")
                .add(SwingNext.label("数字输入：只允许整数").caption(), "growx, wrap")
                .add(phone, "growx, wrap")
                .add(SwingNext.label("正则校验：不匹配时 1px 红色边框 + tooltip").caption(),
                        "growx, wrap")
                .build();
    }

    private static FlatSVGIcon icon(String path) {
        return new FlatSVGIcon(path, 16, 16);
    }
}
