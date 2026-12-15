package buddha.swinglet;

import buddha.swinglet.icon.IconLibrary;
import buddha.swinglet.icon.antd.AntdIcons;
import buddha.swinglet.icon.antd.AntdIconLibrary;
import com.formdev.flatlaf.util.UIScale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.Icon;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingletIconTest {

    @Test
    void discoversIconLibrariesAndCreatesIcons() {
        List<IconLibrary> libraries = Swinglet.iconLibraries();
        Set<String> names = Swinglet.iconNames(AntdIconLibrary.ANTD);

        assertTrue(libraries.contains(AntdIconLibrary.ANTD));
        assertEquals(698, names.size());
        assertTrue(names.contains("home-outlined"));
        assertTrue(names.contains("star-filled"));

        Icon icon = Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", 16);
        Icon typed = AntdIcons.Outlined.HOME.icon(16);
        assertEquals(typed.getIconWidth(), icon.getIconWidth());
        assertEquals(typed.getIconHeight(), icon.getIconHeight());
        assertEquals(Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", 24).getIconWidth(),
                Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined").getIconWidth());
    }

    @Test
    void iconLookupRequiresTypedRegisteredHandle() {
        IconLibrary unregistered = new IconLibrary() {
            @Override
            public String id() {
                return "missing";
            }

            @Override
            public Set<String> iconNames() {
                return Set.of("home-outlined");
            }

            @Override
            public Icon icon(String name, int size) {
                throw new UnsupportedOperationException();
            }
        };

        assertThrows(IllegalArgumentException.class, () -> Swinglet.icon(unregistered, "home-outlined"));
        assertThrows(IllegalArgumentException.class, () -> Swinglet.iconNames(unregistered));
        assertThrows(IllegalArgumentException.class, () -> Swinglet.icon(AntdIconLibrary.ANTD, "missing"));
        assertThrows(IllegalArgumentException.class,
                () -> Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", 0));
        assertThrows(IllegalArgumentException.class,
                () -> Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", -2));
        assertThrows(NullPointerException.class, () -> Swinglet.icon(null, "home-outlined"));
        assertThrows(NullPointerException.class, () -> Swinglet.icon(AntdIconLibrary.ANTD, null));
    }

    @Test
    void iconLookupsNoLongerAcceptStringLibraryIds() throws Exception {
        assertThrows(NoSuchMethodException.class,
                () -> Swinglet.class.getMethod("icon", String.class, String.class));
        assertThrows(NoSuchMethodException.class,
                () -> Swinglet.class.getMethod("icon", String.class, String.class, int.class));
        assertThrows(NoSuchMethodException.class,
                () -> Swinglet.class.getMethod("iconNames", String.class));
        assertEquals(IconLibrary.class,
                Swinglet.class.getMethod("icon", IconLibrary.class, String.class)
                        .getParameterTypes()[0]);
    }

    @Test
    void createsSvgIconsFromResourceUrlAndFile(@TempDir Path tempDir) throws Exception {
        Icon resource = Swinglet.svg("svgs/sample.svg");
        Icon resizedResource = Swinglet.svg("/svgs/sample.svg", 32, 32);
        Path file = copyResource("svgs/sample.svg", tempDir.resolve("sample.svg"));
        Icon fileIcon = Swinglet.svg(file);
        Icon resizedFile = Swinglet.svg(file, 32, 32);
        Icon urlIcon = Swinglet.svg(file.toUri().toURL());
        Icon resizedUrl = Swinglet.svg(file.toUri().toURL(), 32, 32);

        assertEquals(UIScale.scale(24), resource.getIconWidth());
        assertEquals(UIScale.scale(32), resizedResource.getIconWidth());
        assertEquals(UIScale.scale(24), fileIcon.getIconWidth());
        assertEquals(UIScale.scale(32), resizedFile.getIconWidth());
        assertEquals(UIScale.scale(24), urlIcon.getIconWidth());
        assertEquals(UIScale.scale(32), resizedUrl.getIconWidth());
        assertEquals(UIScale.scale(32), resizedUrl.getIconHeight());
    }

    @Test
    void rejectsMissingSvgSource(@TempDir Path tempDir) throws Exception {
        assertThrows(IllegalArgumentException.class, () -> Swinglet.svg("svgs/missing.svg"));
        assertThrows(IllegalArgumentException.class, () -> Swinglet.svg(tempDir.resolve("missing.svg")));
        assertThrows(IllegalArgumentException.class,
                () -> Swinglet.svg(tempDir.resolve("missing.svg").toUri().toURL()));
    }

    @Test
    void iconMethodsExposeStandardTypes() {
        for (Method method : Swinglet.class.getDeclaredMethods()) {
            String name = method.getName();
            if (!Modifier.isPublic(method.getModifiers())
                    || !(name.equals("icon") || name.equals("svg")
                    || name.equals("iconLibraries") || name.equals("iconNames"))) {
                continue;
            }
            assertIconApiType(method.getReturnType(), method);
            for (Class<?> parameterType : method.getParameterTypes()) {
                assertIconApiType(parameterType, method);
            }
        }
    }

    private static void assertIconApiType(Class<?> type, Method method) {
        if (type.isPrimitive()) {
            return;
        }
        String name = type.getName();
        assertTrue(name.startsWith("java.") || name.startsWith("javax.")
                        || name.equals("buddha.swinglet.icon.IconLibrary"),
                () -> method + " exposes non-JDK type " + name);
    }

    private static Path copyResource(String resource, Path target) throws IOException {
        try (InputStream input = SwingletIconTest.class.getResourceAsStream("/" + resource)) {
            if (input == null) {
                throw new IOException("Missing test resource: " + resource);
            }
            Files.copy(input, target);
            return target;
        }
    }
}
