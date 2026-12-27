package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.util.BackgroundTask;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 后台任务与 EDT 回切示例。
 *
 * <p>演示：后台线程执行耗时工作，进度与结果通过回调自动回到 EDT 更新界面；
 * 失败时用 {@code Swinglet.errorDialog(...)} 展示异常。</p>
 */
public final class BackgroundTaskDemo {

    private BackgroundTaskDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · BackgroundTask")
                    .size(680, 460)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    /**
     * 创建示例内容。
     *
     * @return 内容面板
     */
    public static JPanel createContent() {
        return createContent("点击按钮启动后台任务", 0);
    }

    /**
     * 创建示例内容，并预置状态，便于截图。
     *
     * @param initialStatus 初始状态文字
     * @param initialPercent 初始进度百分比
     * @return 内容面板
     */
    public static JPanel createContent(String initialStatus, int initialPercent) {
        JLabel status = Swinglet.label(initialStatus).caption().build();

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setValue(initialPercent);

        JPanel card = Swinglet.panel("fill, insets 20, wrap 1", "[grow,fill]", "[]8[]8[]")
                .add(Swinglet.label("加载进度").subtitle().build(), "growx")
                .add(bar, "growx")
                .add(status, "growx")
                .build();

        AtomicReference<BackgroundTask<String>> current = new AtomicReference<>();

        JButton load = Swinglet.button("加载（带进度）").primary().build();
        load.addActionListener(event -> {
            bar.setValue(0);
            status.setText("加载中…");
            Swinglet.loading().text("Loading").show(card);

            // 结果类型由任务体返回值直接推断，链式回调拿到的是 String
            BackgroundTask<String> task = Swinglet.background(ctx -> {
                int total = 20;
                for (int i = 1; i <= total; i++) {
                    Thread.sleep(150);
                    ctx.progress("已加载 " + i + " / " + total + " 项", i * 100 / total);
                }
                return "共加载 " + total + " 项";
            })
                    .onProgress(progress -> {
                        status.setText(progress.message());
                        if (progress.hasPercent()) {
                            bar.setValue(progress.percent());
                        }
                    })
                    .onSuccess(result -> {
                        status.setText(result);
                        bar.setValue(100);
                    })
                    .onError(error -> status.setText("加载失败：" + error.getMessage()))
                    .onCancel(() -> status.setText("已取消"))
                    .onFinally(() -> Swinglet.loading().close());
            current.set(task);
            task.start();
        });

        JButton fail = Swinglet.button("失败任务").build();
        fail.addActionListener(event -> {
            status.setText("任务执行中…");
            Swinglet.background(() -> {
                Thread.sleep(600);
                throw new IllegalStateException("无法连接到服务：Connection refused");
            })
                    .onError(error -> Swinglet.errorDialog(error)
                            .title("加载失败")
                            .showAndWait())
                    .onFinally(() -> status.setText("失败任务已结束"))
                    .start();
        });

        JButton cancel = Swinglet.button("取消").build();
        cancel.addActionListener(event -> {
            BackgroundTask<String> task = current.get();
            if (task != null && task.cancel()) {
                status.setText("已请求取消…");
            } else {
                status.setText("没有可取消的任务");
            }
        });

        JPanel actions = Swinglet.hBox(8)
                .add(load)
                .add(fail)
                .add(cancel)
                .build();

        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]16[]16[]push[]")
                .add(actions, "growx")
                .add(card, "growx, h 180!")
                .build();
    }
}
