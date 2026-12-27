package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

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
 * 无头渲染复选框 / 单选框。
 */
public final class CheckBoxSnapshot {

    private CheckBoxSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBackground(UIManager.getColor("Panel.background"));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
            content.add(CheckBoxDemo.createContent(), BorderLayout.CENTER);

            int width = 560;
            int height = 460;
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
            File output = new File("build/checkbox.png");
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
