package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JPanel;
import javax.swing.JPasswordField;

/**
 * 密码框增强示例：FlatLaf 的 reveal 按钮、Caps Lock 提示、清除按钮、前置图标和正则校验。
 */
public final class PasswordFieldDemo {

    private PasswordFieldDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> SwingNext.frame("swingnext · PasswordField")
                .size(620, 400)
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
        JPasswordField login = SwingNext.passwordField("swingnext")
                .leadingIcon(icon("icons/lock.svg"))
                .showRevealButton(true)
                .clearButton(true)
                .build();

        JPasswordField pin = SwingNext.passwordField("246810")
                .leadingIcon(icon("icons/lock.svg"))
                .echoChar('●')
                .showCapsLock(true)
                .build();

        JPasswordField weak = SwingNext.passwordField("123")
                .leadingIcon(icon("icons/lock.svg"))
                .showRevealButton(true)
                .regex("(?=.*[A-Za-z])(?=.*\\d).{8,}", "至少 8 位，且包含字母和数字")
                .build();

        return SwingNext.panel("fill, insets 24", "[grow,fill]",
                        "[]10[]10[]10[]10[]10[]10[]")
                .add(SwingNext.label("密码框增强").subtitle(), "growx, wrap")
                .add(login, "growx, wrap")
                .add(SwingNext.label("reveal 按钮 + 清除按钮 + 前置图标").caption(), "growx, wrap")
                .add(pin, "growx, wrap")
                .add(SwingNext.label("自定义回显字符 + Caps Lock 提示").caption(), "growx, wrap")
                .add(weak, "growx, wrap")
                .add(SwingNext.label("正则校验：1px 红色边框 + tooltip").caption(), "growx, wrap")
                .build();
    }

    private static FlatSVGIcon icon(String path) {
        return new FlatSVGIcon(path, 16, 16);
    }
}
