package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JPagedTable;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * 无头渲染分页表格（表格 + 分页条，含跨页排序状态）。
 */
public final class PaginationSnapshot {

    private PaginationSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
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

            // 演示跨页排序：按姓名降序，表头会显示排序箭头
            paged.getTable().getRowSorter().setSortKeys(
                    List.of(new RowSorter.SortKey(0, SortOrder.DESCENDING)));

            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setBackground(UIManager.getColor("Panel.background"));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 8, 16));
            content.add(new DemoTablePanel(paged.getTable()), BorderLayout.CENTER);
            content.add(paged.getPagination(), BorderLayout.SOUTH);

            int width = 780;
            int height = 400;
            content.setSize(width, height);
            layoutRecursively(content);

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                content.paint(graphics);
            } finally {
                graphics.dispose();
            }
            File output = new File("build/pagination.png");
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
            return null;
        });
        System.exit(0);
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }
}
