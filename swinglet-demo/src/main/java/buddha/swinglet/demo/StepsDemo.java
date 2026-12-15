package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSteps;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * JSteps 步骤条示例。
 */
public final class StepsDemo {

    private StepsDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JLabel status = Swinglet.label("第 2 步 / 共 3 步").caption().build();

            JButton previous = Swinglet.button("上一步").build();
            JButton next = Swinglet.button("下一步").primary().build();

            JSteps horizontal = Swinglet.steps()
                    .current(1)
                    .item("填写信息", "填写用户基础资料")
                    .item("确认订单", "核对商品、地址和金额")
                    .item("完成", "提交后等待发货")
                    .clickable(true)
                    .onChange(index -> status.setText("第 " + (index + 1) + " 步 / 共 3 步"))
                    .build();

            JSteps vertical = Swinglet.steps()
                    .current(1)
                    .vertical()
                    .item("创建实例", "选择地域和规格")
                    .item("配置网络", "设置 VPC 与安全组")
                    .item("初始化", "安装依赖并启动服务")
                    .build();

            previous.addActionListener(event -> {
                int current = Math.max(0, horizontal.getCurrent() - 1);
                horizontal.setCurrent(current);
                vertical.setCurrent(current);
                status.setText("第 " + (current + 1) + " 步 / 共 3 步");
            });
            next.addActionListener(event -> {
                int current = Math.min(2, horizontal.getCurrent() + 1);
                horizontal.setCurrent(current);
                vertical.setCurrent(current);
                status.setText("第 " + (current + 1) + " 步 / 共 3 步");
            });

            JPanel actions = Swinglet.hBox(8).add(previous).add(next).build();
            JPanel content = Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]",
                            "[]24[]24[]24[]24[]push[]")
                    .add(horizontal, "growx")
                    .add(Swinglet.label("垂直步骤").subtitle().build(), "growx")
                    .add(vertical, "growx")
                    .add(actions, "alignx left")
                    .add(status, "growx")
                    .build();
            JFrame frame = Swinglet.frame("swinglet · JSteps")
                    .size(860, 560)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
