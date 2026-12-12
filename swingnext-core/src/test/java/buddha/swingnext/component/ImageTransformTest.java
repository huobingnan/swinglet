package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.awt.geom.Point2D;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageTransformTest {

    @Test
    void fitCapsAtActualSizeForSmallImages() {
        ImageTransform transform = new ImageTransform(400, 300);
        transform.setViewSize(800, 600);
        transform.fit();

        assertEquals(1.0, transform.getZoom(), 0.0001);
        assertEquals(0.0, transform.getPanX(), 0.0001);
        assertEquals(0.0, transform.getPanY(), 0.0001);
    }

    @Test
    void fitScalesLargeImageIntoView() {
        ImageTransform transform = new ImageTransform(4000, 3000);
        transform.setViewSize(800, 600);
        transform.fit();

        assertTrue(transform.getZoom() < 0.5);
        assertEquals(0.0, transform.getPanX(), 0.0001);
        assertEquals(0.0, transform.getPanY(), 0.0001);
    }

    @Test
    void zoomAtKeepsCursorPointStable() {
        ImageTransform transform = new ImageTransform(1200, 900);
        transform.setViewSize(800, 600);
        transform.actualSize();

        Point2D before = transform.viewToImage(200, 150);
        transform.zoomAt(1.5, 200, 150);
        Point2D after = transform.viewToImage(200, 150);

        assertEquals(before.getX(), after.getX(), 0.0001);
        assertEquals(before.getY(), after.getY(), 0.0001);
        assertEquals(1.5, transform.getZoom(), 0.0001);
    }

    @Test
    void rotationSwapsDisplayedDimensions() {
        ImageTransform transform = new ImageTransform(400, 300);
        transform.setViewSize(800, 600);
        transform.actualSize();
        transform.rotate(90);

        assertEquals(90, transform.getRotation());
        assertEquals(300, transform.getRotatedWidth(), 0.0001);
        assertEquals(400, transform.getRotatedHeight(), 0.0001);
    }

    @Test
    void panIsClampedToImageBounds() {
        ImageTransform transform = new ImageTransform(400, 300);
        transform.setViewSize(800, 600);
        transform.actualSize();
        transform.zoomAt(4.0, 400, 300);
        transform.panBy(10000, 10000);

        assertTrue(transform.getPanX() <= (400 * 4 - 800) / 2.0 + 0.0001);
        assertTrue(transform.getPanY() <= (300 * 4 - 600) / 2.0 + 0.0001);
    }

    @Test
    void viewResizeRefitsWhenInFitMode() {
        ImageTransform transform = new ImageTransform(4000, 3000);
        transform.setViewSize(800, 600);
        double first = transform.getZoom();
        transform.setViewSize(400, 300);

        assertTrue(transform.getZoom() < first);
        assertTrue(transform.isFitMode());
    }
}
