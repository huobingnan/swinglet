package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSelectableLabel;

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
 * 无头渲染可选中标签示例（第一个可选中标签处于选中态，便于截图展示选区高亮）。
 */
public final class SelectableLabelSnapshot {

    private SelectableLabelSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBackground(UIManager.getColor("Panel.background"));
            content.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
            content.add(SelectableLabelDemo.createContent(), BorderLayout.CENTER);

            int width = 760;
            int height = 620;
            content.setSize(width, height);
            layoutRecursively(content);
            selectFirstLabel(content);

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
            File output = new File("build/selectable-label.png");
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

    private static boolean selectFirstLabel(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JSelectableLabel label) {
                label.selectAll();
                return true;
            }
            if (child instanceof Container container && selectFirstLabel(container)) {
                return true;
            }
        }
        return false;
    }
}
