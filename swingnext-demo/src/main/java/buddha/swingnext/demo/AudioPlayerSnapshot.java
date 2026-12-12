package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.AudioPlayerState;
import buddha.swingnext.component.JAudioPlayer;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 无头渲染音频播放器（BAR + COMPACT，均带波形）为 PNG。
 */
public final class AudioPlayerSnapshot {

    private static final int WIDTH = 760;
    private static final int HEIGHT = 262;

    private AudioPlayerSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();
        File audio = AudioDemoAudio.ensureDemoFile();
        JAudioPlayer bar = AudioPlayerDemo.createBarPlayer(audio);
        JAudioPlayer compact = AudioPlayerDemo.createCompactPlayer(audio);

        awaitReady(bar, compact);
        awaitWaveform(bar, compact);
        SwingNext.onEdt(() -> {
            bar.seek(Duration.ofSeconds(12));
            compact.seek(Duration.ofSeconds(12));
            return null;
        });

        JPanel content = SwingNext.onEdt(() -> SwingNext.panel(
                        "fill, insets 16", "[grow,fill]", "[]6[]14[]6[]")
                .add(SwingNext.label("BAR + 波形").caption(), "growx, wrap")
                .add(bar, "growx, wrap")
                .add(SwingNext.label("COMPACT + 波形").caption(), "growx, wrap")
                .add(compact, "w 380!, alignx left, wrap")
                .build());

        SwingNext.onEdt(() -> {
            content.setSize(WIDTH, HEIGHT);
            layoutRecursively(content);

            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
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

            File output = new File("build/audioplayer.png");
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
            bar.dispose();
            compact.dispose();
            return null;
        });
        System.exit(0);
    }

    private static void awaitReady(JAudioPlayer... players) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(6);
        while (System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> {
            });
            boolean ready = true;
            for (JAudioPlayer player : players) {
                ready &= player.getState() == AudioPlayerState.READY;
            }
            if (ready) {
                return;
            }
            Thread.sleep(20);
        }
        throw new IllegalStateException("音频加载失败");
    }

    private static void awaitWaveform(JAudioPlayer... players) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
        while (System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> {
            });
            boolean ready = true;
            for (JAudioPlayer player : players) {
                ready &= !player.isWaveformVisible() || player.isWaveformReady();
            }
            if (ready) {
                return;
            }
            Thread.sleep(20);
        }
        throw new IllegalStateException("波形提取超时");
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
