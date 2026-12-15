package buddha.swinglet.icon.antd;

import buddha.swinglet.icon.IconLibrary;
import buddha.swinglet.icon.IconLibraryProvider;

/**
 * 将 {@link AntdIconLibrary#ANTD} 注册为 SPI 图标库提供者。
 */
public final class AntdIconLibraryProvider implements IconLibraryProvider {

    /**
     * ServiceLoader 使用的无参构造方法。
     */
    public AntdIconLibraryProvider() {
    }

    @Override
    public IconLibrary library() {
        return AntdIconLibrary.ANTD;
    }
}
