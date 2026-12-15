package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.DrawerPlacement;
import buddha.swinglet.component.JDrawer;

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
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JLabel status = Swinglet.label("选择抽屉方向").caption().build();

            JButton right = Swinglet.button("右侧抽屉").primary().build();
            right.addActionListener(event -> open(status, DrawerPlacement.RIGHT));
            JButton left = Swinglet.button("左侧抽屉").build();
            left.addActionListener(event -> open(status, DrawerPlacement.LEFT));
            JButton top = Swinglet.button("顶部抽屉").build();
            top.addActionListener(event -> open(status, DrawerPlacement.TOP));
            JButton bottom = Swinglet.button("底部抽屉").build();
            bottom.addActionListener(event -> open(status, DrawerPlacement.BOTTOM));

            JPanel actions = Swinglet.hBox(8).add(right).add(left).add(top).add(bottom).build();
            JPanel content = Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]",
                            "[]16[]push[]")
                    .add(actions, "growx")
                    .add(status, "growx")
                    .build();
            JFrame frame = Swinglet.frame("swinglet · JDrawer")
                    .size(820, 520)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    public static JDrawer createDrawer(DrawerPlacement placement, Runnable onClose) {
        JPanel details = Swinglet.panel("insets 0, fillx, wrap 1", "[grow,fill]",
                        "[]10[]10[]10[]10[]10[]10[]")
                .add(Swinglet.label("Cloud Database").subtitle().build(), "growx")
                .add(Swinglet.label("Product: Cloud Database").build(), "growx")
                .add(Swinglet.label("Billing Mode: Prepaid").build(), "growx")
                .add(Swinglet.label("Automatic Renewal: YES").build(), "growx")
                .add(Swinglet.label("Order time: 2018-04-24 18:00:00").build(), "growx")
                .add(Swinglet.label("Usage Time: 2019-04-24 18:00:00").build(), "growx")
                .add(Swinglet.label("Status: Running").build(), "growx")
                .build();

        JButton close = Swinglet.button("关闭").build();
        JPanel footer = Swinglet.panel("insets 0, fillx", "[grow][]", "[]")
                .add(new JLabel(), "growx")
                .add(close)
                .build();

        JDrawer drawer = Swinglet.drawer(details)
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
