package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JDescription;

import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/**
 * 只读描述列表示例。
 */
public final class DescriptionDemo {

    private static final Color ACCENT = new Color(0x2563EB);

    private DescriptionDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            JFrame frame = SwingNext.frame("swingnext · JDescription")
                    .size(820, 660)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    public static JPanel createContent() {
        JLabel running = new JLabel("Running", dot(), JLabel.LEFT);
        running.setIconTextGap(8);
        running.setForeground(ACCENT);

        JDescription description = SwingNext.description()
                .title("订单详情")
                .extra(SwingNext.button("复制").ghost().build())
                .columns(3)
                .item("Product", "Cloud Database")
                .item("Billing Mode", "Prepaid")
                .item("Automatic Renewal", "YES")
                .item("Order time", "2018-04-24 18:00:00")
                .item("Usage Time", "2019-04-24 18:00:00", 2)
                .item("Status", running, 3)
                .item("Negotiated Amount", "$80.00")
                .item("Discount", "$20.00")
                .item("Official Receipts", "$60.00")
                .section("Config Info")
                .item("Region", "cn-hangzhou")
                .item("Instance Type", "mysql.x4.large")
                .item("Storage", "500 GB")
                .build();

        return SwingNext.panel("fill, insets 24", "[grow,fill]", "[]")
                .add(description, "growx, aligny top")
                .build();
    }

    private static Icon dot() {
        return new Icon() {
            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g = (Graphics2D) graphics.create();
                try {
                    g.translate(x, y);
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(ACCENT);
                    g.fill(new Ellipse2D.Double(1, 1, 7, 7));
                } finally {
                    g.dispose();
                }
            }

            @Override
            public int getIconWidth() {
                return 9;
            }

            @Override
            public int getIconHeight() {
                return 9;
            }
        };
    }
}
