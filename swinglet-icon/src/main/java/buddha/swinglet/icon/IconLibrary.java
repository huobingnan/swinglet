package buddha.swinglet.icon;

import javax.swing.Icon;
import java.util.Set;

/**
 * 图标库提供者 SPI。
 *
 * <p>第三方图标库实现本接口，并在
 * {@code META-INF/services/buddha.swinglet.icon.IconLibrary} 中声明实现类。
 * {@link IconLibraries} 会通过 {@link java.util.ServiceLoader} 发现这些提供者。</p>
 *
 * <p>实现类必须是 public 的、具有 public 无参构造方法的可实例化类。库标识和图标名在发现时
 * 校验；同一库标识只能由一个提供者声明。实现应为无状态或线程安全，因为实例会被缓存并由
 * 应用共享。</p>
 */
public interface IconLibrary {

    /**
     * 返回稳定的图标库标识，例如 {@code "antd"}。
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
