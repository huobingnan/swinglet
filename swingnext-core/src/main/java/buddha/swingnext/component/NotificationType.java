package buddha.swingnext.component;

import java.awt.Color;

/**
 * 通知类型。
 */
public enum NotificationType {

    INFO(new Color(0x2563EB)),
    SUCCESS(new Color(0x16A34A)),
    WARNING(new Color(0xD97706)),
    ERROR(new Color(0xDC2626));

    private final Color color;

    NotificationType(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
