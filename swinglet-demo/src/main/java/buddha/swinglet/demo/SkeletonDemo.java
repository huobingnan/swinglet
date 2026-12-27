package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSkeleton;
import buddha.swinglet.component.SkeletonAvatarShape;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * 骨架面板示例：面板内容刷新时展示默认骨架框，数据到达后恢复原内容。
 *
 * <p>骨架是面板的一个选项：{@code PanelBuilder#skeleton(...)}；保留骨架实例即可在
 * 运行时控制面板的显隐。</p>
 */
public final class SkeletonDemo {

    private SkeletonDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · Skeleton")
                    .size(880, 720)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    /**
     * 创建示例内容，供窗口和无头截图复用。
     *
     * @return 内容面板
     */
    public static JPanel createContent() {
        return createContent(false);
    }

    /**
     * 创建示例内容。
     *
     * @param loading 卡片是否处于加载态（展示骨架框）
     * @return 内容面板
     */
    public static JPanel createContent(boolean loading) {
        JSkeleton skeleton = Swinglet.skeleton().rows(4).build();
        Details details = new Details();

        JPanel card = Swinglet.panel("fill, insets 16", "[grow,fill]", "[]8[]8[]8[]")
                .add(details.panel(), "growx")
                .skeleton(skeleton)
                .loading(loading)
                .build();

        JLabel status = Swinglet.label(loading ? "加载中…" : "待刷新").caption().build();

        JPanel controls = Swinglet.panel("insets 0", "[grow,fill]", "[]")
                .add(Swinglet.button("刷新数据")
                        .primary()
                        .onClick(event -> refresh(skeleton, details, status))
                        .build(), "left, w pref!")
                .add(status, "left, w 120!")
                .build();

        return Swinglet.panel("fill, insets 24", "[grow,fill]", "[]14[]14[]14[]14[]")
                .add(Swinglet.label("骨架面板").title().build(), "growx, wrap")
                .add(Swinglet.label("面板内容需要刷新或等待数据时，展示默认骨架框；内容不会被销毁，回来后原样恢复。")
                        .caption().build(), "growx, wrap")
                .add(card, "growx, h 200!, wrap")
                .add(controls, "growx, wrap")
                .add(variants(), "growx, wrap")
                .build();
    }

    /**
     * 模拟一次异步刷新：先展示骨架框，数据到达后恢复内容。
     *
     * @param skeleton 骨架
     * @param details  内容
     * @param status   状态文案
     */
    private static void refresh(JSkeleton skeleton, Details details, JLabel status) {
        skeleton.showSkeleton();
        status.setText("加载中…");
        Timer timer = new Timer(1200, null);
        timer.addActionListener(event -> {
            timer.stop();
            details.reload();
            status.setText("已刷新");
            skeleton.hideSkeleton();
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * 卡片内容。
     */
    private static final class Details {

        private final JPanel panel;
        private final JLabel customer;
        private final JLabel contract;
        private final JLabel amount;

        private Details() {
            customer = Swinglet.label("杭州云栖科技有限公司").build();
            contract = Swinglet.label("HT-2026-00128").build();
            amount = Swinglet.label("￥ 128,000.00").build();
            panel = Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]6[]6[]6[]")
                    .add(Swinglet.label("客户").subtitle().build(), "growx, wrap")
                    .add(customer, "growx, wrap")
                    .add(Swinglet.label("合同编号").subtitle().build(), "growx, wrap")
                    .add(contract, "growx, wrap")
                    .add(Swinglet.label("金额").subtitle().build(), "growx, wrap")
                    .add(amount, "growx, wrap")
                    .build();
        }

        private JPanel panel() {
            return panel;
        }

        private void reload() {
            contract.setText("HT-2026-" + (int) (Math.random() * 90000 + 10000));
            amount.setText("￥ " + (128000 + (int) (Math.random() * 1000)) + ".00");
        }
    }

    private static JPanel variants() {
        return Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]10[]10[]")
                .add(Swinglet.label("纯文本行：avatar(false).title(false)").caption().build(), "growx, wrap")
                .add(Swinglet.skeleton().rows(3).avatar(false).title(false).build(), "growx, h 80!, wrap")
                .add(Swinglet.label("方形头像：avatarShape(SQUARE)").caption().build(), "growx, wrap")
                .add(Swinglet.skeleton().rows(2).avatarShape(SkeletonAvatarShape.SQUARE).build(), "growx, h 120!, wrap")
                .build();
    }
}
