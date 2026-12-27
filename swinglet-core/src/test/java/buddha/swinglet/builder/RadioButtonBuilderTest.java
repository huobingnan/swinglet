package buddha.swinglet.builder;

import buddha.swinglet.component.SelectionValues;
import org.junit.jupiter.api.Test;

import javax.swing.JRadioButton;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadioButtonBuilderTest {

    @Test
    void buildsNativeRadioButton() {
        JRadioButton radio = new RadioButtonBuilder("男")
                .selected(true)
                .value("male")
                .build();

        assertEquals(JRadioButton.class, radio.getClass(),
                "必须返回原生 JRadioButton，不自研组件类");
        assertEquals("男", radio.getText());
        assertTrue(radio.isSelected());
        assertEquals("male", SelectionValues.valueOf(radio));
    }

    @Test
    void checkedIsAliasOfSelected() {
        JRadioButton radio = new RadioButtonBuilder("别名").checked(true).build();
        assertTrue(radio.isSelected());
    }

    @Test
    void onChangeFiresOnlyOnUserInteraction() {
        AtomicInteger counter = new AtomicInteger(-1);
        JRadioButton radio = new RadioButtonBuilder("交互")
                .onChange(selected -> counter.set(selected ? 1 : 0))
                .build();

        radio.setSelected(true);
        assertEquals(-1, counter.get(), "程序化设置不应触发回调");

        // 复位后再模拟点击，避免 doClick 的取反语义干扰断言
        radio.setSelected(false);
        assertEquals(-1, counter.get(), "程序化复位不应触发回调");

        radio.doClick();
        assertEquals(1, counter.get(), "用户点击应触发回调");
    }

    @Test
    void onChangeReportsNewState() {
        AtomicReference<Boolean> last = new AtomicReference<>();
        JRadioButton radio = new RadioButtonBuilder("状态")
                .onChange(last::set)
                .build();

        radio.doClick();
        assertEquals(Boolean.TRUE, last.get());
    }

    @Test
    void disabledOptionDisablesComponent() {
        JRadioButton radio = new RadioButtonBuilder("禁用").enabled(false).build();
        assertFalse(radio.isEnabled());
    }
}
