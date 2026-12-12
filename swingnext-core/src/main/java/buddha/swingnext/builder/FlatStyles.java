package buddha.swingnext.builder;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.JComponent;

/**
 * FlatLaf {@code style} 字符串的合并工具。
 *
 * <p>Builder 里有些能力（密码框 reveal 按钮、校验错误色）需要通过 style 追加属性，
 * 同时不能覆盖用户通过 {@link ComponentBuilder#style(String)} 设置的样式。统一在这里
 * 处理拼接和读取。</p>
 */
final class FlatStyles {

    private FlatStyles() {
    }

    /**
     * 读取组件当前的 style 字符串。
     *
     * @param component 组件
     * @return 当前 style；未设置或为空时返回 {@code null}
     */
    static String current(JComponent component) {
        Object style = component.getClientProperty(FlatClientProperties.STYLE);
        if (style instanceof String text && !text.isBlank()) {
            return text;
        }
        return null;
    }

    /**
     * 追加 style 属性，保留已有属性；后追加的同名属性优先。
     *
     * @param component 组件
     * @param additions 追加的 style 片段，例如 {@code "showRevealButton: true"}
     */
    static void append(JComponent component, String additions) {
        component.putClientProperty(
                FlatClientProperties.STYLE, merge(current(component), additions));
    }

    /**
     * 合并两个 style 字符串。
     *
     * @param baseStyle 基础 style，可为 {@code null}
     * @param additions 追加的 style 片段
     * @return 合并后的 style
     */
    static String merge(String baseStyle, String additions) {
        String base = baseStyle == null ? "" : baseStyle.strip();
        if (base.endsWith(";")) {
            base = base.substring(0, base.length() - 1).strip();
        }
        if (base.isEmpty()) {
            return additions;
        }
        return base + "; " + additions;
    }
}
