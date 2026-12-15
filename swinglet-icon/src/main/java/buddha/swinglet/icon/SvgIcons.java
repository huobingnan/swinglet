package buddha.swinglet.icon;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.Icon;
import java.net.URL;
import java.nio.file.Path;
import java.util.Objects;

/**
 * SVG 图标工厂。
 *
 * <p>所有方法都返回标准的 {@link Icon}，可直接用于任何接受 {@code Icon} 的 Swing API。
 * SVG 的解析、矢量绘制、亮暗主题适配和 UI 缩放都在模块内部完成，调用方不需要接触
 * 底层 SVG 实现。</p>
 *
 * <p>classpath 资源路径可以带或不带前导 {@code /}。在 FlatLaf 暗色外观下，如果同名资源的
 * {@code _dark} 变体存在则自动使用，否则回退到原资源；URL 和文件来源不自动查找暗色变体。</p>
 *
 * <p>不指定尺寸时使用 SVG 的固有尺寸。指定 {@code width}、{@code height} 时，它们按逻辑像素
 * 解释，实际像素由 FlatLaf 的 UI 缩放换算；宽高分别缩放，不自动保持 SVG 的宽高比。</p>
 *
 * <p>图标在创建时立即解析并校验。资源不存在或内容不是有效 SVG 时，工厂直接抛出
 * {@link IllegalArgumentException}，不会返回一个绘制时才暴露问题的图标。图标按 Swing
 * 约定在 EDT 创建和绘制，单个图标实例不支持跨线程并发绘制。</p>
 */
public final class SvgIcons {

    private SvgIcons() {
    }

    /**
     * 从 classpath 资源创建使用固有尺寸的图标。
     *
     * @param name classpath 资源路径
     * @return 标准图标
     * @throws IllegalArgumentException 资源不存在或不是有效 SVG
     */
    public static Icon resource(String name) {
        return resource(name, defaultClassLoader());
    }

    /**
     * 从 classpath 资源创建指定尺寸的图标。
     *
     * @param name   classpath 资源路径
     * @param width  逻辑宽度，必须大于 0
     * @param height 逻辑高度，必须大于 0
     * @return 标准图标
     * @throws IllegalArgumentException 尺寸非法、资源不存在或不是有效 SVG
     */
    public static Icon resource(String name, int width, int height) {
        return resource(name, width, height, defaultClassLoader());
    }

    /**
     * 从 classpath 资源创建指定尺寸的图标。
     *
     * @param name        classpath 资源路径
     * @param width       逻辑宽度，必须大于 0
     * @param height      逻辑高度，必须大于 0
     * @param classLoader 资源类加载器
     * @return 标准图标
     * @throws IllegalArgumentException 尺寸非法、资源不存在或不是有效 SVG
     */
    public static Icon resource(String name, int width, int height, ClassLoader classLoader) {
        Objects.requireNonNull(classLoader, "classLoader");
        requireSize(width, height);
        String resource = normalizeResourceName(name);
        FlatSVGIcon icon = new FlatSVGIcon(resource, width, height, classLoader);
        return load(icon, "resource '" + resource + "'");
    }

    /**
     * 从 classpath 资源创建使用固有尺寸的图标。
     *
     * @param name        classpath 资源路径
     * @param classLoader 资源类加载器
     * @return 标准图标
     * @throws IllegalArgumentException 资源不存在或不是有效 SVG
     */
    public static Icon resource(String name, ClassLoader classLoader) {
        Objects.requireNonNull(classLoader, "classLoader");
        String resource = normalizeResourceName(name);
        FlatSVGIcon icon = new FlatSVGIcon(resource, classLoader);
        return load(icon, "resource '" + resource + "'");
    }

    /**
     * 从 URL 创建使用固有尺寸的图标。
     *
     * @param url SVG 地址
     * @return 标准图标
     * @throws IllegalArgumentException URL 内容不存在或不是有效 SVG
     */
    public static Icon of(URL url) {
        Objects.requireNonNull(url, "url");
        return load(new FlatSVGIcon(url), "URL '" + url + "'");
    }

    /**
     * 从 URL 创建指定尺寸的图标。
     *
     * @param url    SVG 地址
     * @param width  逻辑宽度，必须大于 0
     * @param height 逻辑高度，必须大于 0
     * @return 标准图标
     * @throws IllegalArgumentException 尺寸非法、URL 内容不存在或不是有效 SVG
     */
    public static Icon of(URL url, int width, int height) {
        Objects.requireNonNull(url, "url");
        requireSize(width, height);
        FlatSVGIcon icon = new FlatSVGIcon(url).derive(width, height);
        return load(icon, "URL '" + url + "'");
    }

    /**
     * 从本地文件创建使用固有尺寸的图标。
     *
     * @param file SVG 文件
     * @return 标准图标
     * @throws IllegalArgumentException 文件不存在或不是有效 SVG
     */
    public static Icon of(Path file) {
        Objects.requireNonNull(file, "file");
        FlatSVGIcon icon = new FlatSVGIcon(file.toFile());
        return load(icon, "file '" + file + "'");
    }

    /**
     * 从本地文件创建指定尺寸的图标。
     *
     * @param file   SVG 文件
     * @param width  逻辑宽度，必须大于 0
     * @param height 逻辑高度，必须大于 0
     * @return 标准图标
     * @throws IllegalArgumentException 尺寸非法、文件不存在或不是有效 SVG
     */
    public static Icon of(Path file, int width, int height) {
        Objects.requireNonNull(file, "file");
        requireSize(width, height);
        FlatSVGIcon icon = new FlatSVGIcon(file.toFile()).derive(width, height);
        return load(icon, "file '" + file + "'");
    }

    private static String normalizeResourceName(String name) {
        Objects.requireNonNull(name, "name");
        int start = 0;
        while (start < name.length() && name.charAt(start) == '/') {
            start++;
        }
        String resource = name.substring(start);
        if (resource.isEmpty()) {
            throw new IllegalArgumentException("SVG resource name must not be empty");
        }
        return resource;
    }

    private static void requireSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "SVG icon size must be positive: " + width + "x" + height);
        }
    }

    private static ClassLoader defaultClassLoader() {
        ClassLoader loader = SvgIcons.class.getClassLoader();
        return loader != null ? loader : ClassLoader.getSystemClassLoader();
    }

    private static Icon load(FlatSVGIcon icon, String source) {
        boolean available;
        try {
            available = icon.hasFound();
        } catch (RuntimeException ex) {
            available = false;
        }
        if (!available) {
            throw new IllegalArgumentException("Cannot load SVG from " + source);
        }
        return new SvgIconAdapter(icon);
    }
}
