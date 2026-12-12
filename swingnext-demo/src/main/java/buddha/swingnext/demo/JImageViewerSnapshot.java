package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JImageViewer;

import javax.imageio.ImageIO;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * 无头渲染 JImageViewer。
 */
public final class JImageViewerSnapshot {

    private JImageViewerSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        List<File> files = DemoImages.createSamples();
        JImageViewer viewer = SwingNext.onEdt(() -> SwingNext.imageViewer()
                .thumbnails(true)
                .build());
        SwingNext.onEdt(() -> viewer.open(files.get(0)));

        long deadline = System.currentTimeMillis() + 5000;
        while (viewer.getImage() == null && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }
        Thread.sleep(300);

        SwingNext.onEdt(() -> {
            viewer.setSize(1000, 700);
            layoutRecursively(viewer);
            viewer.fitToWindow();
            BufferedImage image = new BufferedImage(1000, 700, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                viewer.paint(graphics);
            } finally {
                graphics.dispose();
            }
            File output = new File("build/jimageviewer.png");
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
            return null;
        });
        viewer.dispose();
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
