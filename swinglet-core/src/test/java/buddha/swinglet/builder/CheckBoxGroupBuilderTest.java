package buddha.swinglet.builder;

import buddha.swinglet.component.CheckOption;
import org.junit.jupiter.api.Test;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckBoxGroupBuilderTest {

    @Test
    void buildsPanelWithNativeCheckBoxes() {
        JPanel group = new CheckBoxGroupBuilder()
                .options(List.of(
                        CheckOption.of("read", "读取"),
                        CheckOption.of("write", "写入")))
                .build();

        assertEquals(JPanel.class, group.getClass(), "分组返回原生 JPanel");
        assertEquals(2, group.getComponentCount());

        JCheckBox first = (JCheckBox) group.getComponent(0);
        assertEquals("读取", first.getText());
        assertTrue(first instanceof JCheckBox);
    }

    @Test
    void appliesInitialValues() {
        JPanel group = new CheckBoxGroupBuilder()
                .options(List.of(
                        CheckOption.of("read", "读取"),
                        CheckOption.of("write", "写入")))
                .values(List.of("write"))
                .build();

        assertFalse(((JCheckBox) group.getComponent(0)).isSelected());
        assertTrue(((JCheckBox) group.getComponent(1)).isSelected());
    }

    @Test
    void disabledOptionOnlyDisablesItself() {
        JPanel group = new CheckBoxGroupBuilder()
                .options(List.of(
                        CheckOption.of("read", "读取"),
                        CheckOption.of("write", "写入", true)))
                .build();

        assertTrue(((JCheckBox) group.getComponent(0)).isEnabled());
        assertFalse(((JCheckBox) group.getComponent(1)).isEnabled());
    }

    @Test
    void groupLevelDisabledDisablesAll() {
        JPanel group = new CheckBoxGroupBuilder()
                .options(List.of(
                        CheckOption.of("read", "读取"),
                        CheckOption.of("write", "写入")))
                .disabled(true)
                .build();

        assertFalse(((JCheckBox) group.getComponent(0)).isEnabled());
        assertFalse(((JCheckBox) group.getComponent(1)).isEnabled());
    }

    @Test
    void onChangeReportsSelectedValues() {
        AtomicReference<List<Object>> last = new AtomicReference<>();
        JPanel group = new CheckBoxGroupBuilder()
                .options(List.of(
                        CheckOption.of("read", "读取"),
                        CheckOption.of("write", "写入")))
                .values(List.of("read"))
                .onChange(last::set)
                .build();

        ((JCheckBox) group.getComponent(1)).doClick();
        assertEquals(List.of("read", "write"), last.get());

        ((JCheckBox) group.getComponent(0)).doClick();
        assertEquals(List.of("write"), last.get());
    }

    @Test
    void initialValuesDoNotTriggerCallback() {
        AtomicReference<List<Object>> last = new AtomicReference<>();
        new CheckBoxGroupBuilder()
                .options(List.of(CheckOption.of("read", "读取")))
                .values(List.of("read"))
                .onChange(last::set)
                .build();

        assertEquals(null, last.get(), "构建过程不应触发回调");
    }
}
