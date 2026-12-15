package buddha.swinglet.icon.antd;

import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AntdIconsApiTest {

    private static final Set<String> FORBIDDEN_PREFIXES = Set.of(
            "com.formdev.", "com.github.weisj.", "buddha.swinglet.icon.SvgIcons");

    @Test
    void catalogTypesExposeOnlyStandardIconApi() throws Exception {
        for (Class<?> type : new Class<?>[] {
                AntdIcons.class, AntdIcons.Outlined.class, AntdIcons.Filled.class}) {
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
        for (Class<?> style : new Class<?>[] {AntdIcons.Outlined.class, AntdIcons.Filled.class}) {
            Method iconMethod = style.getMethod("icon", int.class);
            assertEquals(Icon.class, iconMethod.getReturnType());
            assertEquals(Icon.class, style.getMethod("icon").getReturnType());
        }
        assertTrue(Modifier.isPrivate(
                AntdIcons.class.getDeclaredConstructors()[0].getModifiers()));
        assertFalse(Modifier.isPublic(AntdIcons.Outlined.HOME.icon().getClass().getModifiers()));
    }

    private static void assertAllowedType(Class<?> type, Method method) {
        while (type.isArray()) {
            type = type.getComponentType();
        }
        if (type.isPrimitive()) {
            return;
        }
        String name = type.getName();
        assertTrue(name.startsWith("java.")
                        || name.startsWith("javax.")
                        || name.startsWith("buddha.swinglet.icon.antd.AntdIcons"),
                () -> method + " exposes disallowed type " + name);
        for (String forbidden : FORBIDDEN_PREFIXES) {
            assertFalse(name.startsWith(forbidden),
                    () -> method + " exposes disallowed type " + name);
        }
    }
}
