package buddha.swinglet.icon.antd;

import buddha.swinglet.icon.IconLibraries;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AntdIconLibraryTest {

    @Test
    void providerIsDiscoveredByServiceLoader() {
        AntdIconLibrary provider = new AntdIconLibrary();

        assertTrue(IconLibraries.libraries().contains("antd"));
        assertEquals("antd", provider.id());
        assertTrue(IconLibraries.iconNames("antd").containsAll(
                List.of("home-outlined", "star-filled", "star-outlined")));
        assertEquals(provider.iconNames(), IconLibraries.iconNames("antd"));
    }

    @Test
    void providerCoversEveryTypedIcon() {
        AntdIconLibrary provider = new AntdIconLibrary();
        Set<String> names = provider.iconNames();

        assertEquals(698, names.size());
        for (AntdIcons.Outlined icon : AntdIcons.Outlined.values()) {
            String name = icon.sourceName() + "-outlined";
            assertTrue(names.contains(name), name);
            Icon typed = icon.icon(16);
            Icon fromProvider = provider.icon(name, 16);
            assertEquals(typed.getIconWidth(), fromProvider.getIconWidth(), name);
            assertEquals(typed.getIconHeight(), fromProvider.getIconHeight(), name);
        }
        for (AntdIcons.Filled icon : AntdIcons.Filled.values()) {
            String name = icon.sourceName() + "-filled";
            assertTrue(names.contains(name), name);
            Icon typed = icon.icon(16);
            Icon fromProvider = provider.icon(name, 16);
            assertEquals(typed.getIconWidth(), fromProvider.getIconWidth(), name);
            assertEquals(typed.getIconHeight(), fromProvider.getIconHeight(), name);
        }
    }

    @Test
    void facadeCreatesAntdIconsByProviderName() {
        Icon icon = IconLibraries.icon("antd", "home-outlined", 16);
        Icon defaultSize = IconLibraries.icon("antd", "home-outlined");
        Icon typed = AntdIcons.Outlined.HOME.icon(16);

        assertEquals(typed.getIconWidth(), icon.getIconWidth());
        assertEquals(typed.getIconHeight(), icon.getIconHeight());
        assertEquals(IconLibraries.icon("antd", "home-outlined", 24).getIconWidth(),
                defaultSize.getIconWidth());
        assertFalse(icon.getClass().getName().startsWith("com.formdev"));
    }

    @Test
    void providerRejectsUnknownNamesAndInvalidSize() {
        AntdIconLibrary provider = new AntdIconLibrary();

        assertThrows(NullPointerException.class, () -> provider.icon(null, 16));
        assertThrows(IllegalArgumentException.class, () -> provider.icon("missing", 16));
        assertThrows(IllegalArgumentException.class, () -> provider.icon("home", 16));
        assertThrows(IllegalArgumentException.class,
                () -> provider.icon("home-outlined", 0));
        assertThrows(IllegalArgumentException.class,
                () -> provider.icon("home-filled", -4));
    }
}
