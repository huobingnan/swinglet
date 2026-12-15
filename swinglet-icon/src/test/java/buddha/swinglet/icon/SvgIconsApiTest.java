package buddha.swinglet.icon;

import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SvgIconsApiTest {

    @Test
    void publicApiExposesOnlyStandardJavaAndIconTypes() {
        for (Method method : SvgIcons.class.getDeclaredMethods()) {
            if (!Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            assertStandardType(method.getReturnType(), method.toString());
            for (Class<?> parameterType : method.getParameterTypes()) {
                assertStandardType(parameterType, method.toString());
            }
        }
        assertEquals(0, SvgIcons.class.getConstructors().length);
    }

    @Test
    void returnedIconRuntimeTypeDoesNotExposeSvgImplementationTypes() throws Exception {
        Icon icon = SvgIcons.resource("svgs/solid.svg");
        Class<?> type = icon.getClass();
        Class<?> adapter = Class.forName("buddha.swinglet.icon.SvgIconAdapter");

        assertFalse(Modifier.isPublic(type.getModifiers()));
        assertFalse(ImageIcon.class.isAssignableFrom(type));
        assertEquals(Object.class, type.getSuperclass());
        assertEquals(Set.of(Icon.class), Set.of(type.getInterfaces()));
        assertFalse(Modifier.isPublic(adapter.getModifiers()));
        assertTrue(Icon.class.isAssignableFrom(adapter));
    }

    private static void assertStandardType(Class<?> type, String method) {
        if (type.isPrimitive()) {
            return;
        }
        String name = type.getName();
        assertTrue(
                name.startsWith("java.") || name.startsWith("javax."),
                () -> method + " exposes non-JDK type " + name);
    }
}
