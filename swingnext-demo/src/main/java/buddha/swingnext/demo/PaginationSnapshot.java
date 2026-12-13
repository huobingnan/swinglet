package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JPagination;
import buddha.swingnext.component.PagedTableModel;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 JTable + JPagination。
 */
public final class PaginationSnapshot {

    private PaginationSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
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
                        "用户 " + i, "user" + i + "@example.com",
                        roles[i % roles.length], i % 4 == 0 ? "停用" : "启用"});
            }

            PagedTableModel paged = new PagedTableModel(source, 8);
            JTable table = new JTable(paged);
            table.setTableHeader(new JTableHeader(table.getColumnModel()) {
                @Override
                public java.awt.Rectangle getVisibleRect() {
                    if (!isShowing() && getWidth() > 0 && getHeight() > 0) {
                        return new java.awt.Rectangle(0, 0, getWidth(), getHeight());
                    }
                    return super.getVisibleRect();
                }
            });
            table.setRowHeight(32);
            table.setFillsViewportHeight(true);
            table.getColumnModel().getColumn(0).setPreferredWidth(110);
            table.getColumnModel().getColumn(1).setPreferredWidth(250);
            table.getColumnModel().getColumn(2).setPreferredWidth(120);
            table.getColumnModel().getColumn(3).setPreferredWidth(70);

            JPagination pagination = SwingNext.pagination(paged)
                    .pageSizeOptions(8, 16, 24)
                    .showSizeChanger(true)
                    .showQuickJumper(true)
                    .showTotal(total -> "共 " + total + " 条")
                    .build();

            JPanel tablePanel = new JPanel(new BorderLayout());
            tablePanel.setOpaque(false);
            JTableHeader header = table.getTableHeader();
            header.setPreferredSize(new java.awt.Dimension(0,
                    Math.max(24, header.getPreferredSize().height)));
            tablePanel.add(header, BorderLayout.NORTH);
            JScrollPane tableScroll = new JScrollPane(table);
            tableScroll.setColumnHeaderView(null);
            tablePanel.add(tableScroll, BorderLayout.CENTER);

            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setBackground(UIManager.getColor("Panel.background"));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 8, 16));
            content.add(tablePanel, BorderLayout.CENTER);
            content.add(pagination, BorderLayout.SOUTH);

            int width = 780;
            int height = 430;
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
