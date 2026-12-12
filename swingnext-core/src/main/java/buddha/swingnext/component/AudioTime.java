package buddha.swingnext.component;

import java.time.Duration;
import java.util.Locale;

/**
 * 播放时间格式化。
 */
final class AudioTime {

    private static final String UNKNOWN = "--:--";

    private AudioTime() {
    }

    /**
     * 格式化为 {@code m:ss} 或 {@code h:mm:ss}；未知/负值返回 {@code --:--}。
     *
     * @param duration 时长
     * @return 可读时间
     */
    static String format(Duration duration) {
        if (duration == null || duration.isNegative()) {
            return UNKNOWN;
        }
        long totalSeconds = duration.toSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.ROOT, "%d:%02d", minutes, seconds);
    }

    /**
     * 位置限制在 {@code [0, duration]} 内；duration 未知时只保证非负。
     *
     * @param position 位置
     * @param duration 总时长，可为 {@code null}
     * @return 限制后的位置
     */
    static Duration clamp(Duration position, Duration duration) {
        Duration value = position == null || position.isNegative() ? Duration.ZERO : position;
        if (duration != null && value.compareTo(duration) > 0) {
            return duration;
        }
        return value;
    }
}
