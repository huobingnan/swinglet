package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JNotification;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.Duration;

/**
 * 无头渲染 JNotification 卡片。
 */
public final class NotificationSnapshot {

    private NotificationSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            JNotification success = SwingNext.notification("保存成功")
                    .message("用户资料已更新，所有设备会在几分钟内同步。")
                    .success()
                    .timeout(Duration.ofSeconds(4))
                    .build();
            JNotification warning = SwingNext.notification("存储空间不足")
                    .message("当前空间已使用 92%，请及时清理。")
                    .warning()
                    .timeout(Duration.ofSeconds(6))
                    .build();
            JNotification error = SwingNext.notification("保存失败")
                    .message("网络连接异常，请稍后重试。")
                    .error()
                    .timeout(Duration.ofSeconds(8))
                    .action("重试", () -> {
                    })
                    .build();

            JPanel preview = new JPanel(null);
            preview.setBackground(new java.awt.Color(0xF2F2F2));
            int width = 460;
            int height = 440;
            int y = 20;
            for (JNotification notification : new JNotification[]{success, warning, error}) {
                notification.setSize(notification.getPreferredSize());
                notification.setLocation(80, y);
                layoutRecursively(notification);
                preview.add(notification);
                y += notification.getHeight() + 12;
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

            File output = new File("build/notification.png");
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
