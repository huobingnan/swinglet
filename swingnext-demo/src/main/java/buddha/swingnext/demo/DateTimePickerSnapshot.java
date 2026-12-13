package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染日期时间选择器示例。
 */
public final class DateTimePickerSnapshot {

    private DateTimePickerSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        JPanel content = SwingNext.onEdt(DateTimePickerDemo::createContent);
        SwingNext.onEdt(() -> {
            int width = 560;
            int height = 300;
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

            File output = new File("build/datetimepicker.png");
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
