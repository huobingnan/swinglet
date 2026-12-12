package buddha.swingnext.demo;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 演示用的合成图片，避免引入外部图片版权。
 */
final class DemoImages {

    private static final Color[] COLORS = {
            new Color(0x2563EB), new Color(0xEC4899),
            new Color(0x0F766E), new Color(0x7C3AED)
    };

    private DemoImages() {
    }

    static List<File> createSamples() throws Exception {
        Path directory = Path.of("build", "jimageviewer-samples");
        Files.createDirectories(directory);

        List<File> files = new ArrayList<>();
        for (int i = 0; i < COLORS.length; i++) {
            Path path = directory.resolve("sample-" + (i + 1) + ".png");
            if (!Files.exists(path)) {
                BufferedImage image = createImage(i, 1200 - i * 120, 800 - i * 60);
                ImageIO.write(image, "png", path.toFile());
            }
            files.add(path.toFile());
        }
        return files;
    }

    private static BufferedImage createImage(int index, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color start = COLORS[index % COLORS.length];
            Color end = COLORS[(index + 1) % COLORS.length];
            g.setPaint(new GradientPaint(0, 0, start, width, height, end));
            g.fillRect(0, 0, width, height);

            g.setComposite(AlphaComposite.SrcOver.derive(0.18f));
            g.setColor(Color.WHITE);
            for (int i = 0; i < 8; i++) {
                int size = 120 + i * 70;
                g.fillOval(width - size / 2 - 80 - i * 40, height / 2 - size / 2 + i * 30, size, size);
            }
            g.setComposite(AlphaComposite.SrcOver);

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, Math.max(48, width / 15)));
            g.drawString("Sample " + (index + 1), 80, height / 2);
            g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(22, width / 34)));
            g.drawString("JImageViewer · " + width + " × " + height, 82, height / 2 + 60);
        } finally {
            g.dispose();
        }
        return image;
    }
}
