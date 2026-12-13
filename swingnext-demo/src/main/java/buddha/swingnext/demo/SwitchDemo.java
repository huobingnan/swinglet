package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JSwitch;

import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * JSwitch 示例：图标、提示文字、选中态、禁用态。
 */
public final class SwitchDemo {

    private static final Color ICON = new Color(0x6B7280);

    private SwitchDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            JFrame frame = SwingNext.frame("swingnext · JSwitch")
                    .size(560, 380)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    public static JPanel createContent() {
        JLabel status = SwingNext.label("点击开关查看状态变化").caption().build();

        JSwitch notifications = SwingNext.switchButton("通知")
                .hint("接收桌面通知和声音提醒")
                .icon(bell())
                .selected(true)
                .onChange(on -> status.setText(on ? "通知：已开启" : "通知：已关闭"))
                .onAction(event -> {
                    JSwitch source = (JSwitch) event.getSource();
                    status.setText("通知开关被点击：" + (source.isSelected() ? "开" : "关"));
                })
                .build();

        JSwitch darkMode = SwingNext.switchButton("深色模式")
                .hint("跟随系统或手动切换深色外观")
                .icon(moon())
                .onChange(on -> status.setText(on ? "深色模式：已开启" : "深色模式：已关闭"))
                .build();

        JSwitch autoUpdate = SwingNext.switchButton("自动更新")
                .hint("仅在 Wi-Fi 下下载更新包")
                .icon(refresh())
                .selected(true)
                .onChange(on -> status.setText(on ? "自动更新：已开启" : "自动更新：已关闭"))
                .build();

        JSwitch disabled = SwingNext.switchButton("企业策略")
                .hint("由管理员统一配置，当前不可修改")
                .icon(lock())
                .selected(true)
                .enabled(false)
                .build();

        return SwingNext.panel("fill, insets 24, wrap 1", "[grow,fill]",
                        "[]16[]10[]10[]10[]10[]16[]push[]")
                .add(SwingNext.label("通知与隐私").subtitle().build(), "growx")
                .add(notifications, "growx")
                .add(darkMode, "growx")
                .add(autoUpdate, "growx")
                .add(disabled, "growx")
                .add(new JSeparator(), "growx")
                .add(status, "growx")
                .build();
    }

    private static Icon bell() {
        return new GlyphIcon() {
            @Override
            void paintGlyph(Graphics2D g, int size, Color color) {
                g.setColor(color);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D bell = new Path2D.Double();
                bell.moveTo(size * 0.24, size * 0.68);
                bell.curveTo(size * 0.32, size * 0.58, size * 0.34, size * 0.44,
                        size * 0.34, size * 0.36);
                bell.curveTo(size * 0.34, size * 0.16, size * 0.66, size * 0.16,
                        size * 0.66, size * 0.36);
                bell.curveTo(size * 0.66, size * 0.44, size * 0.68, size * 0.58,
                        size * 0.76, size * 0.68);
                bell.closePath();
                g.draw(bell);
                g.drawLine((int) (size * 0.22), (int) (size * 0.68),
                        (int) (size * 0.78), (int) (size * 0.68));
                g.fill(new Ellipse2D.Double(size * 0.44, size * 0.74,
                        size * 0.12, size * 0.08));
            }
        };
    }

    private static Icon moon() {
        return new GlyphIcon() {
            @Override
            void paintGlyph(Graphics2D g, int size, Color color) {
                Area area = new Area(new Ellipse2D.Double(
                        size * 0.18, size * 0.12, size * 0.64, size * 0.76));
                area.subtract(new Area(new Ellipse2D.Double(
                        size * 0.38, size * 0.04, size * 0.62, size * 0.72)));
                g.setColor(color);
                g.fill(area);
            }
        };
    }

    private static Icon refresh() {
        return new GlyphIcon() {
            @Override
            void paintGlyph(Graphics2D g, int size, Color color) {
                g.setColor(color);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Arc2D.Double(size * 0.18, size * 0.18,
                        size * 0.64, size * 0.64, 35, 285, Arc2D.OPEN));
                Path2D arrow = new Path2D.Double();
                arrow.moveTo(size * 0.74, size * 0.18);
                arrow.lineTo(size * 0.82, size * 0.30);
                arrow.lineTo(size * 0.68, size * 0.32);
                arrow.closePath();
                g.fill(arrow);
            }
        };
    }

    private static Icon lock() {
        return new GlyphIcon() {
            @Override
            void paintGlyph(Graphics2D g, int size, Color color) {
                g.setColor(color);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Arc2D.Double(size * 0.30, size * 0.14,
                        size * 0.40, size * 0.44, 0, 180, Arc2D.OPEN));
                g.fill(new RoundRectangle2D.Double(size * 0.22, size * 0.42,
                        size * 0.56, size * 0.42, size * 0.10, size * 0.10));
            }
        };
    }

    private abstract static class GlyphIcon implements Icon {

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color color = component != null && component.isEnabled()
                        ? ICON
                        : new Color(0xB0B5BD);
                paintGlyph(g, getIconWidth(), color);
            } finally {
                g.dispose();
            }
        }

        abstract void paintGlyph(Graphics2D g, int size, Color color);

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }
}
