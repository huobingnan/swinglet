package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JTreeSelect;
import buddha.swingnext.component.TreeSelectNode;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * 无头渲染 JTreeSelect 输入框状态。
 */
public final class TreeSelectSnapshot {

    private TreeSelectSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            List<TreeSelectNode<String>> items = List.of(
                    TreeSelectNode.of("design", "设计")
                            .child(TreeSelectNode.of("ui", "UI 设计"))
                            .child(TreeSelectNode.of("ux", "UX 设计"))
                            .child(TreeSelectNode.of("interaction", "交互设计")),
                    TreeSelectNode.of("dev", "研发")
                            .child(TreeSelectNode.of("frontend", "前端"))
                            .child(TreeSelectNode.of("backend", "后端"))
                            .child(TreeSelectNode.of("qa", "测试")),
                    TreeSelectNode.of("ops", "运维")
                            .child(TreeSelectNode.of("dba", "数据库"))
                            .child(TreeSelectNode.of("sre", "SRE").disabled(true)));

            JTreeSelect<String> single = SwingNext.treeSelect(items)
                    .values(List.of("ux"))
                    .allowClear(true)
                    .build();
            JTreeSelect<String> multiple = SwingNext.treeSelect(items)
                    .values(List.of("ui", "frontend"))
                    .multiple(true)
                    .checkable(true)
                    .placeholder("选择角色")
                    .build();

            JPanel preview = new JPanel(null);
            java.awt.Color background = UIManager.getColor("Panel.background");
            preview.setBackground(background != null ? background : java.awt.Color.WHITE);
            single.setBounds(20, 24, 420, 38);
            multiple.setBounds(20, 92, 420, 42);
            preview.add(single);
            preview.add(multiple);
            preview.setSize(460, 160);
            layoutRecursively(preview);

            BufferedImage image = new BufferedImage(460, 160, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                preview.paint(graphics);
            } finally {
                graphics.dispose();
            }
            File output = new File("build/tree-select.png");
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
