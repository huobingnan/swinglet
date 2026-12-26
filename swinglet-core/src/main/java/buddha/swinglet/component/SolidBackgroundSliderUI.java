package buddha.swinglet.component;

import com.formdev.flatlaf.ui.FlatSliderUI;

import javax.swing.JComponent;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * 绘制前铺满自身背景色的滑块 UI。
 *
 * <p>{@link javax.swing.plaf.basic.BasicSliderUI#paint} 只绘制轨道、刻度、标签与
 * thumb，从不擦除背景；非不透明滑块在局部重绘时旧像素会残留下来（拖动进度条时
 * 出现拖影、残留圆环）。这里在绘制前用父级背景色铺满组件区域，保证每次重绘都
 * 从干净底色开始，半透明的轨道元素也不会再与上一帧像素混合。</p>
 *
 * <p>背景色取自最近的不透明祖先，保证与播放器面板的实际底色一致。</p>
 */
class SolidBackgroundSliderUI extends FlatSliderUI {

    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D copy = (Graphics2D) g.create();
        try {
            copy.setColor(backgroundOf(c));
            copy.fillRect(0, 0, c.getWidth(), c.getHeight());
        } finally {
            copy.dispose();
        }
        super.paint(g, c);
    }

    /**
     * 解析滑块应当铺设的背景色：优先取最近的不透明祖先的背景色，其次取自身
     * 背景色，最后回退到主题的 {@code Panel.background}。
     *
     * @param component 滑块组件
     * @return 背景色（非 null）
     */
    static Color backgroundOf(Component component) {
        for (Container parent = component.getParent(); parent != null; parent = parent.getParent()) {
            if (parent.isOpaque() && parent.getBackground() != null) {
                return parent.getBackground();
            }
        }
        Color own = component.getBackground();
        if (own != null) {
            return own;
        }
        Color theme = UIManager.getColor("Panel.background");
        return theme != null ? theme : Color.WHITE;
    }
}
