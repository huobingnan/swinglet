package buddha.swinglet;

import net.miginfocom.swing.MigLayout;
import org.junit.jupiter.api.Test;

import buddha.swinglet.component.JBreadcrumb;
import buddha.swinglet.component.JCollapse;
import buddha.swinglet.component.JCollapsePanel;
import buddha.swinglet.component.JEventPanel;
import buddha.swinglet.component.JSkeleton;
import buddha.swinglet.component.JSkeletonPanel;
import buddha.swinglet.component.JTextAreaPane;
import buddha.swinglet.component.JWatermark;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingletFacadeTest {

    @Test
    void builderFactoriesRemainAvailableThroughFacade() {
        JButton button = Swinglet.button("保存").primary().build();

        assertEquals("保存", button.getText());
    }

    @Test
    void vboxBuildsTwoRowPanel() {
        JPanel panel = Swinglet.vBox(8)
                .add(Swinglet.label("A"))
                .add(Swinglet.label("B"))
                .build();

        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
        assertEquals("A", ((JLabel) panel.getComponent(0)).getText());
        assertEquals("B", ((JLabel) panel.getComponent(1)).getText());
    }

    @Test
    void hboxBuildsHorizontalPanel() {
        JPanel panel = Swinglet.hBox(4)
                .add(Swinglet.button("确定"))
                .add(Swinglet.button("取消"))
                .build();

        assertInstanceOf(MigLayout.class, panel.getLayout());
        assertEquals(2, panel.getComponentCount());
    }

    @Test
    void rejectsNegativeGap() {
        assertThrows(IllegalArgumentException.class, () -> Swinglet.vBox(-1));
        assertThrows(IllegalArgumentException.class, () -> Swinglet.hBox(-1));
    }

    @Test
    void splitPaneFactoryBuildsNativeSplitPane() {
        JLabel left = Swinglet.label("left").build();
        JLabel right = Swinglet.label("right").build();

        JSplitPane split = Swinglet.splitPane(left, right)
                .vertical()
                .dividerLocation(120)
                .build();

        assertEquals(JSplitPane.VERTICAL_SPLIT, split.getOrientation());
        assertEquals(left, split.getTopComponent());
        assertEquals(right, split.getBottomComponent());
        assertEquals(120, split.getDividerLocation());
    }

    @Test
    void splitPaneFactoryAcceptsBuilders() {
        JSplitPane split = Swinglet.splitPane(
                        Swinglet.panel("fill").add(Swinglet.label("A")),
                        Swinglet.panel("fill").add(Swinglet.label("B")))
                .build();

        // JSplitPane 的子组件包含分隔条本身：上/下内容 + 分隔条。
        assertEquals(3, split.getComponentCount());
        assertInstanceOf(JPanel.class, split.getTopComponent());
        assertInstanceOf(JPanel.class, split.getBottomComponent());
    }

    @Test
    void splitPaneFactoryAcceptsEmptyBuilder() {
        JSplitPane split = Swinglet.splitPane().build();

        assertEquals(JSplitPane.HORIZONTAL_SPLIT, split.getOrientation());
    }

    @Test
    void collapseFactoryBuildsPanelsAndGroups() {
        JCollapsePanel panel = Swinglet.collapsePanel("标题").build();

        assertEquals("标题", panel.getTitle());
        assertTrue(panel.isExpanded());

        JCollapse group = Swinglet.collapse()
                .panel(Swinglet.collapsePanel("第一项"))
                .panel(Swinglet.collapsePanel("第二项"))
                .accordion(true)
                .build();

        assertEquals(2, group.getPanels().size());
        assertTrue(group.isAccordion());
    }

    @Test
    void watermarkFactoryBuildsWatermark() {
        JWatermark watermark = Swinglet.watermark("内部资料").build();

        assertEquals("内部资料", watermark.getText());
        assertEquals("", Swinglet.watermark().build().getText());
    }

    @Test
    void panelFactoryAcceptsWatermark() {
        JPanel panel = Swinglet.panel("fill")
                .add(Swinglet.label("A"))
                .watermark(Swinglet.watermark("内部资料").build())
                .build();

        assertInstanceOf(JEventPanel.class, panel);
        assertEquals(1, panel.getComponentCount());
    }

    @Test
    void skeletonFactoryBuildsSkeleton() {
        JSkeleton skeleton = Swinglet.skeleton().rows(4).build();

        assertEquals(4, skeleton.getRows());
        assertTrue(skeleton.isAvatar());
    }

    @Test
    void panelFactoryAcceptsSkeleton() {
        JSkeleton skeleton = Swinglet.skeleton().rows(2).build();

        JPanel panel = Swinglet.panel("fill")
                .add(Swinglet.label("A"))
                .skeleton(skeleton)
                .loading(true)
                .build();

        JSkeletonPanel skeletonPanel = assertInstanceOf(JSkeletonPanel.class, panel);
        assertSame(skeleton, skeletonPanel.getSkeleton());
        assertTrue(skeletonPanel.isSkeletonVisible());
    }

    @Test
    void textAreaFactoryBuildsTextAreaPane() {
        JTextAreaPane area = Swinglet.textArea("多行文本").rows(5).build();

        assertEquals("多行文本", area.getText());
        assertEquals(5, area.getRows());
        assertInstanceOf(JTextArea.class, area.getTextArea());
    }

    @Test
    void breadcrumbFactoryBuildsBreadcrumb() {
        JBreadcrumb breadcrumb = Swinglet.breadcrumb()
                .item("首页")
                .item("商品列表")
                .build();

        assertEquals(2, breadcrumb.getItems().size());
        assertEquals("商品列表", breadcrumb.getItems().get(1).getText());
        assertEquals(1, breadcrumb.getCurrentIndex());
        assertEquals("/", breadcrumb.getSeparator().getText());
    }
}
