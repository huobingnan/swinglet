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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void numberFieldAcceptsIntegersAndNegativeNumbers() {
        JTextField field = SwingNext.textField().number().build();

        field.setText("123");
        assertEquals("123", field.getText());

        field.setText("-45");
        assertEquals("-45", field.getText());
    }

    @Test
    void numberFieldRejectsNonNumericText() {
        JTextField field = SwingNext.textField().number().build();

        field.setText("abc");
        assertEquals("", field.getText());

        field.setText("12a");
        assertEquals("", field.getText());
    }

    @Test
    void numberFieldRejectsDecimalsWhenIntegerOnly() {
        JTextField field = SwingNext.textField().number().build();

        field.setText("12.5");
        assertEquals("", field.getText());
    }

    @Test
    void numberFieldCanDisallowNegativeNumbers() {
        JTextField field = SwingNext.textField().number(false).build();

        field.setText("-1");
        assertEquals("", field.getText());

        field.setText("1");
        assertEquals("1", field.getText());
    }

    @Test
    void numberFieldLimitsFractionDigits() {
        JTextField field = SwingNext.textField().number(2, false).build();

        field.setText("12.34");
        assertEquals("12.34", field.getText());

        // 被拒绝的编辑不会改变现有内容
        field.setText("12.345");
        assertEquals("12.34", field.getText());
    }

    @Test
    void rejectsNegativeFractionDigits() {
        assertThrows(IllegalArgumentException.class, () -> SwingNext.textField().number(-1));
    }

    @Test
    void regexValidationMarksInvalidTextAndRestoresTooltip() {
        JTextField field = SwingNext.textField("abc")
                .tooltip("原始提示")
                .style("arc: 4")
                .regex("\\d+", "只能是数字")
                .build();

        String errorStyle = (String) field.getClientProperty(FlatClientProperties.STYLE);
        assertNotNull(errorStyle);
        assertTrue(errorStyle.startsWith("arc: 4"));
        assertTrue(errorStyle.contains("borderColor: $Component.error.focusedBorderColor"));
        assertTrue(errorStyle.contains("focusedBorderColor: $Component.error.focusedBorderColor"));
        assertTrue(errorStyle.contains("focusColor: $Component.error.focusedBorderColor"));
        assertEquals("只能是数字", field.getToolTipText());
        assertEquals("只能是数字", field.getAccessibleContext().getAccessibleDescription());

        field.setText("123");

        assertEquals("arc: 4", field.getClientProperty(FlatClientProperties.STYLE));
        assertEquals("原始提示", field.getToolTipText());
        assertEquals("原始提示", field.getAccessibleContext().getAccessibleDescription());
    }

    @Test
    void regexValidationTreatsEmptyTextAsValid() {
        JTextField field = SwingNext.textField()
                .regex("\\d+", "只能是数字")
                .build();

        assertNull(field.getClientProperty(FlatClientProperties.STYLE));
    }

    @Test
    void regexValidationAcceptsPrecompiledPattern() {
        JTextField field = SwingNext.textField()
                .regex(Pattern.compile("[a-z]+"), "只能是小写字母")
                .build();

        field.setText("abc");
        assertNull(field.getClientProperty(FlatClientProperties.STYLE));

        field.setText("ABC");
        String errorStyle = (String) field.getClientProperty(FlatClientProperties.STYLE);
        assertNotNull(errorStyle);
        assertTrue(errorStyle.contains("borderColor: $Component.error.focusedBorderColor"));
    }

    @Test
    void onValidationReportsLatestResult() {
        AtomicBoolean last = new AtomicBoolean();
        List<Boolean> results = new ArrayList<>();
        JTextField field = SwingNext.textField("abc")
                .regex("\\d+", "只能是数字")
                .onValidation(results::add)
                .onValidation(last::set)
                .build();

        // 构建时只更新校验外观，不触发回调
        assertTrue(results.isEmpty());
        assertNotNull(field.getClientProperty(FlatClientProperties.STYLE));

        field.setText("123");
        assertTrue(last.get());
        assertFalse(results.isEmpty());
        assertTrue(results.get(results.size() - 1));

        field.setText("abc");
        assertFalse(last.get());
        assertFalse(results.get(results.size() - 1));
    }
}
