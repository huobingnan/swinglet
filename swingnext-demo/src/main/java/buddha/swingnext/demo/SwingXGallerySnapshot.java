package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 SwingX 画廊的各个页签。
 */
public final class SwingXGallerySnapshot {

    private static final String[] TAB_NAMES = {"data", "date", "feedback", "container"};

    private SwingXGallerySnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        JPanel content = SwingNext.onEdt(SwingXGallery::createContent);
        SwingNext.onEdt(() -> {
            content.setSize(1000, 720);
            layoutRecursively(content);
            JTabbedPane tabs = findTabs(content);
            for (int i = 0; i < TAB_NAMES.length; i++) {
                if (tabs != null) {
                    tabs.setSelectedIndex(i);
                }
                layoutRecursively(content);
                BufferedImage image = render(content, 1000, 720);
                File output = new File("build/swingx-" + TAB_NAMES[i] + ".png");
                File parent = output.getParentFile();
                if (parent != null) {
                    parent.mkdirs();
                }
                ImageIO.write(image, "png", output);
                System.out.println("Wrote " + output.getAbsolutePath());
            }
            return null;
        });
        System.exit(0);
    }

    private static JTabbedPane findTabs(Component component) {
        if (component instanceof JTabbedPane tabs) {
            return tabs;
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                JTabbedPane found = findTabs(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static BufferedImage render(Component component, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            component.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image;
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
