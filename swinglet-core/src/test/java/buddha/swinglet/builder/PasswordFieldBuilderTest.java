package buddha.swinglet.builder;

import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordFieldBuilderTest {

    private static final Icon ICON = new Icon() {
        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            // 测试不需要真正绘制
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    };

    @Test
    void buildsNativePasswordFieldWithTextAndPlaceholder() {
        JPasswordField field = new PasswordFieldBuilder("secret")
                .placeholder("请输入密码")
                .clearButton(true)
                .build();

        assertEquals("secret", new String(field.getPassword()));
        assertEquals("请输入密码", field.getClientProperty(FlatClientProperties.PLACEHOLDER_TEXT));
        assertEquals(true,
                field.getClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON));
    }

    @Test
    void appliesLeadingAndTrailingComponents() {
        JLabel leading = new LabelBuilder("锁").build();
        JButton trailing = new ButtonBuilder("显示").build();

        JPasswordField field = new PasswordFieldBuilder()
                .leadingComponent(leading)
                .trailingComponent(trailing)
                .build();

        assertSame(leading,
                field.getClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT));
        assertSame(trailing,
                field.getClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT));
    }

    @Test
    void acceptsBuildersAsLeadingAndTrailingComponents() {
        JPasswordField field = new PasswordFieldBuilder()
                .leadingComponent(new LabelBuilder("锁"))
                .trailingComponent(new ButtonBuilder("显示").ghost())
                .build();

        assertInstanceOf(JLabel.class,
                field.getClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT));
        assertInstanceOf(JButton.class,
                field.getClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT));
    }

    @Test
    void appliesLeadingAndTrailingIcons() {
        JPasswordField field = new PasswordFieldBuilder()
                .leadingIcon(ICON)
                .trailingIcon(ICON)
                .build();

        assertSame(ICON, field.getClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON));
        assertSame(ICON, field.getClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_ICON));
    }

    @Test
    void appliesPaddingAndSelectAllOnFocus() {
        Insets padding = new Insets(6, 8, 6, 8);

        JPasswordField field = new PasswordFieldBuilder()
                .padding(padding)
                .selectAllOnFocus(true)
                .build();

        assertEquals(padding, field.getClientProperty(FlatClientProperties.TEXT_FIELD_PADDING));
        assertEquals(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY_ALWAYS,
                field.getClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY));
    }

    @Test
    void appliesCustomEchoChar() {
        JPasswordField field = new PasswordFieldBuilder()
                .echoChar('●')
                .build();

        assertEquals('●', field.getEchoChar());
    }

    @Test
    void mergesRevealButtonAndCapsLockIntoExistingStyle() {
        JPasswordField field = new PasswordFieldBuilder()
                .style("arc: 4")
                .showRevealButton(true)
                .showCapsLock(false)
                .build();

        String style = (String) field.getClientProperty(FlatClientProperties.STYLE);
        assertTrue(style.startsWith("arc: 4"));
        assertTrue(style.contains("showRevealButton: true"));
        assertTrue(style.contains("showCapsLock: false"));
    }

    @Test
    void regexValidationUsesPasswordValue() {
        JPasswordField field = new PasswordFieldBuilder("1234")
                .regex("\\d{4}", "请输入四位数字")
                .build();

        assertNull(field.getClientProperty(FlatClientProperties.STYLE));

        field.setText("12");

        String style = (String) field.getClientProperty(FlatClientProperties.STYLE);
        assertTrue(style.contains("borderColor: $Component.error.focusedBorderColor"));
        assertEquals("请输入四位数字", field.getToolTipText());
    }

    @Test
    void validationKeepsRevealButtonStyle() {
        JPasswordField field = new PasswordFieldBuilder("x")
                .showRevealButton(true)
                .regex("\\d+", "只能是数字")
                .build();

        String style = (String) field.getClientProperty(FlatClientProperties.STYLE);
        assertTrue(style.contains("showRevealButton: true"));
        assertTrue(style.contains("borderColor: $Component.error.focusedBorderColor"));
    }

    @Test
    void changeHandlerReceivesPasswordCharacters() {
        AtomicReference<char[]> value = new AtomicReference<>();
        JPasswordField field = new PasswordFieldBuilder()
                .onChange(value::set)
                .build();

        field.setText("abc");

        assertArrayEquals("abc".toCharArray(), value.get());
    }

    @Test
    void enterHandlerIsRegistered() {
        JPasswordField field = new PasswordFieldBuilder()
                .onEnter(event -> {
                })
                .build();

        assertEquals(1, field.getActionListeners().length);
    }
}
