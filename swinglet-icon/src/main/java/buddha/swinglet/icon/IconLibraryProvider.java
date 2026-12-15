package buddha.swinglet.icon;

/**
 * 图标库提供者 SPI。
 *
 * <p>图标库模块实现本接口，并在
 * {@code META-INF/services/buddha.swinglet.icon.IconLibraryProvider} 中声明实现类。
 * 实现类必须是 public 的、具有 public 无参构造方法的可实例化类。</p>
 *
 * <p>由于 {@link java.util.ServiceLoader} 不能直接实例化枚举，图标库通常额外导出一个枚举
 * 常量作为类型安全的 {@link IconLibrary} 句柄，由本 Provider 的 {@link #library()} 返回。
 * 例如 Ant Design 模块导出 {@code AntdIconLibrary.ANTD}，对应的 Provider 返回该枚举常量。</p>
 */
public interface IconLibraryProvider {

    /**
     * 返回要注册的图标库句柄。
     *
     * @return 非空的图标库实现；通常是一个枚举常量
     */
    IconLibrary library();
}
