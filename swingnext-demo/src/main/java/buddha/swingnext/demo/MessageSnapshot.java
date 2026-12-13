package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JMessage;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 JMessage 堆叠。
 */
public final class MessageSnapshot {

    private MessageSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            JMessage warning = SwingNext.message("This is a warning message")
                    .warning().durationMillis(0).build();
            JMessage error = SwingNext.message("This is an error message")
                    .error().durationMillis(0).build();
            JMessage success = SwingNext.message("This is a success message")
                    .success().durationMillis(0).build();

            JPanel preview = new JPanel(null);
            preview.setBackground(new java.awt.Color(0xF5F5F5));
            int width = 600;
            int height = 280;
            int y = 16;
            for (JMessage message : new JMessage[]{warning, error, success}) {
                java.awt.Dimension size = message.getPreferredSize();
                message.setBounds((width - size.width) / 2, y, size.width, size.height);
                preview.add(message);
                y += size.height + 8;
            }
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
            File output = new File("build/message.png");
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
