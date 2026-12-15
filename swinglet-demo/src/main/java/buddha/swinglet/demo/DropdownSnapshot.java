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
 * 无头渲染 JDropdown 示例内容。
 */
public final class DropdownSnapshot {

    private static final int WIDTH = 920;
    private static final int HEIGHT = 660;

    private DropdownSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JPanel content = DropdownDemo.createContent();
            content.setSize(WIDTH, HEIGHT);
            layoutRecursively(content);

            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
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

            File output = new File("build/dropdown.png");
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            try {
                ImageIO.write(image, "png", output);
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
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
