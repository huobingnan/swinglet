package buddha.swingnext.builder;

import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

/**
 * 把 SwingX 的默认 UI 颜色/字体向 FlatLaf 轻度对齐。
 *
 * <p>只处理高频、视觉差异明显的组件；不做像素级重绘，复杂组件保留 SwingX 原生 UI。</p>
 */
public final class SwingXStyles {

    private SwingXStyles() {
    }

    /**
     * 安装 SwingX 的默认样式。应在 FlatLaf 初始化之后调用。
     */
    public static void install() {
        Font font = UIManager.getFont("Label.font");
        Color panelBackground = UIManager.getColor("Panel.background");
        Color foreground = UIManager.getColor("Label.foreground");
        Color borderColor = UIManager.getColor("Component.borderColor");

        if (font != null) {
            UIManager.put("TaskPane.font", font);
            UIManager.put("TaskPane.titleFont", font.deriveFont(Font.BOLD));
            UIManager.put("JXDatePicker.font", font);
        }
        if (panelBackground != null) {
            UIManager.put("TaskPane.background", panelBackground);
            UIManager.put("TaskPane.titleBackgroundGradientStart", panelBackground);
            UIManager.put("TaskPane.titleBackgroundGradientEnd", panelBackground);
        }
        if (foreground != null) {
            UIManager.put("TaskPane.foreground", foreground);
            UIManager.put("TaskPane.titleForeground", foreground);
        }
        if (borderColor != null) {
            UIManager.put("TaskPane.borderColor", borderColor);
        }

        Border textBorder = UIManager.getBorder("TextField.border");
        if (textBorder != null) {
            UIManager.put("JXDatePicker.border", textBorder);
        }
    }
}
