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
    void discoversServiceProviderAndCreatesIconsWithTypedHandle() {
        List<IconLibrary> libraries = IconLibraries.libraries();
        assertTrue(libraries.contains(TestIconLibrary.TEST));
        assertEquals(Set.of("solid"), IconLibraries.iconNames(TestIconLibrary.TEST));

        Icon defaultSize = IconLibraries.icon(TestIconLibrary.TEST, "solid");
        Icon size24 = IconLibraries.icon(TestIconLibrary.TEST, "solid", 24);
        Icon size16 = IconLibraries.icon(TestIconLibrary.TEST, "solid", 16);

        assertEquals(size24.getIconWidth(), defaultSize.getIconWidth());
        assertTrue(size16.getIconWidth() < defaultSize.getIconWidth());
        assertFalse(defaultSize.getClass().getName().startsWith("com.formdev"));
    }

    @Test
    void facadeRejectsUnregisteredAndUnknownHandlesAndInvalidSize() {
        IconLibrary unregistered = fake("unregistered", Set.of("solid"), (name, size) -> DUMMY_ICON);

        assertThrows(NullPointerException.class, () -> IconLibraries.icon(null, "solid"));
        assertThrows(NullPointerException.class, () -> IconLibraries.icon(TestIconLibrary.TEST, null));
        assertThrows(NullPointerException.class, () -> IconLibraries.iconNames(null));
        assertThrows(IllegalArgumentException.class, () -> IconLibraries.icon(unregistered, "solid"));
        assertThrows(IllegalArgumentException.class, () -> IconLibraries.iconNames(unregistered));
        assertThrows(IllegalArgumentException.class,
                () -> IconLibraries.icon(TestIconLibrary.TEST, "missing"));
        assertThrows(IllegalArgumentException.class,
                () -> IconLibraries.icon(TestIconLibrary.TEST, "solid", 0));
    }

    @Test
    void registrySortsLibrariesAndIconNames() {
        IconLibrary zeta = fake("zeta", Set.of("two", "one"), (name, size) -> DUMMY_ICON);
        IconLibrary alpha = fake("alpha", Set.of("single"), (name, size) -> DUMMY_ICON);
        IconLibraryRegistry registry = new IconLibraryRegistry(List.of(zeta, alpha));

        assertEquals(List.of(alpha, zeta), registry.libraries());
        assertEquals(List.of("one", "two"), List.copyOf(registry.iconNames(zeta)));
    }

    @Test
    void registryUsesDefaultSizeAndDelegatesLookup() {
        int[] requestedSize = {-1};
        IconLibrary alpha = fake("alpha", Set.of("single"), (name, size) -> {
            requestedSize[0] = size;
            return DUMMY_ICON;
        });
        IconLibrary unregistered = fake("missing", Set.of("single"), (name, size) -> DUMMY_ICON);
        IconLibraryRegistry registry = new IconLibraryRegistry(List.of(alpha));

        registry.icon(alpha, "single");

        assertEquals(24, requestedSize[0]);
        assertThrows(IllegalArgumentException.class, () -> registry.icon(alpha, "missing", 16));
        assertThrows(IllegalArgumentException.class, () -> registry.icon(alpha, "single", -1));
        assertThrows(IllegalArgumentException.class,
                () -> registry.icon(unregistered, "single", 16));
        assertThrows(IllegalArgumentException.class, () -> registry.iconNames(unregistered));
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
    void providerFactoryRejectsInvalidProviders() {
        IconLibraryProvider nullLibrary = () -> null;
        IconLibraryProvider throwingProvider = () -> {
            throw new IllegalStateException("boom");
        };
        IconLibraryProvider valid = () -> TestIconLibrary.TEST;

        assertThrows(IllegalStateException.class,
                () -> IconLibraryRegistry.fromProviders(List.of(nullLibrary)));
        assertThrows(IllegalStateException.class,
                () -> IconLibraryRegistry.fromProviders(List.of(throwingProvider)));
        assertEquals(List.of(TestIconLibrary.TEST),
                IconLibraryRegistry.fromProviders(List.of(valid)).libraries());
    }

    @Test
    void registrySnapshotsNamesAndRejectsNullIconResults() {
        Set<String> mutable = new TreeSet<>(Set.of("a"));
        IconLibrary library = fake("lib", mutable, (name, size) -> DUMMY_ICON);
        IconLibraryRegistry registry = new IconLibraryRegistry(List.of(library));
        mutable.add("later");

        assertEquals(Set.of("a"), registry.iconNames(library));

        IconLibrary nullResult = fake("null", Set.of("a"), (name, size) -> null);
        IconLibraryRegistry nullRegistry = new IconLibraryRegistry(List.of(nullResult));
        assertThrows(IllegalStateException.class, () -> nullRegistry.icon(nullResult, "a"));
    }

    @Test
    void librariesListIsUnmodifiable() {
        assertTrue(IconLibraries.libraries().contains(TestIconLibrary.TEST));
        assertThrows(UnsupportedOperationException.class,
                () -> IconLibraries.libraries().add(null));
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
