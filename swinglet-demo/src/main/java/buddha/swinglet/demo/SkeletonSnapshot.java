package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSkeleton;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染骨架面板示例（卡片处于加载态，展示骨架框）。
 */
public final class SkeletonSnapshot {

    private SkeletonSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBackground(UIManager.getColor("Panel.background"));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
            content.add(SkeletonDemo.createContent(true), BorderLayout.CENTER);

            int width = 880;
            int height = 720;
            content.setSize(width, height);
            layoutRecursively(content);

            // 无头环境下组件不会自动挂载，这里手动启动骨架动画，
            // 让截图正好落在微光扫过的高光带上。
            startSkeletonAnimation(content);
            sleep(400);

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
            File output = new File("build/skeleton.png");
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

    private static void startSkeletonAnimation(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JSkeleton skeleton) {
                skeleton.addNotify();
            }
            if (child instanceof Container container) {
                startSkeletonAnimation(container);
            }
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
