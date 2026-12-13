package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JPagination;
import buddha.swingnext.component.PagedTableModel;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

/**
 * JPagination + JTable 分页示例。
 */
public final class PaginationDemo {

    private PaginationDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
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
                        "用户 " + i,
                        "user" + i + "@example.com",
                        roles[i % roles.length],
                        i % 4 == 0 ? "停用" : "启用"
                });
            }

            PagedTableModel paged = new PagedTableModel(source, 8);
            JTable table = new JTable(paged);
            table.setRowHeight(34);
            table.setFillsViewportHeight(true);
            table.setAutoCreateRowSorter(false);
            table.getColumnModel().getColumn(0).setPreferredWidth(120);
            table.getColumnModel().getColumn(1).setPreferredWidth(250);
            table.getColumnModel().getColumn(2).setPreferredWidth(120);
            table.getColumnModel().getColumn(3).setPreferredWidth(80);

            JLabel status = SwingNext.label("共 43 条").caption().build();
            JPagination pagination = SwingNext.pagination(paged)
                    .pageSizeOptions(8, 16, 24)
                    .showSizeChanger(true)
                    .showQuickJumper(true)
                    .showTotal(total -> "共 " + total + " 条")
                    .onChange((page, size) -> status.setText(
                            "第 " + page + " 页 · 每页 " + size + " 条"))
                    .build();

            JPanel footer = new JPanel(new BorderLayout());
            footer.add(pagination, BorderLayout.CENTER);
            footer.add(status, BorderLayout.EAST);

            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 16, 24));
            content.add(new JScrollPane(table), BorderLayout.CENTER);
            content.add(footer, BorderLayout.SOUTH);

            JFrame frame = SwingNext.frame("swingnext · JPagination")
                    .size(900, 560)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
