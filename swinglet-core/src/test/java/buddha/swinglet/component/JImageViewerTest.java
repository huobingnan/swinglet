package buddha.swinglet.component;

import buddha.swinglet.builder.JImageViewerBuilder;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JImageViewerTest {

    @Test
    void openImageSetsAndPaintsViewer() {
        JImageViewer viewer = new JImageViewerBuilder()
                .thumbnails(false)
                .build();
        try {
            assertInstanceOf(JEventPanel.class, viewer);
            viewer.open(createImage(400, 300));
            assertEquals(400, viewer.getImage().getWidth());
            assertEquals(300, viewer.getImage().getHeight());
            assertTrue(viewer.getZoom() > 0);

            viewer.setSize(800, 600);
            viewer.doLayout();
            BufferedImage rendered = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = rendered.createGraphics();
            try {
                viewer.paint(graphics);
            } finally {
                graphics.dispose();
            }
            assertEquals(800, rendered.getWidth());
        } finally {
            viewer.dispose();
        }
    }

    @Test
    void zoomAndRotationChangeState() {
        JImageViewer viewer = new JImageViewerBuilder().build();
        try {
            viewer.open(createImage(400, 300));
            viewer.actualSize();
            assertEquals(1.0, viewer.getZoom(), 0.0001);
            viewer.zoomIn();
            assertTrue(viewer.getZoom() > 1.0);

            viewer.rotateRight();
            assertEquals(90, viewer.getRotation());
            viewer.resetView();
            assertEquals(0, viewer.getRotation());
        } finally {
            viewer.dispose();
        }
    }

    @Test
    void openFileLoadsAsynchronously() throws Exception {
        Path file = Files.createTempFile("swinglet-viewer", ".png");
        ImageIO.write(createImage(160, 120), "png", file.toFile());
        JImageViewer viewer = new JImageViewerBuilder().build();
        try {
            SwingUtilities.invokeAndWait(() -> viewer.open(file.toFile()));
            long deadline = System.currentTimeMillis() + 5000;
            while (viewer.getImage() == null && System.currentTimeMillis() < deadline) {
                Thread.sleep(20);
            }
            assertNotNull(viewer.getImage());
            assertEquals(160, viewer.getImage().getWidth());
            assertEquals(file.toFile(), viewer.getFile());
        } finally {
            viewer.dispose();
            Files.deleteIfExists(file);
        }
    }

    @Test
    void closeClearsImage() {
        JImageViewer viewer = new JImageViewerBuilder().build();
        try {
            viewer.open(createImage(100, 100));
            assertNotNull(viewer.getImage());
            viewer.close();
            assertNull(viewer.getImage());
        } finally {
            viewer.dispose();
        }
    }

    @Test
    void builderOptionsAreApplied() {
        JImageViewer viewer = new JImageViewerBuilder()
                .toolbar(false)
                .statusBar(false)
                .thumbnails(false)
                .checkerboard(false)
                .fitOnOpen(false)
                .build();
        try {
            viewer.open(createImage(400, 300));
            assertEquals(1.0, viewer.getZoom(), 0.0001);
            assertNull(viewer.getFile());
        } finally {
            viewer.dispose();
        }
    }


    @Test
    void slideshowStartsAndStops() throws Exception {
        Path directory = Files.createTempDirectory("swinglet-slideshow");
        Path first = directory.resolve("one.png");
        Path second = directory.resolve("two.png");
        ImageIO.write(createImage(80, 60), "png", first.toFile());
        ImageIO.write(createImage(90, 70), "png", second.toFile());

        JImageViewer viewer = new JImageViewerBuilder().build();
        try {
            SwingUtilities.invokeAndWait(() -> viewer.open(first.toFile()));
            long deadline = System.currentTimeMillis() + 5000;
            while (viewer.getImage() == null && System.currentTimeMillis() < deadline) {
                Thread.sleep(20);
            }
            viewer.startSlideshow();
            assertTrue(viewer.isSlideshowRunning());
            viewer.stopSlideshow();
            assertFalse(viewer.isSlideshowRunning());
        } finally {
            viewer.dispose();
            Files.deleteIfExists(first);
            Files.deleteIfExists(second);
            Files.deleteIfExists(directory);
        }
    }


    @Test
    void viewerParticipatesInEventBusLifecycle() {
        JImageViewer viewer = new JImageViewerBuilder().build();
        try {
            assertFalse(viewer.isRegistered());
            viewer.addNotify();
            assertTrue(viewer.isRegistered());
            viewer.removeNotify();
            assertFalse(viewer.isRegistered());
        } finally {
            viewer.dispose();
        }
    }

    private static BufferedImage createImage(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setPaint(new java.awt.GradientPaint(0, 0, Color.BLUE, width, height, Color.PINK));
            graphics.fillRect(0, 0, width, height);
        } finally {
            graphics.dispose();
        }
        return image;
    }
}
