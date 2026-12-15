package buddha.swinglet.builder;

import buddha.swinglet.component.JMessage;
import buddha.swinglet.component.MessageType;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageBuilderTest {

    @Test
    void buildsConfiguredMessage() {
        JMessage message = new MessageBuilder("This is a success message")
                .success()
                .duration(Duration.ofSeconds(3))
                .build();

        assertEquals(MessageType.SUCCESS, message.getType());
        assertEquals("This is a success message", message.getText());
        assertEquals(3000, message.getDurationMillis());
    }

    @Test
    void zeroDurationKeepsMessageOpen() {
        JMessage message = new MessageBuilder("Loading...")
                .loading()
                .duration(Duration.ZERO)
                .build();
        assertEquals(0, message.getDurationMillis());
    }
}
