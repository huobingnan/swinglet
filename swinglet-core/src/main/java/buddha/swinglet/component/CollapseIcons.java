package buddha.swinglet.component;

import javax.swing.Icon;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/**
 * 折叠面板的展开箭头图标。
 *
 * <p>折叠时画右向箭头，展开时画下向箭头，与 Ant Design 的展开图标语义一致。</p>
 */
final class CollapseIcons {

    /** 图标默认边长（像素），按 12×12 设计坐标绘制后等比缩放。 */
    static final int SIZE = 12;

    private CollapseIcons() {
    }

    /**
     * 创建展开箭头图标。
     *
     * @return 箭头图标
     */
    static Icon chevron() {
        return new ChevronIcon();
    }

    /**
     * 可切换方向、可调整大小的箭头图标。
     */
    static final class ChevronIcon implements Icon {

        private boolean expanded;
        private int size = SIZE;

        void setExpanded(boolean expanded) {
            this.expanded = expanded;
        }

        boolean isExpanded() {
            return expanded;
        }

        void setSize(int size) {
            this.size = Math.max(6, size);
        }

        int getSize() {
            return size;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(foreground(component));
                g.setStroke(new BasicStroke(Math.max(1.2f, size * 0.13f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                double k = size / (double) SIZE;
                Path2D path = new Path2D.Double();
                if (expanded) {
                    // 展开：向下
                    path.moveTo(2.5 * k, 4.75 * k);
                    path.lineTo(6.0 * k, 8.25 * k);
                    path.lineTo(9.5 * k, 4.75 * k);
                } else {
                    // 折叠：向右
                    path.moveTo(4.75 * k, 2.5 * k);
                    path.lineTo(8.25 * k, 6.0 * k);
                    path.lineTo(4.75 * k, 9.5 * k);
                }
                g.draw(path);
            } finally {
                g.dispose();
            }
        }

        private static Color foreground(Component component) {
            boolean disabled = component != null && !component.isEnabled();
            Color color = UIManager.getColor(disabled
                    ? "Label.disabledForeground"
                    : "Label.foreground");
            return color != null ? color : Color.GRAY;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
