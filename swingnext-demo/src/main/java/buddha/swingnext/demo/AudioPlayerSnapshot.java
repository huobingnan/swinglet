package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.AudioPlayerState;
import buddha.swingnext.component.JAudioPlayer;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 无头渲染音频播放器为 PNG。
 */
public final class AudioPlayerSnapshot {

    private static final int WIDTH = 720;
    private static final int HEIGHT = 96;

    private AudioPlayerSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();
        File audio = AudioDemoAudio.ensureDemoFile();
        JAudioPlayer player = AudioPlayerDemo.createPlayer(audio);
        awaitReady(player);
        SwingNext.onEdt(() -> {
            player.seek(Duration.ofSeconds(12));
            return null;
        });

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UIManager.getColor("Panel.background"));
        content.add(player, BorderLayout.CENTER);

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
            player.dispose();
            return null;
        });
        System.exit(0);
    }

    private static void awaitReady(JAudioPlayer player) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> {
            });
            if (player.getState() == AudioPlayerState.READY) {
                return;
            }
            Thread.sleep(20);
        }
        throw new IllegalStateException("音频加载失败：" + player.getState());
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
