package buddha.swinglet.component;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link AudioSeekSlider} 绘制回归测试：进度指示器形态与拖动残影。
 */
class AudioSeekSliderTest {

    private static final Color ACCENT = new Color(0x2563EB);
    private static final int WIDTH = 600;
    private static final int HEIGHT = 24;

    @BeforeAll
    static void installLookAndFeel() throws Exception {
        SwingUtilities.invokeAndWait(SnapshotSupport::installLookAndFeel);
    }

    @Test
    void noResidueAfterDragging() throws Exception {
        AudioSeekSlider slider = createSlider(true);

        BufferedImage incremental = render(slider, 75);
        // 模拟拖动：在同一块画布上重绘到新位置
        paint(slider, incremental, 25);
        BufferedImage clean = render(slider, 25);

        assertEquals(0, countDifferences(incremental, clean),
                "拖动后应与干净重绘完全一致，不允许残留旧像素");
    }

    @Test
    void indicatorIsSlimAndStaysInsideWaveformBand() throws Exception {
        AudioSeekSlider slider = createSlider(true);

        BufferedImage image = render(slider, 0);
        Bounds bounds = accentBounds(image);

        assertNotNull(bounds, "value=0 时应绘制指示器");
        assertTrue(bounds.width <= 6,
                "指示器宽度应保持小巧，实际 " + bounds.width + "px");
        assertTrue(bounds.top >= 1 && bounds.bottom() <= HEIGHT - 2,
                "指示器应完全落在波形带内，实际 y=" + bounds.top + ".." + bounds.bottom());
    }

    @Test
    void indicatorFollowsPlaybackPosition() throws Exception {
        AudioSeekSlider slider = createSlider(true);

        int quarter = accentBounds(render(slider, 25)).right();
        int threeQuarter = accentBounds(render(slider, 75)).right();

        assertTrue(Math.abs(quarter - WIDTH * 0.25) <= 8,
                "25% 处指示器应位于 1/4 位置，实际 " + quarter);
        assertTrue(Math.abs(threeQuarter - WIDTH * 0.75) <= 8,
                "75% 处指示器应位于 3/4 位置，实际 " + threeQuarter);
    }

    @Test
    void fallbackTrackIsAlsoFreeOfResidue() throws Exception {
        AudioSeekSlider slider = createSlider(false);

        BufferedImage incremental = render(slider, 75);
        paint(slider, incremental, 25);
        BufferedImage clean = render(slider, 25);

        assertEquals(0, countDifferences(incremental, clean),
                "无波形回落为普通滑轨时同样不允许残留旧像素");
    }

    // ------------------------------------------------------------------
    // 辅助方法
    // ------------------------------------------------------------------

    private static AudioSeekSlider createSlider(boolean waveform) throws Exception {
        AudioSeekSlider[] holder = new AudioSeekSlider[1];
        SwingUtilities.invokeAndWait(() -> {
            AudioSeekSlider slider = new AudioSeekSlider(duration -> { });
            slider.setAccent(ACCENT);
            slider.setDuration(Duration.ofSeconds(28));
            if (waveform) {
                slider.setWaveform(waveform());
            }
            slider.setSize(WIDTH, HEIGHT);
            holder[0] = slider;
        });
        return holder[0];
    }

    private static double[] waveform() {
        double[] wave = new double[320];
        for (int i = 0; i < wave.length; i++) {
            wave[i] = 0.25 + 0.7 * Math.abs(Math.sin(i * 0.11));
        }
        return wave;
    }

    private static BufferedImage render(AudioSeekSlider slider, int percent) throws Exception {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        paint(slider, image, percent);
        return image;
    }

    private static void paint(AudioSeekSlider slider, BufferedImage image, int percent)
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            slider.setValue((int) Math.round(slider.getMaximum() * percent / 100.0));
            Graphics2D g = image.createGraphics();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                slider.paint(g);
            } finally {
                g.dispose();
            }
        });
    }

    private static int countDifferences(BufferedImage left, BufferedImage right) {
        int differences = 0;
        for (int y = 0; y < left.getHeight(); y++) {
            for (int x = 0; x < left.getWidth(); x++) {
                if (left.getRGB(x, y) != right.getRGB(x, y)) {
                    differences++;
                }
            }
        }
        return differences;
    }

    /**
     * 找出与 accent 颜色接近的像素范围（用于定位指示器）。
     */
    private static Bounds accentBounds(BufferedImage image) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                Color color = new Color(image.getRGB(x, y), true);
                if (color.getAlpha() > 200 && isAccent(color)) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        return maxX < 0 ? null : new Bounds(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private static boolean isAccent(Color color) {
        return Math.abs(color.getRed() - ACCENT.getRed()) <= 48
                && Math.abs(color.getGreen() - ACCENT.getGreen()) <= 48
                && Math.abs(color.getBlue() - ACCENT.getBlue()) <= 48;
    }

    private static final class Bounds {
        private final int left;
        private final int top;
        private final int width;
        private final int height;

        private Bounds(int left, int top, int width, int height) {
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
        }

        private int right() {
            return left + width - 1;
        }

        private int bottom() {
            return top + height - 1;
        }
    }
}
