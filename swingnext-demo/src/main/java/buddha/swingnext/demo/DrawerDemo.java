package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.DrawerPlacement;
import buddha.swingnext.component.JDrawer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * JDrawer 抽屉示例。
 */
public final class DrawerDemo {

    private DrawerDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            JLabel status = SwingNext.label("选择抽屉方向").caption().build();

            JButton right = SwingNext.button("右侧抽屉").primary().build();
            right.addActionListener(event -> open(status, DrawerPlacement.RIGHT));
            JButton left = SwingNext.button("左侧抽屉").build();
            left.addActionListener(event -> open(status, DrawerPlacement.LEFT));
            JButton top = SwingNext.button("顶部抽屉").build();
            top.addActionListener(event -> open(status, DrawerPlacement.TOP));
            JButton bottom = SwingNext.button("底部抽屉").build();
            bottom.addActionListener(event -> open(status, DrawerPlacement.BOTTOM));

            JPanel actions = SwingNext.hBox(8).add(right).add(left).add(top).add(bottom).build();
            JPanel content = SwingNext.panel("fill, insets 24, wrap 1", "[grow,fill]",
                            "[]16[]push[]")
                    .add(actions, "growx")
                    .add(status, "growx")
                    .build();
            JFrame frame = SwingNext.frame("swingnext · JDrawer")
                    .size(820, 520)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    public static JDrawer createDrawer(DrawerPlacement placement, Runnable onClose) {
        JPanel details = SwingNext.panel("insets 0, fillx, wrap 1", "[grow,fill]",
                        "[]10[]10[]10[]10[]10[]10[]")
                .add(SwingNext.label("Cloud Database").subtitle().build(), "growx")
                .add(SwingNext.label("Product: Cloud Database").build(), "growx")
                .add(SwingNext.label("Billing Mode: Prepaid").build(), "growx")
                .add(SwingNext.label("Automatic Renewal: YES").build(), "growx")
                .add(SwingNext.label("Order time: 2018-04-24 18:00:00").build(), "growx")
                .add(SwingNext.label("Usage Time: 2019-04-24 18:00:00").build(), "growx")
                .add(SwingNext.label("Status: Running").build(), "growx")
                .build();

        JButton close = SwingNext.button("关闭").build();
        JPanel footer = SwingNext.panel("insets 0, fillx", "[grow][]", "[]")
                .add(new JLabel(), "growx")
                .add(close)
                .build();

        JDrawer drawer = SwingNext.drawer(details)
                .title("订单详情")
                .description("从 " + placement.name().toLowerCase() + " 滑入")
                .placement(placement)
                .size(placement == DrawerPlacement.TOP || placement == DrawerPlacement.BOTTOM
                        ? 300 : 380)
                .footer(footer)
                .onClose(onClose)
                .build();
        close.addActionListener(event -> drawer.close());
        return drawer;
    }

    private static void open(JLabel status, DrawerPlacement placement) {
        JFrame frame = (JFrame) javax.swing.SwingUtilities.getWindowAncestor(status);
        JDrawer drawer = createDrawer(placement, () -> status.setText("已关闭"));
        status.setText("已打开：" + placement.name().toLowerCase());
        drawer.open(frame);
    }
}
