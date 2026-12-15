package buddha.swinglet.icon;

import javax.swing.Icon;
import java.util.List;
import java.util.Set;

/**
 * 已发现图标库的门面。
 *
 * <p>通过 {@link java.util.ServiceLoader} 读取
 * {@code META-INF/services/buddha.swinglet.icon.IconLibraryProvider} 中的提供者，并以
 * {@link IconLibrary} 句柄（通常是各图标库导出的枚举常量）作为参数查询和创建图标。
 * 发现结果只在成功时缓存，库标识和图标名在发现时完成校验。</p>
 *
 * <p>传入的库句柄必须已通过 SPI 注册。无尺寸参数的 {@link #icon(IconLibrary, String)}
 * 使用 24 逻辑像素。所有图标都通过标准 {@link Icon} 返回，不暴露 FlatLaf、JSVG 或
 * 具体提供者类型。</p>
 */
public final class IconLibraries {

    private static volatile IconLibraryRegistry registry;

    private IconLibraries() {
    }

    /**
     * 返回已发现的图标库句柄，按库标识排序。
     *
     * @return 不可变的图标库句柄列表
     * @throws IllegalStateException 提供者加载或元数据校验失败
     */
    public static List<IconLibrary> libraries() {
        return registry().libraries();
    }

    /**
     * 返回指定图标库的图标名，按名称排序。
     *
     * @param library 已注册的图标库句柄
     * @return 不可变的图标名集合
     * @throws NullPointerException     {@code library} 为 null
     * @throws IllegalArgumentException 图标库未注册
     */
    public static Set<String> iconNames(IconLibrary library) {
        return registry().iconNames(library);
    }

    /**
     * 使用默认尺寸 24 创建图标。
     *
     * @param library 已注册的图标库句柄
     * @param name    图标名
     * @return 标准图标
     * @throws NullPointerException     {@code library} 或 {@code name} 为 null
     * @throws IllegalArgumentException 图标库未注册，或图标不存在
     */
    public static Icon icon(IconLibrary library, String name) {
        return registry().icon(library, name);
    }

    /**
     * 创建指定逻辑尺寸的图标。
     *
     * @param library 已注册的图标库句柄
     * @param name    图标名
     * @param size    逻辑像素边长，必须大于 0
     * @return 标准图标
     * @throws NullPointerException     {@code library} 或 {@code name} 为 null
     * @throws IllegalArgumentException 图标库未注册、图标不存在，或尺寸非法
     */
    public static Icon icon(IconLibrary library, String name, int size) {
        return registry().icon(library, name, size);
    }

    private static IconLibraryRegistry registry() {
        IconLibraryRegistry current = registry;
        if (current == null) {
            synchronized (IconLibraries.class) {
                current = registry;
                if (current == null) {
                    current = IconLibraryRegistry.discover();
                    registry = current;
                }
            }
        }
        return current;
    }
}
