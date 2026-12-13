package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JSteps;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 JSteps。
 */
public final class StepsSnapshot {

    private StepsSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            JSteps steps = SwingNext.steps()
                    .current(1)
                    .item("填写信息", "填写用户基础资料")
                    .item("确认订单", "核对商品、地址和金额")
                    .item("完成", "提交后等待发货")
                    .build();

            JPanel preview = new JPanel(null);
            java.awt.Color background = UIManager.getColor("Panel.background");
            preview.setBackground(background != null ? background : java.awt.Color.WHITE);
            int width = 720;
            int height = 160;
            steps.setBounds(20, 20, width - 40, 120);
            preview.add(steps);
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
            File output = new File("build/steps.png");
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
