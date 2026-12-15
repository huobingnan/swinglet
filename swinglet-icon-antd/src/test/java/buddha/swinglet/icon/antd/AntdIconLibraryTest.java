package buddha.swinglet.icon.antd;

import buddha.swinglet.icon.IconLibraries;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AntdIconLibraryTest {

    @Test
    void providerIsDiscoveredAndReturnsTypedHandle() {
        AntdIconLibraryProvider provider = new AntdIconLibraryProvider();

        assertTrue(IconLibraries.libraries().contains(AntdIconLibrary.ANTD));
        assertSame(AntdIconLibrary.ANTD, provider.library());
        assertEquals("antd", AntdIconLibrary.ANTD.id());
        assertTrue(IconLibraries.iconNames(AntdIconLibrary.ANTD).containsAll(
                List.of("home-outlined", "star-filled", "star-outlined")));
        assertEquals(AntdIconLibrary.ANTD.iconNames(),
                IconLibraries.iconNames(AntdIconLibrary.ANTD));
    }

    @Test
    void providerCoversEveryTypedIcon() {
        Set<String> names = AntdIconLibrary.ANTD.iconNames();

        assertEquals(698, names.size());
        for (AntdIcons.Outlined icon : AntdIcons.Outlined.values()) {
            String name = icon.sourceName() + "-outlined";
            assertTrue(names.contains(name), name);
            Icon typed = icon.icon(16);
            Icon fromLibrary = AntdIconLibrary.ANTD.icon(name, 16);
            assertEquals(typed.getIconWidth(), fromLibrary.getIconWidth(), name);
            assertEquals(typed.getIconHeight(), fromLibrary.getIconHeight(), name);
        }
        for (AntdIcons.Filled icon : AntdIcons.Filled.values()) {
            String name = icon.sourceName() + "-filled";
            assertTrue(names.contains(name), name);
            Icon typed = icon.icon(16);
            Icon fromLibrary = AntdIconLibrary.ANTD.icon(name, 16);
            assertEquals(typed.getIconWidth(), fromLibrary.getIconWidth(), name);
            assertEquals(typed.getIconHeight(), fromLibrary.getIconHeight(), name);
        }
    }

    @Test
    void facadeCreatesAntdIconsWithTypedHandle() {
        Icon icon = IconLibraries.icon(AntdIconLibrary.ANTD, "home-outlined", 16);
        Icon defaultSize = IconLibraries.icon(AntdIconLibrary.ANTD, "home-outlined");
        Icon typed = AntdIcons.Outlined.HOME.icon(16);

        assertEquals(typed.getIconWidth(), icon.getIconWidth());
        assertEquals(typed.getIconHeight(), icon.getIconHeight());
        assertEquals(IconLibraries.icon(AntdIconLibrary.ANTD, "home-outlined", 24).getIconWidth(),
                defaultSize.getIconWidth());
        assertFalse(icon.getClass().getName().startsWith("com.formdev"));
    }

    @Test
    void libraryRejectsUnknownNamesAndInvalidSize() {
        AntdIconLibrary library = AntdIconLibrary.ANTD;

        assertThrows(NullPointerException.class, () -> library.icon(null, 16));
        assertThrows(IllegalArgumentException.class, () -> library.icon("missing", 16));
        assertThrows(IllegalArgumentException.class, () -> library.icon("home", 16));
        assertThrows(IllegalArgumentException.class, () -> library.icon("home-outlined", 0));
        assertThrows(IllegalArgumentException.class, () -> library.icon("home-filled", -4));
    }
}
