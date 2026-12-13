package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JConfirmPopover;
import buddha.swingnext.component.PopoverPlacement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfirmPopoverBuilderTest {

    @Test
    void appliesProperties() {
        JConfirmPopover popover = SwingNext.confirmPopover()
                .title("删除记录？")
                .message("删除后无法恢复。")
                .confirmText("删除")
                .cancelText("返回")
                .danger()
                .showIcon(false)
                .maxWidth(240)
                .placement(PopoverPlacement.TOP)
                .build();

        assertEquals("删除记录？", popover.getTitle());
        assertEquals("删除后无法恢复。", popover.getMessage());
        assertEquals("删除", popover.getConfirmText());
        assertEquals("返回", popover.getCancelText());
        assertTrue(popover.isDanger());
        assertFalse(popover.isShowIcon());
        assertEquals(240, popover.getMaxWidth());
        assertEquals(PopoverPlacement.TOP, popover.getPlacement());
    }

    @Test
    void rejectsTooSmallWidth() {
        assertThrows(IllegalArgumentException.class,
                () -> SwingNext.confirmPopover().maxWidth(100));
    }
}
