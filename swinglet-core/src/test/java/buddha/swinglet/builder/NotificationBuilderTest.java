package buddha.swinglet.builder;

import buddha.swinglet.component.JNotification;
import buddha.swinglet.component.NotificationType;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationBuilderTest {

    @Test
    void buildsConfiguredNotification() {
        JNotification notification = new NotificationBuilder()
                .title("保存成功")
                .message("资料已更新")
                .success()
                .width(420)
                .timeout(Duration.ofSeconds(5))
                .action("查看", () -> {
                })
                .build();

        assertEquals(NotificationType.SUCCESS, notification.getType());
        assertEquals("保存成功", notification.getTitle());
        assertEquals("资料已更新", notification.getMessage());
        assertEquals(420, notification.getWidthValue());
        assertEquals(5000, notification.getTimeoutMillis());
    }

    @Test
    void zeroTimeoutDisablesAutoClose() {
        JNotification notification = new NotificationBuilder()
                .title("提示")
                .timeout(Duration.ZERO)
                .build();
        assertEquals(0, notification.getTimeoutMillis());
    }

    @Test
    void rejectsTooSmallWidth() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new NotificationBuilder().title("提示").width(200));
    }
}
