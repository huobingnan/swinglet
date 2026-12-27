package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JErrorDialogTest {

    private static RuntimeException failure() {
        return new IllegalStateException("保存失败");
    }

    @Test
    void summaryUsesExceptionTypeAndMessage() {
        JErrorDialog dialog = new JErrorDialog(failure());

        assertEquals("java.lang.IllegalStateException: 保存失败", dialog.getSummaryText());
        assertTrue(dialog.summaryTextForTest().contains("保存失败"));
        assertTrue(dialog.summaryTextForTest().contains("IllegalStateException"));
    }

    @Test
    void summaryOmitsSeparatorWhenMessageIsBlank() {
        JErrorDialog dialog = new JErrorDialog(new IllegalStateException());

        assertEquals("java.lang.IllegalStateException", dialog.getSummaryText());
    }

    @Test
    void nullThrowableFallsBackToUnknownSummary() {
        JErrorDialog dialog = new JErrorDialog(null);

        assertEquals("发生未知错误", dialog.getSummaryText());
        assertEquals("", dialog.getDetailsText());
        assertEquals("", dialog.detailsTextForTest());
    }

    @Test
    void customMessageOverridesSummary() {
        JErrorDialog dialog = new JErrorDialog(failure());

        dialog.setMessage("无法保存用户信息");

        assertEquals("无法保存用户信息", dialog.getSummaryText());
        assertTrue(dialog.summaryTextForTest().contains("无法保存用户信息"));
    }

    @Test
    void detailsTextContainsStackTraceAndCause() {
        Exception cause = new IllegalArgumentException("根因");
        JErrorDialog dialog = new JErrorDialog(new IllegalStateException("外层", cause));

        String details = dialog.getDetailsText();

        assertTrue(details.contains("java.lang.IllegalStateException: 外层"));
        assertTrue(details.contains("Caused by: java.lang.IllegalArgumentException: 根因"));
        assertTrue(details.contains("\tat "));
    }

    @Test
    void detailsAreCollapsedByDefault() {
        JErrorDialog dialog = new JErrorDialog(failure());

        assertFalse(dialog.isDetailsVisible());
        assertFalse(dialog.detailsExpandedForTest());
        assertEquals("查看详情", dialog.toggleTextForTest());
    }

    @Test
    void toggleDetailsExpandsAndCollapses() {
        JErrorDialog dialog = new JErrorDialog(failure());

        dialog.toggleDetails();
        assertTrue(dialog.isDetailsVisible());
        assertTrue(dialog.detailsExpandedForTest());
        assertEquals("隐藏详情", dialog.toggleTextForTest());

        dialog.toggleDetails();
        assertFalse(dialog.isDetailsVisible());
        assertFalse(dialog.detailsExpandedForTest());
    }

    @Test
    void setDetailsVisibleAppliesState() {
        JErrorDialog dialog = new JErrorDialog(failure());

        dialog.setDetailsVisible(true);

        assertTrue(dialog.isDetailsVisible());
        assertTrue(dialog.detailsExpandedForTest());
    }

    @Test
    void widthIsClampedToMinimum() {
        JErrorDialog dialog = new JErrorDialog(failure());

        dialog.setPreferredWidth(100);
        assertEquals(360, dialog.getPreferredWidth());

        dialog.setPreferredWidth(640);
        assertEquals(640, dialog.getPreferredWidth());
    }

    @Test
    void contextIsStoredAndCanBeCleared() {
        JErrorDialog dialog = new JErrorDialog(failure());

        dialog.setContext("线程: main");
        assertEquals("线程: main", dialog.getContext());

        dialog.setContext(null);
        assertEquals("", dialog.getContext());
    }

    @Test
    void copyDetailsFailsGracefullyWhenHeadless() {
        JErrorDialog dialog = new JErrorDialog(failure());

        assertFalse(dialog.copyDetailsToClipboard());
    }

    @Test
    void closeTriggersOnCloseExactlyOnce() {
        JErrorDialog dialog = new JErrorDialog(failure());
        AtomicInteger counter = new AtomicInteger();
        dialog.onClose(counter::incrementAndGet);

        dialog.closeDialog();
        dialog.closeDialog();

        assertEquals(1, counter.get());
        assertTrue(dialog.isClosed());
    }

    @Test
    void titleDefaultsToChineseLabel() {
        assertEquals("发生错误", new JErrorDialog(failure()).getTitle());
    }
}
