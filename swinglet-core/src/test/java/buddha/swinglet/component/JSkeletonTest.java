package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JSkeletonTest {

    @Test
    void defaultsMatchHouseStyle() {
        JSkeleton skeleton = new JSkeleton();

        assertEquals(3, skeleton.getRows());
        assertTrue(skeleton.isAvatar());
        assertEquals(SkeletonAvatarShape.CIRCLE, skeleton.getAvatarShape());
        assertEquals(32, skeleton.getAvatarSize());
        assertTrue(skeleton.isTitle());
        assertEquals(-1, skeleton.getTitleWidth());
        assertEquals(0.4f, skeleton.getTitleWidthRatio(), 0.0001f);
        assertEquals(0.6f, skeleton.getLastRowRatio(), 0.0001f);
        assertEquals(16, skeleton.getTitleHeight());
        assertEquals(14, skeleton.getRowHeight());
        assertEquals(10, skeleton.getLineGap());
        assertEquals(4, skeleton.getRadius());
        assertTrue(skeleton.isAnimated());
        assertEquals(1200L, skeleton.getAnimationPeriod());
        assertNull(skeleton.getBlockColor());
        assertNull(skeleton.getHighlightColor());
    }

    @Test
    void blocksAreLaidOutAsAvatarTitleAndRows() {
        JSkeleton skeleton = new JSkeleton();
        skeleton.setRows(2);

        List<JSkeleton.Block> blocks = skeleton.blocks(200, 200);

        assertEquals(4, blocks.size());
        assertEquals(JSkeleton.BlockKind.AVATAR, blocks.get(0).kind());
        assertEquals(JSkeleton.BlockKind.TITLE, blocks.get(1).kind());
        assertEquals(JSkeleton.BlockKind.ROW, blocks.get(2).kind());
        assertEquals(JSkeleton.BlockKind.ROW, blocks.get(3).kind());

        assertEquals(0, blocks.get(0).bounds().getX());
        assertEquals(0, blocks.get(0).bounds().getY());
        assertEquals(32, blocks.get(0).bounds().getWidth());
        assertEquals(32, blocks.get(0).bounds().getHeight());

        assertEquals(42, blocks.get(1).bounds().getY(), "标题条应排在头像下方");
        assertEquals(16, blocks.get(1).bounds().getHeight());
        assertEquals(80, blocks.get(1).bounds().getWidth(), "标题条宽度按容器宽度的 40% 计算");

        assertEquals(68, blocks.get(2).bounds().getY());
        assertEquals(14, blocks.get(2).bounds().getHeight());
        assertEquals(200, blocks.get(2).bounds().getWidth());

        assertEquals(92, blocks.get(3).bounds().getY());
        assertEquals(120, blocks.get(3).bounds().getWidth(), "末行宽度按 lastRowRatio 收窄");
    }

    @Test
    void avatarAndTitleCanBeTurnedOff() {
        JSkeleton skeleton = new JSkeleton();
        skeleton.setAvatar(false);
        skeleton.setTitle(false);
        skeleton.setRows(1);

        List<JSkeleton.Block> blocks = skeleton.blocks(200, 200);

        assertEquals(1, blocks.size());
        assertEquals(JSkeleton.BlockKind.ROW, blocks.get(0).kind());
        assertEquals(0, blocks.get(0).bounds().getY());
    }

    @Test
    void zeroRowsProducesNoTextBlocks() {
        JSkeleton skeleton = new JSkeleton();
        skeleton.setRows(0);
        skeleton.setAvatar(false);
        skeleton.setTitle(false);

        assertTrue(skeleton.blocks(200, 200).isEmpty());
    }

    @Test
    void invalidValuesAreClamped() {
        JSkeleton skeleton = new JSkeleton();

        skeleton.setRows(-3);
        skeleton.setLastRowRatio(2.5f);
        skeleton.setTitleWidthRatio(-1f);
        skeleton.setRadius(-4);
        skeleton.setAvatarSize(-1);
        skeleton.setAnimationPeriod(10L);

        assertEquals(0, skeleton.getRows());
        assertEquals(1f, skeleton.getLastRowRatio(), 0.0001f);
        assertEquals(0f, skeleton.getTitleWidthRatio(), 0.0001f);
        assertEquals(0, skeleton.getRadius());
        assertEquals(0, skeleton.getAvatarSize());
        assertEquals(50L, skeleton.getAnimationPeriod());
    }

    @Test
    void drawsPlaceholderBlocks() {
        JSkeleton skeleton = new JSkeleton();
        skeleton.setBlockColor(new Color(0xFF, 0x00, 0x00));

        BufferedImage image = paint(skeleton, 200, 200, 0.5);

        Color center = new Color(image.getRGB(16, 16));
        assertEquals(0xFF, center.getRed());
        assertEquals(0x00, center.getGreen());
        assertEquals(0x00, center.getBlue());
    }

    @Test
    void animatedSkeletonChangesPixelsWhileSweeping() {
        JSkeleton skeleton = new JSkeleton();
        skeleton.setBlockColor(new Color(0xF0, 0xF0, 0xF0));
        skeleton.setHighlightColor(new Color(0x20, 0x20, 0x20));

        BufferedImage start = paint(skeleton, 200, 200, 0.0);
        BufferedImage middle = paint(skeleton, 200, 200, 0.9);

        assertNotEquals(0, countDifferent(start, middle), "微光扫过时像素应当发生变化");
    }

    @Test
    void staticSkeletonKeepsPixelsStable() {
        JSkeleton skeleton = new JSkeleton();
        skeleton.setAnimated(false);

        BufferedImage first = paint(skeleton, 200, 200, 0.0);
        BufferedImage second = paint(skeleton, 200, 200, 0.9);

        assertEquals(0, countDifferent(first, second), "关闭动画后不应重绘出不同像素");
    }

    @Test
    void animationStopsWhenComponentIsHidden() {
        JSkeleton skeleton = new JSkeleton();
        skeleton.addNotify();
        try {
            assertTrue(skeleton.isAnimationRunning(), "挂载后应开始播放动画");
            skeleton.setVisible(false);
            assertFalse(skeleton.isAnimationRunning(), "隐藏后应停止动画");
        } finally {
            skeleton.removeNotify();
        }
        assertFalse(skeleton.isAnimationRunning(), "卸载后应停止动画");
    }

    @Test
    void standaloneSkeletonHasNoHost() {
        JSkeleton skeleton = new JSkeleton();

        assertFalse(skeleton.isSkeletonVisible());
        skeleton.showSkeleton();
        assertFalse(skeleton.isSkeletonVisible());
    }

    private static BufferedImage paint(JSkeleton skeleton, int width, int height, double phase) {
        skeleton.setSize(width, height);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            skeleton.paint(graphics, phase);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static int countDifferent(BufferedImage left, BufferedImage right) {
        int count = 0;
        for (int y = 0; y < left.getHeight(); y++) {
            for (int x = 0; x < left.getWidth(); x++) {
                if (left.getRGB(x, y) != right.getRGB(x, y)) {
                    count++;
                }
            }
        }
        return count;
    }
}
