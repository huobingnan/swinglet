package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JTransfer;
import buddha.swingnext.component.TransferItem;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.List;

/**
 * JTransfer 穿梭框示例。
 */
public final class TransferDemo {

    private TransferDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            JLabel status = SwingNext.label("已选 2 项").caption().build();

            JTransfer<String> transfer = SwingNext.transfer(List.of(
                            TransferItem.of("alice", "Alice")
                                    .description("产品设计师"),
                            TransferItem.of("bob", "Bob")
                                    .description("前端工程师"),
                            TransferItem.of("carol", "Carol")
                                    .description("后端工程师"),
                            TransferItem.of("dave", "Dave")
                                    .description("测试工程师"),
                            TransferItem.of("eve", "Eve")
                                    .description("数据分析师"),
                            TransferItem.of("frank", "Frank")
                                    .description("运维工程师").disabled(true)))
                    .targetKeys(List.of("bob", "carol"))
                    .titles("待选成员", "项目成员")
                    .onChange((source, target) -> status.setText(
                            "待选 " + source.size() + " 项，已选 " + target.size() + " 项"))
                    .build();

            JPanel content = SwingNext.panel("fill, insets 24, wrap 1", "[grow,fill]",
                            "[]16[grow,fill]push[]")
                    .add(transfer, "grow")
                    .add(status, "growx")
                    .build();
            JFrame frame = SwingNext.frame("swingnext · JTransfer")
                    .size(880, 560)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
