package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JLoading;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.time.Duration;

/**
 * 全局/目标组件 Loading 示例。
 */
public final class LoadingDemo {

    private LoadingDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · JLoading")
                    .size(680, 420)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    public static JPanel createContent() {
        JLabel status = Swinglet.label("选择加载范围").caption().build();

        JPanel card = Swinglet.panel(
                        "fill, insets 20, wrap 1", "[grow,fill]",
                        "[]10[]10[]10[]push[]")
                .background(new Color(0xFFFFFF))
                .border(javax.swing.BorderFactory.createLineBorder(new Color(0xE5E7EB)))
                .add(Swinglet.label("订单详情").subtitle().build(), "growx")
                .add(Swinglet.label("Product: Cloud Database").build(), "growx")
                .add(Swinglet.label("Billing Mode: Prepaid").build(), "growx")
                .add(Swinglet.label("Status: Running").build(), "growx")
                .add(new JLabel(" "), "growx")
                .build();

        JButton targetButton = Swinglet.button("加载目标组件").primary().build();
        targetButton.addActionListener(event -> Swinglet.loading()
                .text("Loading")
                .timeout(Duration.ofSeconds(3))
                .onTimeout(() -> status.setText("目标组件加载超时"))
                .show(card));

        JButton globalButton = Swinglet.button("全局加载").build();
        globalButton.addActionListener(event -> Swinglet.loading()
                .text("Loading")
                .timeout(Duration.ofSeconds(3))
                .onTimeout(() -> status.setText("全局加载超时"))
                .showGlobal());

        JPanel actions = Swinglet.hBox(8).add(targetButton).add(globalButton).build();
        JPanel content = Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]",
                        "[]16[]16[]push[]")
                .add(actions, "growx")
                .add(card, "growx, h 180!")
                .add(status, "growx")
                .build();
        return content;
    }
}
