package buddha.swinglet.component;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.lang.ref.WeakReference;

/**
 * 带水印的面板：在所有子组件之上平铺绘制水印。
 *
 * <p>通常不需要直接创建，通过 {@code PanelBuilder#watermark(...)} 即可：</p>
 *
 * <pre>{@code
 * JPanel panel = Swinglet.panel("fill").watermark("内部资料").build();
 * }</pre>
 *
 * <p>水印绘制在内容之上，因此滚动面板里的水印不会被不透明内容盖住；水印固定在面板
 * 区域上，不随内容滚动。</p>
 */
public class JWatermarkPanel extends JEventPanel {

    private final JWatermark watermark;

    /**
     * 创建带水印的面板。
     *
     * @param layout    布局管理器
     * @param watermark 水印，可为 {@code null}
     */
    public JWatermarkPanel(LayoutManager layout, JWatermark watermark) {
        super(layout);
        this.watermark = watermark;
        if (watermark != null) {
            watermark.addPropertyChangeListener(new RepaintListener(this));
        }
    }

    /**
     * 面板上的水印。
     *
     * @return 水印
     */
    public JWatermark getWatermark() {
        return watermark;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (watermark == null) {
            return;
        }
        Graphics2D graphics = (Graphics2D) g.create();
        try {
            watermark.render(graphics, getWidth(), getHeight());
        } finally {
            graphics.dispose();
        }
    }

    /**
     * 水印配置变化后重绘面板。
     *
     * <p>只用弱引用持有面板，避免水印长期存活时阻止面板回收。</p>
     */
    private static final class RepaintListener implements PropertyChangeListener {

        private final WeakReference<JWatermarkPanel> target;

        private RepaintListener(JWatermarkPanel panel) {
            this.target = new WeakReference<>(panel);
        }

        @Override
        public void propertyChange(PropertyChangeEvent event) {
            JWatermarkPanel panel = target.get();
            if (panel != null) {
                panel.repaint();
            }
        }
    }
}
