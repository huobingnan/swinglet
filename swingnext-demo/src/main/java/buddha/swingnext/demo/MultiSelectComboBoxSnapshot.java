package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JMultiSelectComboBox;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * 无头渲染多选 ComboBox 字段区。
 */
public final class MultiSelectComboBoxSnapshot {

    private MultiSelectComboBoxSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            List<MultiSelectComboBoxDemo.User> users = MultiSelectComboBoxDemo.USERS;
            JMultiSelectComboBox<MultiSelectComboBoxDemo.User> combo =
                    SwingNext.multiSelectComboBox(users)
                            .itemText(MultiSelectComboBoxDemo.User::name)
                            .placeholder("选择用户")
                            .searchable(true)
                            .selectedItems(List.of(users.get(0), users.get(1), users.get(4)))
                            .disabledPredicate(MultiSelectComboBoxDemo.User::disabled)
                            .build();

            combo.setSize(360, 34);
            layoutRecursively(combo);
            BufferedImage image = new BufferedImage(360, 34, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                combo.paint(graphics);
            } finally {
                graphics.dispose();
            }
            File output = new File("build/multiselect-field.png");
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

    private static void layoutRecursively(java.awt.Component component) {
        component.doLayout();
        if (component instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }
}
