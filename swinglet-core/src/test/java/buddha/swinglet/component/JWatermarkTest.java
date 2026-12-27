package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JWatermarkTest {

    @Test
    void defaultsMatchHouseStyle() {
        JWatermark watermark = new JWatermark();

        assertEquals("", watermark.getText());
        assertEquals(-22, watermark.getRotate());
        assertEquals(WatermarkDensity.NORMAL.gapX(), watermark.getGapX());
        assertEquals(WatermarkDensity.NORMAL.gapY(), watermark.getGapY());
        assertEquals(0.15f, watermark.getOpacity(), 0.0001f);
        assertEquals(14, watermark.getFontSize());
        assertNull(watermark.getColor());
        assertFalse(watermark.isOpaque());
    }

    @Test
    void directionSetsRotateAngle() {
        JWatermark watermark = new JWatermark();

        watermark.setDirection(WatermarkDirection.DIAGONAL);
        assertEquals(-45, watermark.getRotate());

        watermark.setDirection(WatermarkDirection.COUNTER_DIAGONAL);
        assertEquals(45, watermark.getRotate());

        watermark.setDirection(WatermarkDirection.HORIZONTAL);
        assertEquals(0, watermark.getRotate());
    }

    @Test
    void densitySetsGap() {
        JWatermark watermark = new JWatermark();

        watermark.setDensity(WatermarkDensity.DENSE);
        assertEquals(60, watermark.getGapX());
        assertEquals(30, watermark.getGapY());

        watermark.setDensity(WatermarkDensity.SPARSE);
        assertEquals(200, watermark.getGapX());
        assertEquals(100, watermark.getGapY());
    }

    @Test
    void gapNeverGoesNegative() {
        JWatermark watermark = new JWatermark();

        watermark.setGap(-10, -20);

        assertEquals(0, watermark.getGapX());
        assertEquals(0, watermark.getGapY());
    }

    @Test
    void opacityIsClampedToValidRange() {
        JWatermark watermark = new JWatermark();

        watermark.setOpacity(2f);
        assertEquals(1f, watermark.getOpacity(), 0.0001f);

        watermark.setOpacity(-1f);
        assertEquals(0f, watermark.getOpacity(), 0.0001f);
    }

    @Test
    void settersBroadcastPropertyChanges() {
        JWatermark watermark = new JWatermark();
        AtomicReference<String> property = new AtomicReference<>();
        watermark.addPropertyChangeListener(event -> property.set(event.getPropertyName()));

        watermark.setText("内部资料");

        assertEquals("text", property.get());
    }

    @Test
    void rendersTextIntoTheGivenArea() {
        JWatermark watermark = new JWatermark();
        watermark.setText("WATERMARK");

        assertTrue(countOpaque(render(watermark, 400, 200)) > 0, "水印文字应当被绘制");
    }

    @Test
    void blankTextRendersNothing() {
        JWatermark watermark = new JWatermark();
        watermark.setText("   ");

        assertEquals(0, countOpaque(render(watermark, 400, 200)));
    }

    @Test
    void denserWatermarkCoversMorePixels() {
        JWatermark sparse = new JWatermark();
        sparse.setText("WATERMARK");
        sparse.setDensity(WatermarkDensity.SPARSE);

        JWatermark dense = new JWatermark();
        dense.setText("WATERMARK");
        dense.setDensity(WatermarkDensity.DENSE);

        assertTrue(countOpaque(render(dense, 400, 200)) > countOpaque(render(sparse, 400, 200)),
                "更稠密的水印应当绘制更多像素");
    }

    @Test
    void differentRotateProducesDifferentRendering() {
        JWatermark diagonal = new JWatermark();
        diagonal.setText("WATERMARK");
        diagonal.setRotate(-45);

        JWatermark horizontal = new JWatermark();
        horizontal.setText("WATERMARK");
        horizontal.setRotate(0);

        assertNotEquals(countOpaque(render(diagonal, 400, 200)),
                countOpaque(render(horizontal, 400, 200)),
                "不同方向的水印渲染结果应当不同");
    }

    @Test
    void zeroSizedAreaRendersNothing() {
        JWatermark watermark = new JWatermark();
        watermark.setText("WATERMARK");

        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            watermark.render(graphics, 0, 0);
        } finally {
            graphics.dispose();
        }

        assertEquals(0, countOpaque(image));
    }

    @Test
    void watermarkDoesNotTakeMouseHits() {
        JWatermark watermark = new JWatermark();

        assertFalse(watermark.contains(10, 10));
    }

    private static BufferedImage render(JWatermark watermark, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            watermark.render(graphics, width, height);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static int countOpaque(BufferedImage image) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 0) {
                    count++;
                }
            }
        }
        return count;
    }
}
