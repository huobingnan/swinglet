package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.Test;

import javax.swing.JTextField;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextFieldBuilderTest {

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
}
