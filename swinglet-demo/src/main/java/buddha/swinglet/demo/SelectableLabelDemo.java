package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JDescription;

import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * 可选中标签示例：拖动划选、Ctrl/Cmd+C 复制，描述列表的值同样可选中。
 */
public final class SelectableLabelDemo {

    private SelectableLabelDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> Swinglet.frame("swinglet · SelectableLabel")
                .size(760, 620)
                .center()
                .content(createContent())
                .show());
    }

    /**
     * 创建示例内容，供窗口和无头截图复用。
     *
     * @return 内容面板
     */
    public static JPanel createContent() {
        JLabel status = Swinglet.label("提示：拖动文字即可选中，Ctrl/Cmd+C 复制")
                .caption()
                .build();

        JLabel orderNo = Swinglet.label("HT-2026-00128")
                .selectable(true)
                .onCopy(text -> status.setText("已复制：" + text))
                .build();

        JLabel plain = Swinglet.label("这一行是普通标签，不能选中").build();

        JDescription description = Swinglet.description()
                .title("订单详情")
                .columns(2)
                .item("订单号", "HT-2026-00128")
                .item("客户", "杭州云栖科技有限公司")
                .item("金额", "￥ 128,000.00")
                .item("状态", "已归档")
                .build();

        return Swinglet.panel("fill, insets 24", "[grow,fill]", "[]10[]10[]10[]")
                .add(Swinglet.label("可选中标签").title().build(), "growx, wrap")
                .add(Swinglet.label("标签的文本可以划选并复制，组件仍然是原生 JLabel。")
                        .caption().build(), "growx, wrap")
                .add(Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]6[]6[]")
                        .add(Swinglet.label("订单号").subtitle().build(), "growx, wrap")
                        .add(orderNo, "growx, wrap")
                        .add(plain, "growx, wrap")
                        .build(), "growx, wrap")
                .add(description, "growx, wrap")
                .add(status, "growx, wrap")
                .build();
    }
}
