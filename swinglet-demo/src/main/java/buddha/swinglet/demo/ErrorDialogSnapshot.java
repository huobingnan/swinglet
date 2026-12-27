package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JErrorDialog;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 JErrorDialog（折叠态与展开态）。
 */
public final class ErrorDialogSnapshot {

    private ErrorDialogSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            RuntimeException error = new RuntimeException("保存用户信息失败",
                    new IllegalArgumentException("userId 不能为空"));
            render("build/error-dialog.png", Swinglet.errorDialog(error)
                    .title("保存失败")
                    .context("线程: main")
                    .build());
            render("build/error-dialog-details.png", Swinglet.errorDialog(error)
                    .title("保存失败")
                    .context("线程: main")
                    .detailsVisible(true)
                    .build());
            return null;
        });
        System.exit(0);
    }

    private static void render(String path, JErrorDialog dialog) {
        int width = dialog.getPreferredWidth();
        dialog.setSize(width, 0);
        layoutRecursively(dialog);
        int height = Math.max(dialog.getPreferredSize().height, dialog.getHeight());
        dialog.setSize(width, height);
        layoutRecursively(dialog);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color background = javax.swing.UIManager.getColor("Panel.background");
            if (background != null) {
                graphics.setColor(background);
                graphics.fillRect(0, 0, width, height);
            }
            dialog.paint(graphics);
        } finally {
            graphics.dispose();
        }
        try {
            File output = new File(path);
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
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
