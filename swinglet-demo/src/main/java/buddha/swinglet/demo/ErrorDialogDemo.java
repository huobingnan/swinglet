package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;

/**
 * JErrorDialog 运行时异常展示示例。
 */
public final class ErrorDialogDemo {

    private ErrorDialogDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JLabel status = Swinglet.label("点击按钮触发不同的异常").caption().build();

            JCheckBox globalHandler = Swinglet.checkBox("安装全局异常处理器")
                    .onChange(selected -> {
                        if (selected) {
                            Swinglet.installErrorHandler();
                        } else {
                            Swinglet.uninstallErrorHandler();
                        }
                        status.setText(selected ? "全局处理器已安装" : "全局处理器已卸载");
                    })
                    .build();

            JButton simple = Swinglet.button("普通异常")
                    .onClick(event -> Swinglet.errorDialog(simpleFailure())
                            .owner(frame())
                            .showAndWait())
                    .build();

            JButton withCause = Swinglet.button("带 cause 的异常")
                    .onClick(event -> Swinglet.errorDialog(nestedFailure())
                            .owner(frame())
                            .title("保存失败")
                            .showAndWait())
                    .build();

            JButton custom = Swinglet.button("自定义摘要")
                    .onClick(event -> Swinglet.errorDialog("无法写入用户信息，请稍后重试",
                                    simpleFailure())
                            .owner(frame())
                            .title("操作未完成")
                            .showAndWait())
                    .build();

            JButton uncaught = Swinglet.button("未捕获异常（全局处理器）")
                    .danger()
                    .onClick(event -> triggerUncaught())
                    .build();

            JFrame frame = Swinglet.frame("swinglet · JErrorDialog")
                    .size(560, 360)
                    .center()
                    .content(Swinglet.panel("fill, insets 24", "[grow,fill]", "[]push[][]10[][]10[][]10[][]10[][]10[]")
                            .add(status, "growx, wrap")
                            .add(simple, "alignx left, w 260!, wrap")
                            .add(withCause, "alignx left, w 260!, wrap")
                            .add(custom, "alignx left, w 260!, wrap")
                            .add(uncaught, "alignx left, w 260!, wrap")
                            .add(globalHandler, "alignx left")
                            .build())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    private static JFrame frame() {
        for (java.awt.Window window : java.awt.Window.getWindows()) {
            if (window instanceof JFrame frame && frame.isShowing()) {
                return frame;
            }
        }
        return null;
    }

    private static RuntimeException simpleFailure() {
        return new IllegalStateException("保存用户信息失败：连接数据库超时");
    }

    private static RuntimeException nestedFailure() {
        return new IllegalStateException("保存用户信息失败",
                new java.sql.SQLException("Connection is not available, request timed out after 30000ms"));
    }

    private static void triggerUncaught() {
        Thread thread = new Thread(() -> {
            throw new IllegalStateException("后台任务中的未捕获异常");
        }, "demo-worker");
        thread.start();
    }
}
