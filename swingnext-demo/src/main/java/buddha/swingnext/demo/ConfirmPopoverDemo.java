package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JConfirmPopover;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 确认 Popover 示例：同步确认、危险操作、异步加载。
 */
public final class ConfirmPopoverDemo {

    private ConfirmPopoverDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(ConfirmPopoverDemo::show);
    }

    private static void show() {
        JLabel status = SwingNext.label("点击按钮查看确认 Popover").caption().build();

        JButton publish = SwingNext.button("发布").primary().build();
        JConfirmPopover publishPopover = SwingNext.confirmPopover()
                .title("发布这篇文章？")
                .message("发布后所有读者都能看到，之后仍可以撤回。")
                .confirmText("发布")
                .onConfirm(() -> status.setText("已发布"))
                .onCancel(() -> status.setText("已取消发布"))
                .build();
        publish.addActionListener(event -> publishPopover.show(publish));

        JButton delete = SwingNext.button("删除").danger().build();
        JConfirmPopover deletePopover = SwingNext.confirmPopover()
                .title("删除这条记录？")
                .message("删除后无法恢复，请确认。")
                .confirmText("删除")
                .danger()
                .onConfirm(() -> status.setText("已删除"))
                .onCancel(() -> status.setText("已取消删除"))
                .build();
        delete.addActionListener(event -> deletePopover.show(delete));

        JButton asyncDelete = SwingNext.button("异步删除").build();
        JConfirmPopover asyncPopover = SwingNext.confirmPopover()
                .title("删除这条记录？")
                .message("操作会在后台执行，完成前请稍候。")
                .confirmText("删除")
                .danger()
                .onConfirmAsync(() -> CompletableFuture.runAsync(() -> {
                    try {
                        TimeUnit.MILLISECONDS.sleep(900);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                }))
                .onCancel(() -> status.setText("已取消异步删除"))
                .build();
        asyncPopover.setOnOpenChange(open -> {
            if (!open) {
                status.setText("异步 Popover 已关闭");
            }
        });
        asyncDelete.addActionListener(event -> asyncPopover.show(asyncDelete));

        JPanel actions = SwingNext.hBox(8)
                .add(publish)
                .add(delete)
                .add(asyncDelete)
                .build();

        JPanel content = SwingNext.panel("fill, insets 24", "[grow,fill]", "[]24[]")
                .add(actions, "growx, wrap")
                .add(status, "growx")
                .build();

        SwingNext.frame("swingnext · ConfirmPopover")
                .size(560, 200)
                .center()
                .content(content)
                .show();
    }
}
