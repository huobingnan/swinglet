package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * 文本框增强示例：FlatLaf 的前置/后置图标与组件、内边距、清除按钮。
 */
public final class TextFieldDemo {

    private TextFieldDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> SwingNext.frame("swingnext · TextField")
                .size(600, 340)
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
                .trailingComponent(SwingNext.label("必填").muted())
                .padding(6, 4, 6, 4)
                .build();

        JTextField amount = SwingNext.textField()
                .placeholder("0.00")
                .leadingComponent(SwingNext.label("￥").muted())
                .trailingComponent(SwingNext.label("CNY").muted())
                .horizontalAlignment(JTextField.RIGHT)
                .build();

        return SwingNext.panel("fill, insets 24", "[grow,fill]", "[]8[]18[]8[]18[]8[]")
                .add(SwingNext.label("输入框增强").subtitle(), "growx, wrap")
                .add(search, "growx, wrap")
                .add(SwingNext.label("前置图标 + 后置按钮 + 清除按钮").caption(), "growx, wrap")
                .add(email, "growx, wrap")
                .add(SwingNext.label("前置图标 + 后置标签 + 内边距").caption(), "growx, wrap")
                .add(amount, "growx, wrap")
                .build();
    }

    private static FlatSVGIcon icon(String path) {
        return new FlatSVGIcon(path, 16, 16);
    }
}
