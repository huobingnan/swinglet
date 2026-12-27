package buddha.swinglet.builder;

import buddha.swinglet.component.JWatermark;
import buddha.swinglet.component.WatermarkDensity;
import buddha.swinglet.component.WatermarkDirection;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WatermarkBuilderTest {

    @Test
    void buildsWatermarkWithConfiguredValues() {
        JWatermark watermark = new WatermarkBuilder()
                .text("内部资料")
                .rotate(30)
                .gap(40, 20)
                .color(Color.RED)
                .opacity(0.3f)
                .fontSize(20)
                .build();

        assertEquals("内部资料", watermark.getText());
        assertEquals(30, watermark.getRotate());
        assertEquals(40, watermark.getGapX());
        assertEquals(20, watermark.getGapY());
        assertEquals(Color.RED, watermark.getColor());
        assertEquals(0.3f, watermark.getOpacity(), 0.0001f);
        assertEquals(20, watermark.getFontSize());
    }

    @Test
    void directionAndDensityAreShorthands() {
        JWatermark watermark = new WatermarkBuilder()
                .direction(WatermarkDirection.COUNTER_DIAGONAL)
                .density(WatermarkDensity.DENSE)
                .build();

        assertEquals(45, watermark.getRotate());
        assertEquals(60, watermark.getGapX());
        assertEquals(30, watermark.getGapY());
    }

    @Test
    void lastSettingWins() {
        JWatermark gap = new WatermarkBuilder()
                .density(WatermarkDensity.DENSE)
                .gap(10, 12)
                .build();
        assertEquals(10, gap.getGapX());
        assertEquals(12, gap.getGapY());

        JWatermark angle = new WatermarkBuilder()
                .rotate(10)
                .direction(WatermarkDirection.HORIZONTAL)
                .build();
        assertEquals(0, angle.getRotate());
    }

    @Test
    void fontAndFontSizeCombine() {
        Font font = new Font(Font.MONOSPACED, Font.BOLD, 11);

        JWatermark watermark = new WatermarkBuilder()
                .font(font)
                .fontSize(22)
                .build();

        assertEquals(font.getFamily(), watermark.getFont().getFamily());
        assertEquals(Font.BOLD, watermark.getFont().getStyle());
        assertEquals(22, watermark.getFontSize());
    }

    @Test
    void keepsDefaultValuesWhenNothingIsConfigured() {
        JWatermark watermark = new WatermarkBuilder().build();

        assertEquals("", watermark.getText());
        assertEquals(-22, watermark.getRotate());
        assertEquals(WatermarkDensity.NORMAL.gapX(), watermark.getGapX());
        assertEquals(WatermarkDensity.NORMAL.gapY(), watermark.getGapY());
        assertEquals(0.15f, watermark.getOpacity(), 0.0001f);
    }
}
