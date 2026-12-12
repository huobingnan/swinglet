package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TextFieldBuilderTest {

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
    void buildsNativeTextFieldWithTextAndPlaceholder() {
        JTextField field = SwingNext.textField("初始值")
                .placeholder("请输入")
                .clearButton(true)
                .build();

        assertEquals("初始值", field.getText());
        assertEquals("请输入", field.getClientProperty(FlatClientProperties.PLACEHOLDER_TEXT));
        assertEquals(true, field.getClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON));
    }

    @Test
    void changeHandlerReceivesCurrentText() {
        AtomicReference<String> value = new AtomicReference<>();
        JTextField field = SwingNext.textField()
                .onChange(value::set)
                .build();

        field.setText("hello");

        assertEquals("hello", value.get());
    }

    @Test
    void enterHandlerIsRegistered() {
        JTextField field = SwingNext.textField()
                .onEnter(event -> {
                })
                .build();

        assertEquals(1, field.getActionListeners().length);
    }

    @Test
    void appliesLeadingAndTrailingComponents() {
        JLabel leading = SwingNext.label("￥").build();
        JButton trailing = SwingNext.button("搜索").build();

        JTextField field = SwingNext.textField()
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
        JTextField field = SwingNext.textField()
                .leadingComponent(SwingNext.label("￥"))
                .trailingComponent(SwingNext.button("搜索").ghost())
                .build();

        assertInstanceOf(JLabel.class,
                field.getClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT));
        assertInstanceOf(JButton.class,
                field.getClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT));
    }

    @Test
    void appliesLeadingAndTrailingIcons() {
        JTextField field = SwingNext.textField()
                .leadingIcon(ICON)
                .trailingIcon(ICON)
                .build();

        assertSame(ICON, field.getClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON));
        assertSame(ICON, field.getClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_ICON));
    }

    @Test
    void componentReplacesIconOnSameSide() {
        JTextField field = SwingNext.textField()
                .leadingIcon(ICON)
                .leadingComponent(SwingNext.label("￥"))
                .trailingIcon(ICON)
                .trailingComponent(SwingNext.label("CNY"))
                .build();

        assertNull(field.getClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON));
        assertNull(field.getClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_ICON));
    }

    @Test
    void appliesPadding() {
        Insets padding = new Insets(6, 8, 6, 8);

        JTextField field = SwingNext.textField()
                .padding(padding)
                .build();

        assertEquals(padding, field.getClientProperty(FlatClientProperties.TEXT_FIELD_PADDING));
    }

    @Test
    void rejectsNegativePadding() {
        assertThrows(IllegalArgumentException.class,
                () -> SwingNext.textField().padding(-1, 0, 0, 0));
    }

    @Test
    void selectAllOnFocusMapsToFlatLafPolicy() {
        JTextField always = SwingNext.textField().selectAllOnFocus(true).build();
        JTextField never = SwingNext.textField().selectAllOnFocus(false).build();

        assertEquals(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY_ALWAYS,
                always.getClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY));
        assertEquals(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY_NEVER,
                never.getClientProperty(FlatClientProperties.SELECT_ALL_ON_FOCUS_POLICY));
    }
}
