package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JTransfer;
import buddha.swingnext.component.TransferItem;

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
 * 无头渲染 JTransfer。
 */
public final class TransferSnapshot {

    private TransferSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            JTransfer<String> transfer = SwingNext.transfer(List.of(
                            TransferItem.of("alice", "Alice").description("产品设计师"),
                            TransferItem.of("bob", "Bob").description("前端工程师"),
                            TransferItem.of("carol", "Carol").description("后端工程师"),
                            TransferItem.of("dave", "Dave").description("测试工程师"),
                            TransferItem.of("eve", "Eve").description("数据分析师")))
                    .targetKeys(List.of("bob", "carol"))
                    .titles("待选成员", "项目成员")
                    .build();

            JPanel preview = new JPanel(null);
            java.awt.Color background = UIManager.getColor("Panel.background");
            preview.setBackground(background != null ? background : java.awt.Color.WHITE);
            int width = 820;
            int height = 460;
            transfer.setBounds(20, 20, width - 40, height - 40);
            preview.add(transfer);
            preview.setSize(width, height);
            layoutRecursively(preview);

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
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
            File output = new File("build/transfer.png");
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
