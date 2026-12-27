package buddha.swinglet.builder;

import buddha.swinglet.component.SelectionValues;
import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.Test;

import javax.swing.JCheckBox;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckBoxBuilderTest {

    @Test
    void buildsNativeCheckBox() {
        JCheckBox box = new CheckBoxBuilder("记住我")
                .checked(true)
                .value("remember")
                .build();

        assertEquals(JCheckBox.class, box.getClass(),
                "必须返回原生 JCheckBox，不自研组件类");
        assertEquals("记住我", box.getText());
        assertTrue(box.isSelected());
        assertEquals("remember", SelectionValues.valueOf(box));
    }

    @Test
    void appliesIndeterminateViaFlatLafClientProperty() {
        JCheckBox box = new CheckBoxBuilder("部分选中")
                .indeterminate(true)
                .build();

        assertEquals(FlatClientProperties.SELECTED_STATE_INDETERMINATE,
                box.getClientProperty(FlatClientProperties.SELECTED_STATE),
                "半选态应通过 FlatLaf 的 SELECTED_STATE 客户端属性实现");

        JCheckBox plain = new CheckBoxBuilder("普通").build();
        assertNull(plain.getClientProperty(FlatClientProperties.SELECTED_STATE),
                "未设置半选时不应有该属性");
    }

    @Test
    void indeterminateIsIndependentFromChecked() {
        JCheckBox box = new CheckBoxBuilder("独立")
                .checked(false)
                .indeterminate(true)
                .build();

        assertFalse(box.isSelected(), "半选不应改变选中状态");
        assertEquals(FlatClientProperties.SELECTED_STATE_INDETERMINATE,
                box.getClientProperty(FlatClientProperties.SELECTED_STATE));
    }

    @Test
    void onChangeFiresOnlyOnUserInteraction() {
        AtomicInteger counter = new AtomicInteger(-1);
        JCheckBox box = new CheckBoxBuilder("交互")
                .onChange(checked -> counter.set(checked ? 1 : 0))
                .build();

        box.setSelected(true);
        assertEquals(-1, counter.get(), "程序化设置不应触发回调");

        // 复位后再模拟点击，避免 doClick 的取反语义干扰断言
        box.setSelected(false);
        assertEquals(-1, counter.get(), "程序化复位不应触发回调");

        box.doClick();
        assertEquals(1, counter.get(), "用户点击应触发回调");
    }

    @Test
    void onChangeReportsNewState() {
        AtomicReference<Boolean> last = new AtomicReference<>();
        JCheckBox box = new CheckBoxBuilder("状态")
                .onChange(last::set)
                .build();

        box.doClick();
        assertEquals(Boolean.TRUE, last.get());

        box.doClick();
        assertEquals(Boolean.FALSE, last.get());
    }

    @Test
    void disabledOptionDisablesComponent() {
        JCheckBox box = new CheckBoxBuilder("禁用").enabled(false).build();
        assertFalse(box.isEnabled());
    }
}
