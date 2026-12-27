package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;

/**
 * 分割面板示例：水平分割（列表 + 详情）、垂直分割（表单 + 表格）。
 *
 * <p>分割面板是原生 {@link JSplitPane}，外观跟随 FlatLaf 的分隔条样式，
 * 支持折叠箭头、resize 权重和分隔位置回调。</p>
 */
public final class SplitPaneDemo {

    private SplitPaneDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · SplitPane")
                    .size(720, 720)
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
        JLabel status = Swinglet.label("拖动分隔条查看位置").caption().build();

        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]12[]12[]12[]")
                .add(Swinglet.label("水平分割").subtitle().build(), "growx, wrap")
                .add(horizontalSplit(status), "growx, h 200!, wrap")
                .add(Swinglet.label("垂直分割").subtitle().build(), "growx, wrap")
                .add(verticalSplit(), "growx, h 280!, wrap")
                .add(status, "growx")
                .build();
    }

    private static JSplitPane horizontalSplit(JLabel status) {
        JPanel list = Swinglet.panel("fill, insets 12, wrap 1", "[grow,fill]", "[]8[]8[]8[]")
                .add(Swinglet.label("待办事项").subtitle().build(), "growx, wrap")
                .add(Swinglet.button("需求评审").build(), "growx, wrap")
                .add(Swinglet.button("接口联调").build(), "growx, wrap")
                .add(Swinglet.button("发布上线").build(), "growx")
                .build();

        JPanel detail = Swinglet.panel("fill, insets 16, wrap 1", "[grow,fill]", "[]8[]8[]")
                .add(Swinglet.label("需求评审").title().build(), "growx, wrap")
                .add(Swinglet.label("整理评审结论，确认下一迭代范围。").build(), "growx, wrap")
                .add(Swinglet.button("标记完成").primary().build(), "right")
                .build();

        return Swinglet.splitPane(list, detail)
                .horizontal()
                .dividerLocation(200)
                .resizeWeight(0.3)
                .oneTouchExpandable(true)
                .onDividerMoved(location -> status.setText("分隔位置: " + location))
                .build();
    }

    private static JSplitPane verticalSplit() {
        JPanel filter = Swinglet.panel("fill, insets 16, wrap 1", "[grow,fill]", "[]8[]8[]")
                .add(Swinglet.label("筛选条件").subtitle().build(), "growx, wrap")
                .add(Swinglet.textField().placeholder("按任务名搜索").build(), "growx, wrap")
                .add(Swinglet.button("查询").build(), "right")
                .build();

        JTable table = Swinglet.table()
                .rows(new Object[][]{
                        {"需求评审", "进行中", "2026-12-27"},
                        {"接口联调", "待开始", "2026-12-28"},
                        {"发布上线", "待开始", "2026-12-30"}},
                        new String[]{"任务", "状态", "计划完成"})
                .rowHeight(32)
                .build();

        JPanel tablePanel = Swinglet.panel("fill, insets 16", "[grow,fill]", "[]")
                .add(table, "grow")
                .build();

        return Swinglet.splitPane(filter, tablePanel)
                .vertical()
                .dividerLocation(130)
                .resizeWeight(0.25)
                .build();
    }
}
