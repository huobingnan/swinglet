package buddha.swinglet.builder;

import buddha.swinglet.component.JEventPanel;
import buddha.swinglet.component.JSkeleton;
import buddha.swinglet.component.JSkeletonPanel;
import buddha.swinglet.component.JWatermark;
import buddha.swinglet.component.ScrollablePanel;
import net.miginfocom.swing.MigLayout;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PanelBuilderTest {

    @Test
    void buildsPanelWithMigLayoutAndChildren() {
        JPanel panel = new PanelBuilder("fill, insets 20", "[][grow,fill]", "[]12[]")
                .add(new LabelBuilder("名称"))
                .add(new ButtonBuilder("保存").build(), "growx, wrap")
                .build();

        assertInstanceOf(JEventPanel.class, panel);
        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
        assertEquals("名称", ((javax.swing.JLabel) panel.getComponent(0)).getText());
    }

    @Test
    void scrollablePanelWrapsContentInScrollPane() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .scrollable(true)
                .build();

        assertEquals(1, panel.getComponentCount());
        JScrollPane scroll = assertInstanceOf(JScrollPane.class, panel.getComponent(0));

        Component view = scroll.getViewport().getView();
        ScrollablePanel content = assertInstanceOf(ScrollablePanel.class, view);
        assertInstanceOf(MigLayout.class, content.getLayout());
        assertEquals(1, content.getComponentCount());
        assertEquals("名称", ((JLabel) content.getComponent(0)).getText());
    }

    @Test
    void scrollablePanelUsesHouseStyleScrollPane() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .scrollable(true)
                .build();

        JScrollPane scroll = assertInstanceOf(JScrollPane.class, panel.getComponent(0));
        assertEquals(null, scroll.getBorder());
        assertFalse(scroll.isOpaque());
        assertFalse(scroll.getViewport().isOpaque());
        assertEquals(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, scroll.getVerticalScrollBarPolicy());
        assertEquals(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED, scroll.getHorizontalScrollBarPolicy());
        assertEquals(16, scroll.getVerticalScrollBar().getUnitIncrement());
    }

    @Test
    void scrollablePanelShowsVerticalScrollBarWhenContentOverflows() {
        JPanel panel = new PanelBuilder("fillx, wrap 1", "[grow,fill]", "[]")
                .add(new LabelBuilder("很长的内容").preferredSize(200, 1000))
                .scrollable(true)
                .build();

        panel.setSize(300, 120);
        layoutRecursively(panel);

        JScrollPane scroll = assertInstanceOf(JScrollPane.class, panel.getComponent(0));
        assertTrue(scroll.getVerticalScrollBar().isVisible(),
                "内容高度超出面板高度时应出现纵向滚动条");
    }

    @Test
    void scrollablePanelHidesScrollBarWhenContentFits() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("一行内容"))
                .scrollable(true)
                .build();

        panel.setSize(300, 200);
        layoutRecursively(panel);

        JScrollPane scroll = assertInstanceOf(JScrollPane.class, panel.getComponent(0));
        assertFalse(scroll.getVerticalScrollBar().isVisible(),
                "内容放得下时不应出现纵向滚动条");
    }

    @Test
    void scrollableContentTracksViewportWidth() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("一行内容"))
                .scrollable(true)
                .build();

        panel.setSize(400, 200);
        layoutRecursively(panel);

        JScrollPane scroll = assertInstanceOf(JScrollPane.class, panel.getComponent(0));
        ScrollablePanel content = assertInstanceOf(ScrollablePanel.class, scroll.getViewport().getView());
        assertTrue(content.getScrollableTracksViewportWidth());
        assertFalse(content.getScrollableTracksViewportHeight());
        assertEquals(scroll.getViewport().getExtentSize().width, content.getWidth(),
                "内容宽度应跟随视口宽度");
    }

    @Test
    void scrollablePanelPropagatesBackgroundAndOpaqueToContent() {
        Color background = new Color(0x20, 0x20, 0x20);

        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .background(background)
                .opaque(false)
                .scrollable(true)
                .build();

        JScrollPane scroll = assertInstanceOf(JScrollPane.class, panel.getComponent(0));
        ScrollablePanel content = assertInstanceOf(ScrollablePanel.class, scroll.getViewport().getView());
        assertEquals(background, content.getBackground());
        assertFalse(content.isOpaque());
    }

    @Test
    void nonScrollablePanelKeepsChildrenDirectly() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .scrollable(false)
                .build();

        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(1, panel.getComponentCount());
        assertInstanceOf(JLabel.class, panel.getComponent(0));
    }

    @Test
    void panelWithWatermarkDrawsWatermarkOverContent() {
        JPanel plain = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .build();
        JPanel watermarked = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .watermark("WATERMARK")
                .build();

        assertInstanceOf(JEventPanel.class, watermarked);
        assertEquals(1, watermarked.getComponentCount());

        BufferedImage before = paint(plain, 400, 200);
        BufferedImage after = paint(watermarked, 400, 200);
        assertTrue(countDifferent(before, after) > 0, "水印面板应当绘制出额外的水印像素");
    }

    @Test
    void watermarkTextCanBeChangedAtRuntime() {
        JWatermark watermark = new JWatermark();
        watermark.setText("WATERMARK");
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .watermark(watermark)
                .build();

        BufferedImage before = paint(panel, 400, 200);
        watermark.setText("SECRET");
        BufferedImage after = paint(panel, 400, 200);

        assertNotEquals(0, countDifferent(before, after), "运行时修改水印文字后应当重绘");
    }

    @Test
    void scrollablePanelWithWatermarkKeepsScrollStructure() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .scrollable(true)
                .watermark("WATERMARK")
                .build();

        assertEquals(1, panel.getComponentCount());
        JScrollPane scroll = assertInstanceOf(JScrollPane.class, panel.getComponent(0));
        assertInstanceOf(ScrollablePanel.class, scroll.getViewport().getView());
    }

    @Test
    void panelWithSkeletonBuildsSkeletonPanel() {
        JSkeleton skeleton = new JSkeleton();

        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .skeleton(skeleton)
                .build();

        assertInstanceOf(JSkeletonPanel.class, panel);
        JSkeletonPanel skeletonPanel = (JSkeletonPanel) panel;
        assertSame(skeleton, skeletonPanel.getSkeleton());
        assertEquals(2, panel.getComponentCount(), "面板应当持有内容卡与骨架卡");

        JPanel contentCard = skeletonPanel.getContentCard();
        assertInstanceOf(MigLayout.class, contentCard.getLayout());
        assertEquals(1, contentCard.getComponentCount());
        assertInstanceOf(JLabel.class, contentCard.getComponent(0));
    }

    @Test
    void panelWithSkeletonBuilderBuildsSkeletonOnBuild() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .skeleton(new SkeletonBuilder().rows(4).build())
                .build();

        JSkeletonPanel skeletonPanel = assertInstanceOf(JSkeletonPanel.class, panel);
        assertEquals(4, skeletonPanel.getSkeleton().getRows());
    }

    @Test
    void loadingPanelStartsWithSkeleton() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .skeleton(new JSkeleton())
                .loading(true)
                .build();

        JSkeletonPanel skeletonPanel = assertInstanceOf(JSkeletonPanel.class, panel);
        assertTrue(skeletonPanel.isSkeletonVisible());
        assertTrue(skeletonPanel.getSkeletonCard().isVisible());
        assertFalse(skeletonPanel.getContentCard().isVisible());
    }

    @Test
    void skeletonPanelShowsSkeletonThroughSkeletonInstance() throws Exception {
        JSkeleton skeleton = new JSkeleton();
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .skeleton(skeleton)
                .build();

        SwingUtilities.invokeAndWait(skeleton::showSkeleton);
        assertTrue(((JSkeletonPanel) panel).isSkeletonVisible());

        SwingUtilities.invokeAndWait(skeleton::hideSkeleton);
        assertFalse(((JSkeletonPanel) panel).isSkeletonVisible());
    }

    @Test
    void scrollableSkeletonPanelKeepsScrollStructure() {
        JPanel panel = new PanelBuilder("fill", "[grow,fill]", "[]")
                .add(new LabelBuilder("名称"))
                .scrollable(true)
                .skeleton(new JSkeleton())
                .build();

        JSkeletonPanel skeletonPanel = assertInstanceOf(JSkeletonPanel.class, panel);
        JPanel contentCard = skeletonPanel.getContentCard();
        assertEquals(1, contentCard.getComponentCount());
        JScrollPane scroll = assertInstanceOf(JScrollPane.class, contentCard.getComponent(0));
        assertInstanceOf(ScrollablePanel.class, scroll.getViewport().getView());
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }

    private static BufferedImage paint(JPanel panel, int width, int height) {
        panel.setSize(width, height);
        layoutRecursively(panel);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            panel.paint(graphics);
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
