package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.time.Duration;

/**
 * JMessage 轻量消息示例。
 */
public final class MessageDemo {

    private MessageDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            JLabel status = SwingNext.label("点击按钮显示 Message").caption().build();

            JButton success = SwingNext.button("成功消息").primary().build();
            success.addActionListener(event -> SwingNext.message("This is a success message")
                    .success()
                    .duration(Duration.ofSeconds(3))
                    .show());

            JButton warning = SwingNext.button("警告消息").build();
            warning.addActionListener(event -> SwingNext.message("This is a warning message")
                    .warning()
                    .duration(Duration.ofSeconds(3))
                    .show());

            JButton error = SwingNext.button("错误消息").danger().build();
            error.addActionListener(event -> SwingNext.message("This is an error message")
                    .error()
                    .duration(Duration.ofSeconds(4))
                    .show());

            JButton loading = SwingNext.button("加载消息").build();
            loading.addActionListener(event -> SwingNext.message("Loading...")
                    .loading()
                    .duration(Duration.ofSeconds(3))
                    .show());

            JPanel actions = SwingNext.hBox(8)
                    .add(success).add(warning).add(error).add(loading).build();
            JPanel content = SwingNext.panel("fill, insets 24, wrap 1", "[grow,fill]",
                            "[]16[]push[]")
                    .add(actions, "growx")
                    .add(status, "growx")
                    .build();
            JFrame frame = SwingNext.frame("swingnext · JMessage")
                    .size(760, 420)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
