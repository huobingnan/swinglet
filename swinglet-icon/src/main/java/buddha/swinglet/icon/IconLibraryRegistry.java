package buddha.swinglet.icon;

import javax.swing.Icon;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeSet;

/**
 * 图标库提供者的校验、索引和查询实现。
 */
final class IconLibraryRegistry {

    static final int DEFAULT_ICON_SIZE = 24;

    private final Map<String, IconLibrary> libraries;
    private final Map<String, Set<String>> iconNames;

    IconLibraryRegistry(Iterable<IconLibrary> providers) {
        Map<String, RegisteredLibrary> byId = new HashMap<>();
        for (IconLibrary provider : providers) {
            Objects.requireNonNull(provider, "provider");
            String providerClass = provider.getClass().getName();
            String id = requireId(provider, providerClass);
            RegisteredLibrary existing = byId.get(id);
            if (existing != null) {
                throw new IllegalStateException("Duplicate icon library id '" + id + "': "
                        + existing.provider().getClass().getName() + " and " + providerClass);
            }
            Set<String> names = readIconNames(provider, providerClass);
            byId.put(id, new RegisteredLibrary(id, provider, names));
        }

        List<RegisteredLibrary> sorted = new ArrayList<>(byId.values());
        sorted.sort(Comparator.comparing(RegisteredLibrary::id));
        Map<String, IconLibrary> ordered = new LinkedHashMap<>();
        Map<String, Set<String>> orderedNames = new LinkedHashMap<>();
        for (RegisteredLibrary library : sorted) {
            ordered.put(library.id(), library.provider());
            orderedNames.put(library.id(), library.names());
        }
        libraries = Collections.unmodifiableMap(ordered);
        iconNames = Collections.unmodifiableMap(orderedNames);
    }

    static IconLibraryRegistry discover() {
        List<IconLibrary> providers = new ArrayList<>();
        try {
            for (IconLibrary provider : ServiceLoader.load(IconLibrary.class)) {
                providers.add(provider);
            }
        } catch (ServiceConfigurationError ex) {
            throw new IllegalStateException("Failed to load icon library providers", ex);
        }
        return new IconLibraryRegistry(providers);
    }

    List<String> libraryIds() {
        return List.copyOf(libraries.keySet());
    }

    Set<String> iconNames(String library) {
        Objects.requireNonNull(library, "library");
        return requireLibrary(library).names;
    }

    Icon icon(String library, String name) {
        return icon(library, name, DEFAULT_ICON_SIZE);
    }

    Icon icon(String library, String name, int size) {
        Objects.requireNonNull(library, "library");
        Objects.requireNonNull(name, "name");
        if (size <= 0) {
            throw new IllegalArgumentException("Icon size must be positive: " + size);
        }
        LibraryEntry entry = requireLibrary(library);
        if (!entry.names().contains(name)) {
            throw new IllegalArgumentException(
                    "Unknown icon '" + name + "' in library '" + library + "'");
        }
        Icon icon = entry.provider().icon(name, size);
        if (icon == null) {
            throw new IllegalStateException("Icon library '" + library + "' returned null for '"
                    + name + "'");
        }
        return icon;
    }

    private LibraryEntry requireLibrary(String library) {
        LibraryEntry entry = entry(library);
        if (entry == null) {
            throw new IllegalArgumentException("Unknown icon library '" + library
                    + "' (available: " + libraryIds() + ")");
        }
        return entry;
    }

    private LibraryEntry entry(String library) {
        IconLibrary provider = libraries.get(library);
        if (provider == null) {
            return null;
        }
        return new LibraryEntry(provider, iconNames.get(library));
    }

    private static String requireId(IconLibrary provider, String providerClass) {
        String id;
        try {
            id = provider.id();
        } catch (RuntimeException ex) {
            throw new IllegalStateException(
                    "Icon library provider " + providerClass + " failed to return id", ex);
        }
        if (id == null || id.isBlank()) {
            throw new IllegalStateException(
                    "Icon library provider " + providerClass + " has a blank id");
        }
        return id;
    }

    private static Set<String> readIconNames(IconLibrary provider, String providerClass) {
        Set<String> names;
        try {
            names = provider.iconNames();
        } catch (RuntimeException ex) {
            throw new IllegalStateException(
                    "Icon library provider " + providerClass + " failed to return icon names", ex);
        }
        if (names == null) {
            throw new IllegalStateException(
                    "Icon library provider " + providerClass + " returned null icon names");
        }
        Set<String> copy = new TreeSet<>();
        for (String name : names) {
            if (name == null || name.isBlank()) {
                throw new IllegalStateException("Icon library provider " + providerClass
                        + " contains a blank icon name");
            }
            copy.add(name);
        }
        return Collections.unmodifiableSet(copy);
    }

    private record LibraryEntry(IconLibrary provider, Set<String> names) {
    }

    private record RegisteredLibrary(String id, IconLibrary provider, Set<String> names) {
    }
}
