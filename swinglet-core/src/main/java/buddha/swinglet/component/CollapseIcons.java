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

    /** 图标边长（像素）。 */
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
     * 可切换方向的箭头图标。
     */
    static final class ChevronIcon implements Icon {

        private boolean expanded;

        void setExpanded(boolean expanded) {
            this.expanded = expanded;
        }

        boolean isExpanded() {
            return expanded;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(foreground(component));
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                Path2D path = new Path2D.Double();
                if (expanded) {
                    // 展开：向下
                    path.moveTo(2.5, 4.75);
                    path.lineTo(6.0, 8.25);
                    path.lineTo(9.5, 4.75);
                } else {
                    // 折叠：向右
                    path.moveTo(4.75, 2.5);
                    path.lineTo(8.25, 6.0);
                    path.lineTo(4.75, 9.5);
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
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }
}
