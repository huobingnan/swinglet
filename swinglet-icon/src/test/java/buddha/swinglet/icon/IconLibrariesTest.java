package buddha.swinglet.icon;

import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IconLibrariesTest {

    private static final Icon DUMMY_ICON = new Icon() {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
        }

        @Override
        public int getIconWidth() {
            return 1;
        }

        @Override
        public int getIconHeight() {
            return 1;
        }
    };

    @Test
    void discoversServiceProviderAndCreatesIcons() {
        List<String> libraries = IconLibraries.libraries();
        assertTrue(libraries.contains("test"));
        assertEquals(Set.of("solid"), IconLibraries.iconNames("test"));

        Icon defaultSize = IconLibraries.icon("test", "solid");
        Icon size24 = IconLibraries.icon("test", "solid", 24);
        Icon size16 = IconLibraries.icon("test", "solid", 16);

        assertEquals(size24.getIconWidth(), defaultSize.getIconWidth());
        assertTrue(size16.getIconWidth() < defaultSize.getIconWidth());
        assertFalse(defaultSize.getClass().getName().startsWith("com.formdev"));
    }

    @Test
    void facadeRejectsUnknownLibrariesIconsAndInvalidSize() {
        assertThrows(NullPointerException.class, () -> IconLibraries.icon(null, "solid"));
        assertThrows(NullPointerException.class, () -> IconLibraries.icon("test", null));
        assertThrows(NullPointerException.class, () -> IconLibraries.iconNames(null));
        assertThrows(IllegalArgumentException.class, () -> IconLibraries.icon("missing", "solid"));
        assertThrows(IllegalArgumentException.class, () -> IconLibraries.icon("test", "missing"));
        assertThrows(IllegalArgumentException.class,
                () -> IconLibraries.iconNames("missing"));
        assertThrows(IllegalArgumentException.class, () -> IconLibraries.icon("test", "solid", 0));
    }

    @Test
    void registrySortsLibrariesAndIconNames() {
        IconLibraryRegistry registry = new IconLibraryRegistry(List.of(
                fake("zeta", Set.of("two", "one"), (name, size) -> DUMMY_ICON),
                fake("alpha", Set.of("single"), (name, size) -> DUMMY_ICON)));

        assertEquals(List.of("alpha", "zeta"), registry.libraryIds());
        assertEquals(List.of("one", "two"), List.copyOf(registry.iconNames("zeta")));
    }

    @Test
    void registryUsesDefaultSizeAndDelegatesLookup() {
        int[] requestedSize = {-1};
        IconLibraryRegistry registry = new IconLibraryRegistry(List.of(
                fake("alpha", Set.of("single"), (name, size) -> {
                    requestedSize[0] = size;
                    return DUMMY_ICON;
                })));

        registry.icon("alpha", "single");

        assertEquals(24, requestedSize[0]);
        assertThrows(IllegalArgumentException.class,
                () -> registry.icon("alpha", "missing", 16));
        assertThrows(IllegalArgumentException.class,
                () -> registry.icon("alpha", "single", -1));
    }

    @Test
    void registryRejectsDuplicateAndInvalidMetadata() {
        assertThrows(IllegalStateException.class, () -> new IconLibraryRegistry(List.of(
                fake("same", Set.of("a"), (name, size) -> DUMMY_ICON),
                fake("same", Set.of("b"), (name, size) -> DUMMY_ICON))));
        assertThrows(IllegalStateException.class, () -> new IconLibraryRegistry(List.of(
                fake("", Set.of("a"), (name, size) -> DUMMY_ICON))));
        assertThrows(IllegalStateException.class, () -> new IconLibraryRegistry(List.of(
                fake(null, Set.of("a"), (name, size) -> DUMMY_ICON))));
        assertThrows(IllegalStateException.class, () -> new IconLibraryRegistry(List.of(
                fake("lib", null, (name, size) -> DUMMY_ICON))));
        assertThrows(IllegalStateException.class, () -> new IconLibraryRegistry(List.of(
                fake("lib", Set.of("a", " "), (name, size) -> DUMMY_ICON))));
        assertThrows(IllegalStateException.class, () -> new IconLibraryRegistry(List.of(
                new IconLibrary() {
                    @Override
                    public String id() {
                        throw new IllegalStateException("boom");
                    }

                    @Override
                    public Set<String> iconNames() {
                        return Set.of();
                    }

                    @Override
                    public Icon icon(String name, int size) {
                        return DUMMY_ICON;
                    }
                })));
    }

    @Test
    void registrySnapshotsNamesAndRejectsNullIconResults() {
        Set<String> mutable = new TreeSet<>(Set.of("a"));
        IconLibraryRegistry registry = new IconLibraryRegistry(List.of(
                fake("lib", mutable, (name, size) -> DUMMY_ICON)));
        mutable.add("later");

        assertEquals(Set.of("a"), registry.iconNames("lib"));

        IconLibraryRegistry nullResult = new IconLibraryRegistry(List.of(
                fake("null", Set.of("a"), (name, size) -> null)));
        assertThrows(IllegalStateException.class, () -> nullResult.icon("null", "a"));
    }

    private static IconLibrary fake(
            String id, Set<String> names, BiFunction<String, Integer, Icon> iconFactory) {
        return new IconLibrary() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public Set<String> iconNames() {
                return names;
            }

            @Override
            public Icon icon(String name, int size) {
                return iconFactory.apply(name, size);
            }
        };
    }
}
