package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JPagedTable;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

/**
 * 分页表格示例：表格 + 分页条一体，点击表头可跨页排序。
 */
public final class PaginationDemo {

    private PaginationDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            DefaultTableModel source = new DefaultTableModel(
                    new Object[]{"姓名", "邮箱", "角色", "状态"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            String[] roles = {"设计师", "前端工程师", "后端工程师", "测试工程师", "数据分析师"};
            for (int i = 1; i <= 43; i++) {
                source.addRow(new Object[]{
                        String.format("用户 %02d", i),
                        "user" + i + "@example.com",
                        roles[i % roles.length], i % 4 == 0 ? "停用" : "启用"});
            }

            JPagedTable paged = Swinglet.pagedTable(source)
                    .pageSize(8)
                    .pageSizeOptions(8, 16, 24)
                    .showSizeChanger(true)
                    .showQuickJumper(true)
                    .showTotal(total -> "共 " + total + " 条")
                    .table(table -> table
                            .rowHeight(32)
                            .customize(columns -> {
                                columns.getColumnModel().getColumn(0).setPreferredWidth(110);
                                columns.getColumnModel().getColumn(1).setPreferredWidth(250);
                                columns.getColumnModel().getColumn(2).setPreferredWidth(120);
                                columns.getColumnModel().getColumn(3).setPreferredWidth(70);
                            }))
                    .build();

            JLabel hint = Swinglet.label("点击表头可排序（跨页生效）").caption().build();
            JLabel status = Swinglet.label("共 43 条").caption().build();

            JPanel footer = new JPanel(new BorderLayout());
            footer.setOpaque(false);
            footer.add(hint, BorderLayout.WEST);
            footer.add(status, BorderLayout.EAST);

            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 16, 24));
            content.add(paged, BorderLayout.CENTER);
            content.add(footer, BorderLayout.SOUTH);

            JFrame frame = Swinglet.frame("swinglet · JPagination")
                    .size(900, 560)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
