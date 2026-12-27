package buddha.swinglet.builder;

import buddha.swinglet.component.JErrorDialog;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorDialogBuilderTest {

    @Test
    void appliesConfigurationToComponent() {
        RuntimeException error = new IllegalStateException("保存失败");

        JErrorDialog dialog = new ErrorDialogBuilder(error)
                .title("保存失败")
                .message("自定义摘要")
                .context("线程: main")
                .width(640)
                .detailsVisible(true)
                .build();

        assertSame(error, dialog.getThrowable());
        assertEquals("保存失败", dialog.getTitle());
        assertEquals("自定义摘要", dialog.getSummaryText());
        assertEquals("线程: main", dialog.getContext());
        assertEquals(640, dialog.getPreferredWidth());
        assertTrue(dialog.isDetailsVisible());
    }

    @Test
    void defaultsAreConsistent() {
        JErrorDialog dialog = new ErrorDialogBuilder(null).build();

        assertEquals("发生错误", dialog.getTitle());
        assertEquals(520, dialog.getPreferredWidth());
        assertFalse(dialog.isDetailsVisible());
        assertEquals("发生未知错误", dialog.getSummaryText());
    }

    @Test
    void rejectsTooSmallWidth() {
        assertThrows(IllegalArgumentException.class,
                () -> new ErrorDialogBuilder(new RuntimeException()).width(100));
    }

    @Test
    void ownerIsApplied() {
        JErrorDialog dialog = new ErrorDialogBuilder(new RuntimeException())
                .owner(null)
                .build();

        assertEquals(null, dialog.getOwner());
    }
}
