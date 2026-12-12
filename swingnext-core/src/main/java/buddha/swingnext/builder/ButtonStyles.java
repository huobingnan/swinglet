package buddha.swingnext.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.JButton;

/**
 * 把按钮语义映射到 FlatLaf 样式。集中在这里，避免样式散落在各个 Builder 中。
 */
final class ButtonStyles {

    private static final String PRIMARY_STYLE =
            "background: #2563eb; foreground: #ffffff; "
                    + "hoverBackground: #1d4ed8; pressedBackground: #1e40af; "
                    + "borderWidth: 0; arc: 8";

    private static final String DANGER_STYLE =
            "background: #dc2626; foreground: #ffffff; "
                    + "hoverBackground: #b91c1c; pressedBackground: #991b1b; "
                    + "borderWidth: 0; arc: 8";

    private ButtonStyles() {
    }

    static void apply(JButton button, ButtonVariant variant) {
        switch (variant) {
            case PRIMARY -> button.putClientProperty(FlatClientProperties.STYLE, PRIMARY_STYLE);
            case DANGER -> button.putClientProperty(FlatClientProperties.STYLE, DANGER_STYLE);
            case GHOST -> button.putClientProperty(
                    FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
            case LINK -> {
                button.putClientProperty(
                        FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
                button.putClientProperty(FlatClientProperties.STYLE, "foreground: #2563eb");
            }
            case DEFAULT, SECONDARY -> {
                // 使用 FlatLaf 默认按钮样式
            }
        }
    }
}
