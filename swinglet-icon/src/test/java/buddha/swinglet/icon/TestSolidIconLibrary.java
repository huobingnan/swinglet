package buddha.swinglet.icon;

import javax.swing.Icon;
import java.util.Set;

/**
 * 测试用图标库提供者，由 {@code META-INF/services} 注册。
 */
public final class TestSolidIconLibrary implements IconLibrary {

    @Override
    public String id() {
        return "test";
    }

    @Override
    public Set<String> iconNames() {
        return Set.of("solid");
    }

    @Override
    public Icon icon(String name, int size) {
        if (!"solid".equals(name)) {
            throw new IllegalArgumentException("Unknown icon: " + name);
        }
        return SvgIcons.resource(
                "svgs/solid.svg", size, size, TestSolidIconLibrary.class.getClassLoader());
    }
}
