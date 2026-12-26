package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.JTable;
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
 * 无头渲染表格（含表头与选中态）。
 */
public final class TableSnapshot {

    private TableSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JTable table = Swinglet.table(sampleModel())
                    .rowHeight(36)
                    .verticalLines(false)
                    .roundedSelection(true)
                    .autoCreateRowSorter(true)
                    .build();
            table.getColumnModel().getColumn(0).setPreferredWidth(120);
            table.getColumnModel().getColumn(1).setPreferredWidth(140);
            table.getColumnModel().getColumn(2).setPreferredWidth(90);
            table.getColumnModel().getColumn(3).setPreferredWidth(80);
            table.setRowSelectionInterval(2, 2);

            JPanel content = new JPanel(new BorderLayout());
            content.setBackground(UIManager.getColor("Panel.background"));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
            content.add(new DemoTablePanel(table), BorderLayout.CENTER);

            int width = 620;
            int height = 360;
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
            File output = new File("build/table.png");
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
        for (int i = 1; i <= 24; i++) {
            model.addRow(new Object[]{
                    String.format("成员 %02d", i),
                    departments[i % departments.length],
                    cities[i % cities.length],
                    i % 5 == 0 ? "休假" : "在岗"});
        }
        return model;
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
