package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSwitch;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

/**
 * 表格示例：FlatLaf 默认外观、行高/网格线/圆角选中的实时切换、选中行提示。
 *
 * <p>表格由 {@code Swinglet.table(...)} 构建；切换开关会用新的配置重新构建表格，
 * 直观展示 Builder 的各项开关。</p>
 */
public final class TableDemo {

    private TableDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · Table")
                    .size(900, 560)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    public static JPanel createContent() {
        JLabel status = Swinglet.label("未选中任何行").caption().build();

        JPanel tableHost = new JPanel(new BorderLayout());
        tableHost.setOpaque(false);

        JSwitch compact = Swinglet.switchButton("紧凑行高")
                .hint("行高从 40 切到 28")
                .build();
        JSwitch verticalLines = Swinglet.switchButton("显示竖线")
                .hint("显示列之间的竖向网格线")
                .build();
        JSwitch rounded = Swinglet.switchButton("圆角选中")
                .hint("选中行使用圆角高亮（FlatLaf selectionArc）")
                .selected(true)
                .build();

        Runnable rebuild = () -> {
            tableHost.removeAll();
            tableHost.add(new DemoTablePanel(createTable(compact.isSelected(),
                    verticalLines.isSelected(), rounded.isSelected(), status)),
                    BorderLayout.CENTER);
            tableHost.revalidate();
            tableHost.repaint();
        };
        compact.addChangeConsumer(on -> rebuild.run());
        verticalLines.addChangeConsumer(on -> rebuild.run());
        rounded.addChangeConsumer(on -> rebuild.run());
        rebuild.run();

        JPanel header = Swinglet.hBox(24)
                .add(compact)
                .add(verticalLines)
                .add(rounded)
                .add(status, "push")
                .build();

        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[] 12 [grow,fill]")
                .add(Swinglet.label("员工列表").subtitle().build(), "growx")
                .add(header, "growx")
                .add(tableHost, "growx")
                .build();
    }

    private static JTable createTable(boolean compact, boolean vertical,
                                       boolean rounded, JLabel status) {
        JTable table = Swinglet.table(sampleModel())
                .rowHeight(compact ? 28 : 40)
                .verticalLines(vertical)
                .roundedSelection(rounded)
                .autoCreateRowSorter(true)
                .build();

        table.getSelectionModel().addListSelectionListener(event -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                status.setText("未选中任何行");
                return;
            }
            status.setText("已选中：" + table.getValueAt(row, 0)
                    + " · " + table.getValueAt(row, 1)
                    + " · " + table.getValueAt(row, 2));
        });
        return table;
    }

    private static DefaultTableModel sampleModel() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"姓名", "部门", "城市", "状态"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String[] departments = {"平台研发", "数据中台", "产品设计", "质量保障", "市场运营"};
        String[] cities = {"杭州", "上海", "北京", "深圳", "成都"};
        for (int i = 1; i <= 48; i++) {
            model.addRow(new Object[]{
                    String.format("成员 %02d", i),
                    departments[i % departments.length],
                    cities[i % cities.length],
                    i % 5 == 0 ? "休假" : "在岗"});
        }
        return model;
    }
}
