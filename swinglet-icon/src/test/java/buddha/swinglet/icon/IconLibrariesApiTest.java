package buddha.swinglet.icon;

import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IconLibrariesApiTest {

    private static final Set<String> ALLOWED_OWN_TYPES = Set.of(
            "buddha.swinglet.icon.IconLibrary",
            "buddha.swinglet.icon.IconLibraryProvider",
            "buddha.swinglet.icon.IconLibraries");

    @Test
    void publicApiExposesOnlyJdkAndIconContractTypes() throws Exception {
        for (Class<?> type : new Class<?>[] {
                IconLibraries.class, IconLibrary.class, IconLibraryProvider.class}) {
            for (Method method : type.getDeclaredMethods()) {
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                assertAllowedType(method.getReturnType(), method);
                for (Class<?> parameterType : method.getParameterTypes()) {
                    assertAllowedType(parameterType, method);
                }
            }
        }
        assertEquals(Icon.class, IconLibrary.class.getMethod("icon", String.class, int.class)
                .getReturnType());
        assertEquals(IconLibrary.class,
                IconLibraryProvider.class.getMethod("library").getReturnType());
        assertEquals(0, IconLibraries.class.getConstructors().length);
    }

    @Test
    void iconLibraryLookupsUseTypedLibraryHandles() throws Exception {
        for (Method method : IconLibraries.class.getDeclaredMethods()) {
            if (!Modifier.isPublic(method.getModifiers()) || method.getName().equals("libraries")) {
                continue;
            }
            assertTrue(method.getParameterCount() > 0, method.toString());
            assertEquals(IconLibrary.class, method.getParameterTypes()[0], method.toString());
        }
        Method iconNames = IconLibraries.class.getMethod("iconNames", IconLibrary.class);
        assertEquals(Set.class, iconNames.getReturnType());
        assertEquals(String.class, IconLibraries.class
                .getMethod("icon", IconLibrary.class, String.class, int.class)
                .getParameterTypes()[1]);
    }

    private static void assertAllowedType(Class<?> type, Method method) {
        while (type.isArray()) {
            type = type.getComponentType();
        }
        if (type.isPrimitive()) {
            return;
        }
        String name = type.getName();
        assertTrue(name.startsWith("java.") || name.startsWith("javax.")
                        || ALLOWED_OWN_TYPES.contains(name),
                () -> method + " exposes disallowed type " + name);
    }
}
