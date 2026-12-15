package buddha.swinglet.icon;

import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IconLibrariesApiTest {

    @Test
    void publicApiExposesOnlyJdkAndIconTypes() throws Exception {
        for (Class<?> type : new Class<?>[] {IconLibraries.class, IconLibrary.class}) {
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
        assertEquals(0, IconLibraries.class.getConstructors().length);
    }

    private static void assertAllowedType(Class<?> type, Method method) {
        while (type.isArray()) {
            type = type.getComponentType();
        }
        if (type.isPrimitive()) {
            return;
        }
        String name = type.getName();
        assertTrue(name.startsWith("java.") || name.startsWith("javax."),
                () -> method + " exposes non-JDK type " + name);
    }
}
