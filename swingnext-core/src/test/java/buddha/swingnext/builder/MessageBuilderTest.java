package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JMessage;
import buddha.swingnext.component.MessageType;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageBuilderTest {

    @Test
    void buildsConfiguredMessage() {
        JMessage message = SwingNext.message("This is a success message")
                .success()
                .duration(Duration.ofSeconds(3))
                .build();

        assertEquals(MessageType.SUCCESS, message.getType());
        assertEquals("This is a success message", message.getText());
        assertEquals(3000, message.getDurationMillis());
    }

    @Test
    void zeroDurationKeepsMessageOpen() {
        JMessage message = SwingNext.message("Loading...")
                .loading()
                .duration(Duration.ZERO)
                .build();
        assertEquals(0, message.getDurationMillis());
    }
}
