package buddha.swingnext.component;

import java.awt.Color;

/**
 * 轻量消息类型。
 */
public enum MessageType {

    INFO(new Color(0x2563EB)),
    SUCCESS(new Color(0x16A34A)),
    WARNING(new Color(0xD97706)),
    ERROR(new Color(0xDC2626)),
    LOADING(new Color(0x2563EB));

    private final Color color;

    MessageType(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
