package buddha.swinglet.component;

import buddha.swinglet.builder.SwingXStyles;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

import javax.swing.UIManager;

/**
 * 无头截图与测试使用的默认外观安装。
 */
final class SnapshotSupport {

    private SnapshotSupport() {
    }

    static void installLookAndFeel() {
        FlatLaf.setup(new FlatMacDarkLaf());

        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ScrollBar.showButtons", false);

        SwingXStyles.install();
    }
}
