package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染后台任务示例面板。
 */
public final class BackgroundTaskSnapshot {

    private BackgroundTaskSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JPanel content = BackgroundTaskDemo.createContent("已加载 12 / 20 项", 60);
            layoutRecursively(content);
            java.awt.Dimension size = content.getPreferredSize();
            content.setSize(size);
            layoutRecursively(content);

            BufferedImage image = new BufferedImage(size.width, size.height,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                java.awt.Color background = javax.swing.UIManager.getColor("Panel.background");
                if (background != null) {
                    graphics.setColor(background);
                    graphics.fillRect(0, 0, size.width, size.height);
                }
                content.paint(graphics);
            } finally {
                graphics.dispose();
            }
            File output = new File("build/background-task.png");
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
