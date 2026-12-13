package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JMessageTest {

    @Test
    void exposesConfiguration() {
        JMessage message = new JMessage(MessageType.WARNING,
                "This is a warning message", 3000, () -> {
                });

        assertEquals(MessageType.WARNING, message.getType());
        assertEquals("This is a warning message", message.getText());
        assertEquals(3000, message.getDurationMillis());
        assertFalse(message.isClosed());
    }

    @Test
    void closeRunsCallbackOnce() {
        AtomicInteger closed = new AtomicInteger();
        JMessage message = new JMessage(MessageType.SUCCESS,
                "Saved", 0, closed::incrementAndGet);

        message.close();
        message.close();

        assertTrue(message.isClosed());
        assertEquals(1, closed.get());
    }

    @Test
    void allTypesHaveColors() {
        for (MessageType type : MessageType.values()) {
            org.junit.jupiter.api.Assertions.assertNotNull(type.getColor());
        }
    }
}
