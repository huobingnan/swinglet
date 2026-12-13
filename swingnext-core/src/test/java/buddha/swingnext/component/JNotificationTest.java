package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JNotificationTest {

    @Test
    void exposesConfiguration() {
        JNotification notification = new JNotification(
                NotificationType.SUCCESS, "保存成功", "资料已更新",
                400, 5000, "查看", () -> {
                }, true, () -> {
                });

        assertEquals(NotificationType.SUCCESS, notification.getType());
        assertEquals("保存成功", notification.getTitle());
        assertEquals("资料已更新", notification.getMessage());
        assertEquals(400, notification.getWidthValue());
        assertEquals(5000, notification.getTimeoutMillis());
        assertFalse(notification.isClosed());
    }

    @Test
    void closeRunsCallbackOnce() {
        AtomicInteger closed = new AtomicInteger();
        JNotification notification = new JNotification(
                NotificationType.INFO, "标题", "内容",
                360, 0, null, null, true, closed::incrementAndGet);

        notification.close();
        notification.close();

        assertTrue(notification.isClosed());
        assertEquals(1, closed.get());
    }

    @Test
    void typeHasColor() {
        for (NotificationType type : NotificationType.values()) {
            org.junit.jupiter.api.Assertions.assertNotNull(type.getColor());
        }
    }
}
