package buddha.swinglet.builder;

import buddha.swinglet.component.RadioOption;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import javax.swing.JRadioButton;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadioGroupBuilderTest {

    @Test
    void buildsPanelWithNativeRadioButtons() {
        JPanel group = new RadioGroupBuilder()
                .options(List.of(
                        RadioOption.of("male", "男"),
                        RadioOption.of("female", "女")))
                .build();

        assertEquals(JPanel.class, group.getClass(), "分组返回原生 JPanel");
        assertEquals(2, group.getComponentCount());
        assertEquals("男", ((JRadioButton) group.getComponent(0)).getText());
    }

    @Test
    void matchesInitialValueByIdentityNotIndex() {
        JPanel group = new RadioGroupBuilder()
                .options(List.of(
                        RadioOption.of("male", "男"),
                        RadioOption.of("female", "女")))
                .value("female")
                .build();

        assertFalse(((JRadioButton) group.getComponent(0)).isSelected());
        assertTrue(((JRadioButton) group.getComponent(1)).isSelected(),
                "应按 value 匹配，而不是下标");
    }

    @Test
    void optionsAreMutuallyExclusive() {
        JPanel group = new RadioGroupBuilder()
                .options(List.of(
                        RadioOption.of("male", "男"),
                        RadioOption.of("female", "女")))
                .value("male")
                .build();

        JRadioButton first = (JRadioButton) group.getComponent(0);
        JRadioButton second = (JRadioButton) group.getComponent(1);

        second.doClick();
        assertFalse(first.isSelected(), "选中另一项后应自动取消原选项");
        assertTrue(second.isSelected());
    }

    @Test
    void onChangeReportsSelectedValue() {
        AtomicReference<Object> last = new AtomicReference<>();
        JPanel group = new RadioGroupBuilder()
                .options(List.of(
                        RadioOption.of("male", "男"),
                        RadioOption.of("female", "女")))
                .value("male")
                .onChange(last::set)
                .build();

        ((JRadioButton) group.getComponent(1)).doClick();
        assertEquals("female", last.get());
    }

    @Test
    void initialValueDoesNotTriggerCallback() {
        AtomicReference<Object> last = new AtomicReference<>();
        new RadioGroupBuilder()
                .options(List.of(RadioOption.of("male", "男")))
                .value("male")
                .onChange(last::set)
                .build();

        assertNull(last.get(), "构建过程不应触发回调");
    }

    @Test
    void disabledOptionOnlyDisablesItself() {
        JPanel group = new RadioGroupBuilder()
                .options(List.of(
                        RadioOption.of("male", "男"),
                        RadioOption.of("female", "女", true)))
                .build();

        assertTrue(((JRadioButton) group.getComponent(0)).isEnabled());
        assertFalse(((JRadioButton) group.getComponent(1)).isEnabled());
    }
}
