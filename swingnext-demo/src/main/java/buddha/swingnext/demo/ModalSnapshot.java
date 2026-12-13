package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JModal;

import javax.imageio.ImageIO;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 JModal 表单内容。
 */
public final class ModalSnapshot {

    private ModalSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            ModalDemo.User user = sampleUser();
            JModal<ModalDemo.User> modal = ModalDemo.createModal(null, user);
            JPanel preview = new JPanel(new BorderLayout(0, 12));
            preview.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
            preview.add(SwingNext.label("编辑用户").subtitle().build(), BorderLayout.NORTH);
            preview.add(modal, BorderLayout.CENTER);

            int width = 620;
            int height = 620;
            modal.setPreferredSize(new java.awt.Dimension(width - 40, height - 80));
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

            File output = new File("build/modal.png");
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

    private static ModalDemo.User sampleUser() {
        ModalDemo.User user = new ModalDemo.User();
        user.setId("U-10086");
        user.setName("Alice");
        user.setAge(30);
        user.setRole(ModalDemo.Role.USER);
        user.setActive(true);
        user.setBirthday(java.time.LocalDate.of(1996, 6, 18));
        user.setNotes("负责华东区的客户支持。");
        return user;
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
