package buddha.swinglet.component;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;

/**
 * 滚动容器里的内容面板：宽度跟随视口，高度按内容撑开。
 *
 * <p>{@link javax.swing.JViewport} 没有「宽度跟随视口」的开关，只有视图实现
 * {@link Scrollable} 才有这个行为。不实现时，内容会被压缩成自身首选宽度
 * （例如一个短标签只占几十像素），与普通面板的观感不一致；实现后内容宽度始终
 * 等于视口宽度。</p>
 *
 * <p>高度不跟随视口（{@link #getScrollableTracksViewportHeight()} 返回 {@code false}），
 * 因此内容高于视口时会出现纵向滚动条。</p>
 *
 * <p>本类是 {@code PanelBuilder.scrollable(true)} 的内部支撑组件。</p>
 */
public class ScrollablePanel extends JPanel implements Scrollable {

    /** 滚动一格的步长（像素）。 */
    private static final int UNIT_INCREMENT = 16;

    /**
     * 创建内容面板。
     *
     * @param layout 布局管理器，通常是 MigLayout
     */
    public ScrollablePanel(LayoutManager layout) {
        super(layout);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return UNIT_INCREMENT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
