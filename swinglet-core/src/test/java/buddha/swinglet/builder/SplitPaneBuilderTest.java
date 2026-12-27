package buddha.swinglet.builder;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SplitPaneBuilderTest {

    @Test
    void buildsNativeSplitPaneWithTwoComponents() {
        JLabel left = new JLabel("left");
        JLabel right = new JLabel("right");

        JSplitPane split = new SplitPaneBuilder()
                .first(left)
                .second(right)
                .build();

        assertInstanceOf(JSplitPane.class, split);
        assertEquals(JSplitPane.HORIZONTAL_SPLIT, split.getOrientation());
        assertEquals(left, split.getTopComponent());
        assertEquals(right, split.getBottomComponent());
    }

    @Test
    void appliesVerticalOrientation() {
        JSplitPane split = new SplitPaneBuilder()
                .vertical()
                .build();

        assertEquals(JSplitPane.VERTICAL_SPLIT, split.getOrientation());
    }

    @Test
    void acceptsBuildersInSlots() {
        JSplitPane split = new SplitPaneBuilder()
                .first(new LabelBuilder("名称"))
                .second(new PanelBuilder("fill", "", ""))
                .build();

        assertInstanceOf(JLabel.class, split.getTopComponent());
        assertEquals("名称", ((JLabel) split.getTopComponent()).getText());
        assertInstanceOf(JPanel.class, split.getBottomComponent());
    }

    @Test
    void directionAliasesWriteToTheSameSlots() {
        JLabel left = new JLabel("left");
        JLabel right = new JLabel("right");
        JLabel top = new JLabel("top");
        JLabel bottom = new JLabel("bottom");

        JSplitPane horizontal = new SplitPaneBuilder().left(left).right(right).build();
        assertEquals(left, horizontal.getTopComponent());
        assertEquals(right, horizontal.getBottomComponent());

        JSplitPane vertical = new SplitPaneBuilder().top(top).bottom(bottom).build();
        assertEquals(top, vertical.getTopComponent());
        assertEquals(bottom, vertical.getBottomComponent());
    }

    @Test
    void keepsUnsetSlotEmpty() {
        JSplitPane split = new SplitPaneBuilder()
                .first(new JLabel("left"))
                .build();

        assertNull(split.getBottomComponent());
    }

    @Test
    void appliesDividerLocationInPixels() {
        JSplitPane split = new SplitPaneBuilder()
                .first(new JPanel())
                .second(new JPanel())
                .dividerLocation(120)
                .build();

        split.setSize(400, 300);
        split.doLayout();

        assertEquals(120, split.getDividerLocation());
    }

    @Test
    void appliesDividerRatioAfterFirstLayout() throws Exception {
        JSplitPane split = new SplitPaneBuilder()
                .first(new JPanel())
                .second(new JPanel())
                .dividerRatio(0.25)
                .build();

        split.setSize(400, 300);
        // 分隔比例依赖面板尺寸，组件尺寸变化事件通过 AWT 事件队列派发，需要冲刷一次。
        SwingUtilities.invokeAndWait(() -> {
        });
        split.doLayout();

        int expected = (int) ((400 - split.getDividerSize()) * 0.25);
        assertTrue(Math.abs(split.getDividerLocation() - expected) <= 2,
                "divider location should be close to " + expected + " but was "
                        + split.getDividerLocation());
    }

    @Test
    void dividerLocationAndRatioAreMutuallyExclusive() throws Exception {
        SplitPaneBuilder builder = new SplitPaneBuilder().dividerLocation(100).dividerRatio(0.5);

        JSplitPane split = builder.build();
        split.setSize(400, 300);
        SwingUtilities.invokeAndWait(() -> {
        });
        split.doLayout();

        // 后设的比例生效，像素位置被清除。
        int expected = (int) ((400 - split.getDividerSize()) * 0.5);
        assertTrue(Math.abs(split.getDividerLocation() - expected) <= 2,
                "divider location should be close to " + expected + " but was "
                        + split.getDividerLocation());
    }

    @Test
    void notifiesDividerMoved() {
        AtomicReference<Integer> moved = new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();

        JSplitPane split = new SplitPaneBuilder()
                .first(new JPanel())
                .second(new JPanel())
                .onDividerMoved(location -> {
                    moved.set(location);
                    calls.incrementAndGet();
                })
                .build();

        // 构建期的程序化设置不应触发回调。
        assertEquals(0, calls.get());

        split.setDividerLocation(123);
        assertEquals(123, moved.get());
        assertEquals(1, calls.get());
    }

    @Test
    void appliesDividerOptions() {
        JSplitPane split = new SplitPaneBuilder()
                .first(new JPanel())
                .second(new JPanel())
                .dividerSize(9)
                .oneTouchExpandable(true)
                .continuousLayout(false)
                .resizeWeight(0.3)
                .build();

        assertEquals(9, split.getDividerSize());
        assertTrue(split.isOneTouchExpandable());
        assertFalse(split.isContinuousLayout());
        assertEquals(0.3, split.getResizeWeight(), 0.0001);
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new SplitPaneBuilder().dividerLocation(-1));
        assertThrows(IllegalArgumentException.class, () -> new SplitPaneBuilder().dividerRatio(-0.1));
        assertThrows(IllegalArgumentException.class, () -> new SplitPaneBuilder().dividerRatio(1.1));
        assertThrows(IllegalArgumentException.class, () -> new SplitPaneBuilder().resizeWeight(-0.1));
        assertThrows(IllegalArgumentException.class, () -> new SplitPaneBuilder().resizeWeight(1.1));
        assertThrows(IllegalArgumentException.class, () -> new SplitPaneBuilder().dividerSize(-1));
        assertThrows(IllegalArgumentException.class, () -> new SplitPaneBuilder().orientation(42));
    }
}
