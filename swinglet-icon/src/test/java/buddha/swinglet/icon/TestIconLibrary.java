package buddha.swinglet.icon;

import javax.swing.Icon;
import java.util.Set;

/**
 * 测试用图标库句柄。
 */
public enum TestIconLibrary implements IconLibrary {
    TEST;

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
                "svgs/solid.svg", size, size, TestIconLibrary.class.getClassLoader());
    }
}
