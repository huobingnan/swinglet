package buddha.swingnext.component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * 日期时间选择器的格式化/解析规则。
 */
final class DateTimeFormats {

    static final String[] WEEKDAYS = {"一", "二", "三", "四", "五", "六", "日"};

    private static final DateTimeFormatter DATE = DateTimeFormatter
            .ofPattern("uuuu-MM-dd", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_TIME_MINUTE = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_TIME_SECOND = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_MINUTE = DateTimeFormatter
            .ofPattern("HH:mm", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_SECOND = DateTimeFormatter
            .ofPattern("HH:mm:ss", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private DateTimeFormats() {
    }

    static String format(Object value, DateTimePickerMode mode, boolean seconds) {
        if (value == null) {
            return "";
        }
        return switch (mode) {
            case DATE -> DATE.format((LocalDate) value);
            case DATE_TIME -> (seconds ? DATE_TIME_SECOND : DATE_TIME_MINUTE)
                    .format((LocalDateTime) value);
            case TIME -> (seconds ? TIME_SECOND : TIME_MINUTE).format((LocalTime) value);
        };
    }

    /**
     * 解析文本；空文本返回 {@code null}。
     *
     * @throws DateTimeParseException 格式不正确
     */
    static Object parse(String text, DateTimePickerMode mode, boolean seconds) {
        String value = text == null ? "" : text.strip();
        if (value.isEmpty()) {
            return null;
        }
        return switch (mode) {
            case DATE -> LocalDate.parse(value, DATE);
            case DATE_TIME -> parseDateTime(value, seconds);
            case TIME -> parseTime(value, seconds);
        };
    }

    static String placeholder(DateTimePickerMode mode, boolean seconds) {
        return switch (mode) {
            case DATE -> "选择日期";
            case DATE_TIME -> seconds ? "选择日期和时间（含秒）" : "选择日期和时间";
            case TIME -> seconds ? "选择时间（含秒）" : "选择时间";
        };
    }

    static String accessibleDate(LocalDate date) {
        return date.getYear() + "年" + date.getMonthValue() + "月" + date.getDayOfMonth() + "日";
    }

    static String monthLabel(int month) {
        return month + "月";
    }

    static String yearLabel(int year) {
        return year + "年";
    }

    private static LocalDateTime parseDateTime(String value, boolean seconds) {
        if (seconds) {
            return LocalDateTime.parse(value, DATE_TIME_SECOND);
        }
        return LocalDateTime.parse(value, DATE_TIME_MINUTE);
    }

    private static LocalTime parseTime(String value, boolean seconds) {
        if (seconds) {
            return LocalTime.parse(value, TIME_SECOND);
        }
        return LocalTime.parse(value, TIME_MINUTE);
    }
}
