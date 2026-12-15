package buddha.swinglet.component;

/**
 * 通用日志文本接收端。
 *
 * <p>日志来源不需要知道 Swing 或具体视图，只需要把文本和级别交给接收端。
 * 实现必须允许被多个线程并发调用。</p>
 */
@FunctionalInterface
public interface LogSink {

    /**
     * 追加一段日志文本。文本可以包含换行、回车和 ANSI 控制序列。
     *
     * @param text  日志文本
     * @param level 日志级别
     */
    void append(String text, LogLevel level);
}
