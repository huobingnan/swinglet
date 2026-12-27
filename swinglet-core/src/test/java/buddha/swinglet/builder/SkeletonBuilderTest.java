package buddha.swinglet.builder;

import buddha.swinglet.component.JSkeleton;
import buddha.swinglet.component.SkeletonAvatarShape;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkeletonBuilderTest {

    @Test
    void appliesConfiguration() {
        JSkeleton skeleton = new SkeletonBuilder()
                .rows(5)
                .avatar(false)
                .avatarShape(SkeletonAvatarShape.SQUARE)
                .avatarSize(40)
                .title(false)
                .titleWidth(120)
                .titleWidthRatio(0.5f)
                .lastRowRatio(0.8f)
                .titleHeight(18)
                .rowHeight(16)
                .lineGap(6)
                .radius(2)
                .animated(false)
                .animationPeriod(2000L)
                .blockColor(Color.RED)
                .highlightColor(Color.BLUE)
                .build();

        assertEquals(5, skeleton.getRows());
        assertFalse(skeleton.isAvatar());
        assertEquals(SkeletonAvatarShape.SQUARE, skeleton.getAvatarShape());
        assertEquals(40, skeleton.getAvatarSize());
        assertFalse(skeleton.isTitle());
        assertEquals(120, skeleton.getTitleWidth());
        assertEquals(0.5f, skeleton.getTitleWidthRatio(), 0.0001f);
        assertEquals(0.8f, skeleton.getLastRowRatio(), 0.0001f);
        assertEquals(18, skeleton.getTitleHeight());
        assertEquals(16, skeleton.getRowHeight());
        assertEquals(6, skeleton.getLineGap());
        assertEquals(2, skeleton.getRadius());
        assertFalse(skeleton.isAnimated());
        assertEquals(2000L, skeleton.getAnimationPeriod());
        assertEquals(Color.RED, skeleton.getBlockColor());
        assertEquals(Color.BLUE, skeleton.getHighlightColor());
    }

    @Test
    void keepsDefaultsWhenNotConfigured() {
        JSkeleton skeleton = new SkeletonBuilder().build();

        assertEquals(3, skeleton.getRows());
        assertTrue(skeleton.isAvatar());
        assertTrue(skeleton.isTitle());
        assertTrue(skeleton.isAnimated());
    }

    @Test
    void lastValueWins() {
        JSkeleton skeleton = new SkeletonBuilder()
                .rows(2)
                .rows(6)
                .build();

        assertEquals(6, skeleton.getRows());
    }

    @Test
    void builderCanOnlyBuildOnce() {
        SkeletonBuilder builder = new SkeletonBuilder();
        builder.build();

        assertThrows(IllegalStateException.class, builder::build);
    }
}
