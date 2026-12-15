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
 * 图标库句柄的校验、索引和查询实现。
 */
final class IconLibraryRegistry {

    static final int DEFAULT_ICON_SIZE = 24;

    private final Map<String, RegisteredLibrary> byId;
    private final List<IconLibrary> libraries;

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
        Map<String, RegisteredLibrary> ordered = new LinkedHashMap<>();
        List<IconLibrary> handles = new ArrayList<>(sorted.size());
        for (RegisteredLibrary library : sorted) {
            ordered.put(library.id(), library);
            handles.add(library.provider());
        }
        this.byId = Collections.unmodifiableMap(ordered);
        libraries = List.copyOf(handles);
    }

    static IconLibraryRegistry discover() {
        List<IconLibraryProvider> providers = new ArrayList<>();
        try {
            for (IconLibraryProvider provider : ServiceLoader.load(IconLibraryProvider.class)) {
                providers.add(provider);
            }
        } catch (ServiceConfigurationError ex) {
            throw new IllegalStateException("Failed to load icon library providers", ex);
        }
        return fromProviders(providers);
    }

    static IconLibraryRegistry fromProviders(Iterable<IconLibraryProvider> providers) {
        List<IconLibrary> libraries = new ArrayList<>();
        for (IconLibraryProvider provider : providers) {
            Objects.requireNonNull(provider, "provider");
            IconLibrary library;
            try {
                library = provider.library();
            } catch (RuntimeException ex) {
                throw new IllegalStateException("Icon library provider "
                        + provider.getClass().getName() + " failed to return a library", ex);
            }
            if (library == null) {
                throw new IllegalStateException("Icon library provider "
                        + provider.getClass().getName() + " returned null library");
            }
            libraries.add(library);
        }
        return new IconLibraryRegistry(libraries);
    }

    List<IconLibrary> libraries() {
        return libraries;
    }

    Set<String> iconNames(IconLibrary library) {
        return requireLibrary(library).names();
    }

    Icon icon(IconLibrary library, String name) {
        return icon(library, name, DEFAULT_ICON_SIZE);
    }

    Icon icon(IconLibrary library, String name, int size) {
        Objects.requireNonNull(library, "library");
        Objects.requireNonNull(name, "name");
        if (size <= 0) {
            throw new IllegalArgumentException("Icon size must be positive: " + size);
        }
        RegisteredLibrary entry = requireLibrary(library);
        if (!entry.names().contains(name)) {
            throw new IllegalArgumentException(
                    "Unknown icon '" + name + "' in library '" + entry.id() + "'");
        }
        Icon icon = entry.provider().icon(name, size);
        if (icon == null) {
            throw new IllegalStateException("Icon library '" + entry.id() + "' returned null for '"
                    + name + "'");
        }
        return icon;
    }

    private RegisteredLibrary requireLibrary(IconLibrary library) {
        Objects.requireNonNull(library, "library");
        String id = library.id();
        RegisteredLibrary registered = id == null ? null : byId.get(id);
        if (registered == null) {
            throw new IllegalArgumentException("Icon library '" + id
                    + "' is not registered (available: " + List.copyOf(byId.keySet()) + ")");
        }
        return registered;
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

    private record RegisteredLibrary(String id, IconLibrary provider, Set<String> names) {
    }
}
