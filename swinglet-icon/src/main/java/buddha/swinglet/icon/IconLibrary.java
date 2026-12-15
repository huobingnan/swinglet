package buddha.swinglet.icon;

import javax.swing.Icon;
import java.util.Set;

/**
 * 图标库句柄与实现契约。
 *
 * <p>一个图标库提供一个实现，通常是由图标库模块导出的枚举常量，例如
 * {@code AntdIconLibrary.ANTD}。应用把这个实现作为类型安全的库句柄传给
 * {@link IconLibraries}；这样无需用字符串指定图标库，拼写错误会在编译期暴露。</p>
 *
 * <p>图标库通过 {@link IconLibraryProvider} 注册到 SPI：
 * {@code META-INF/services/buddha.swinglet.icon.IconLibraryProvider}。
 * 库标识和图标名在发现时校验，同一库标识只能注册一次。实现应为无状态或线程安全，
 * 因为实例会被缓存并由应用共享。</p>
 */
public interface IconLibrary {

    /**
     * 返回稳定的图标库标识，例如 {@code "antd"}。
     *
     * <p>该标识用于 SPI 发现时的唯一性校验和展示，不作为门面的查询参数；应用应直接使用
     * 图标库导出的实现常量定位库。</p>
     *
     * @return 非空、全局唯一的库标识
     */
    String id();

    /**
     * 返回该库支持的全部图标名。
     *
     * <p>返回集合会被复制和排序，实现可以返回普通集合。名称不能为 null 或空白。</p>
     *
     * @return 图标名集合
     */
    Set<String> iconNames();

    /**
     * 创建指定图标的实例。
     *
     * @param name 图标名，必须属于 {@link #iconNames()}
     * @param size 逻辑像素边长，必须大于 0
     * @return 标准图标
     * @throws IllegalArgumentException 图标名未知或尺寸非法
     */
    Icon icon(String name, int size);
}
