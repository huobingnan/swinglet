package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.time.Duration;

/**
 * JNotification 通知示例。
 */
public final class NotificationDemo {

    private NotificationDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JLabel status = Swinglet.label("点击按钮显示通知").caption().build();

            JButton success = Swinglet.button("成功通知").primary().build();
            success.addActionListener(event -> Swinglet.notification("保存成功")
                    .message("用户资料已更新")
                    .success()
                    .timeout(Duration.ofSeconds(4))
                    .action("查看", () -> status.setText("查看通知"))
                    .show());

            JButton error = Swinglet.button("错误通知").danger().build();
            error.addActionListener(event -> Swinglet.notification("保存失败")
                    .message("网络连接异常，请稍后重试")
                    .error()
                    .timeout(Duration.ofSeconds(6))
                    .show());

            JButton info = Swinglet.button("普通通知").build();
            info.addActionListener(event -> Swinglet.notification("新版本可用")
                    .message("swinglet 发布了新的更新")
                    .info()
                    .timeout(Duration.ofSeconds(4))
                    .show());

            JPanel actions = Swinglet.hBox(8).add(success).add(error).add(info).build();
            JPanel content = Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]",
                            "[]16[]push[]")
                    .add(actions, "growx")
                    .add(status, "growx")
                    .build();

            JFrame frame = Swinglet.frame("swinglet · JNotification")
                    .size(720, 420)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
