package buddha.swinglet.icon.antd;

import buddha.swinglet.icon.IconLibrary;

import javax.swing.Icon;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Ant Design Icons 的图标库 SPI 提供者。
 *
 * <p>库标识为 {@code antd}；每个 Outlined 图标的名称后缀为 {@code -outlined}，每个 Filled
 * 图标的名称后缀为 {@code -filled}，例如 {@code home-outlined}、{@code star-filled}。</p>
 */
public final class AntdIconLibrary implements IconLibrary {

    /** SPI 库标识。 */
    public static final String ID = "antd";

    private static final Map<String, IconRef> ICONS = buildIcons();

    /**
     * ServiceLoader 使用的无参构造方法。
     */
    public AntdIconLibrary() {
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public Set<String> iconNames() {
        return ICONS.keySet();
    }

    @Override
    public Icon icon(String name, int size) {
        Objects.requireNonNull(name, "name");
        IconRef icon = ICONS.get(name);
        if (icon == null) {
            throw new IllegalArgumentException("Unknown Ant Design icon: " + name);
        }
        return AntdIconSupport.load(icon.style(), icon.sourceName(), size);
    }

    private static Map<String, IconRef> buildIcons() {
        Map<String, IconRef> icons = new TreeMap<>();
        for (AntdIcons.Outlined icon : AntdIcons.Outlined.values()) {
            icons.put(icon.sourceName() + "-outlined",
                    new IconRef("outlined", icon.sourceName()));
        }
        for (AntdIcons.Filled icon : AntdIcons.Filled.values()) {
            icons.put(icon.sourceName() + "-filled",
                    new IconRef("filled", icon.sourceName()));
        }
        return Collections.unmodifiableMap(icons);
    }

    private record IconRef(String style, String sourceName) {
    }
}
