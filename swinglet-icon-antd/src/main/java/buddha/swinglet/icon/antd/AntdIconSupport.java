package buddha.swinglet.icon.antd;

import buddha.swinglet.icon.SvgIcons;

import javax.swing.Icon;

/**
 * 将生成目录中的图标名称映射到 {@link SvgIcons} 调用。
 */
final class AntdIconSupport {

    private static final String RESOURCE_ROOT = "buddha/swinglet/icon/antd/";
    private static final ClassLoader LOADER = AntdIconSupport.class.getClassLoader();

    private AntdIconSupport() {
    }

    static Icon load(String style, String sourceName) {
        return SvgIcons.resource(resourceName(style, sourceName), LOADER);
    }

    static Icon load(String style, String sourceName, int size) {
        return SvgIcons.resource(resourceName(style, sourceName), size, size, LOADER);
    }

    private static String resourceName(String style, String sourceName) {
        return RESOURCE_ROOT + style + "/" + sourceName + ".svg";
    }
}
