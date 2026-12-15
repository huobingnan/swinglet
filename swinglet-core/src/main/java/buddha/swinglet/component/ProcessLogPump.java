package buddha.swinglet.component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 把已启动进程的标准输出和错误输出转发到 {@link LogSink}。
 *
 * <p>通常与 {@link ProcessBuilder} 搭配使用，但本类不负责启动、等待或销毁进程，
 * 也不会对进程生命周期做假设。标准输出以 {@link LogLevel#INFO} 转发，
 * 错误输出以 {@link LogLevel#ERROR} 转发；两条流分别由守护线程读取，读取到的
 * 文本块按到达顺序串行写入接收端。</p>
 *
 * <p>接收端按 {@link LogSink} 契约允许并发调用，同时本类内部会串行化转发，
 * 因此同一个接收端不会同时收到来自本类的多个回调。关闭泵会关闭进程的两个输出流，
 * 不会销毁子进程。</p>
 */
public final class ProcessLogPump implements AutoCloseable {

    private static final AtomicInteger THREAD_SEQUENCE = new AtomicInteger();

    private final InputStream stdout;
    private final InputStream stderr;
    private final Charset charset;
    private final LogSink sink;
    private final Object sinkLock = new Object();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final AtomicInteger remainingStreams = new AtomicInteger(2);
    private final CompletableFuture<Void> completion = new CompletableFuture<>();
    private final Thread stdoutThread;
    private final Thread stderrThread;

    private ProcessLogPump(Process process, LogSink sink, Charset charset) {
        this.stdout = process.getInputStream();
        this.stderr = process.getErrorStream();
        this.charset = charset;
        this.sink = sink;

        int id = THREAD_SEQUENCE.incrementAndGet();
        stdoutThread = new Thread(() -> pump(stdout, LogLevel.INFO),
                "swinglet-process-log-" + id + "-stdout");
        stderrThread = new Thread(() -> pump(stderr, LogLevel.ERROR),
                "swinglet-process-log-" + id + "-stderr");
        stdoutThread.setDaemon(true);
        stderrThread.setDaemon(true);
        stdoutThread.start();
        stderrThread.start();
    }

    /**
     * 使用平台默认字符集读取进程输出。
     *
     * @param process 已启动的进程
     * @param sink    接收端
     * @return 已开始读取的泵
     */
    public static ProcessLogPump attach(Process process, LogSink sink) {
        return attach(process, sink, Charset.defaultCharset());
    }

    /**
     * 使用指定字符集读取进程输出。
     *
     * @param process 已启动的进程
     * @param sink    接收端
     * @param charset 解码字符集
     * @return 已开始读取的泵
     */
    public static ProcessLogPump attach(Process process, LogSink sink, Charset charset) {
        Objects.requireNonNull(process, "process");
        Objects.requireNonNull(sink, "sink");
        Objects.requireNonNull(charset, "charset");
        return new ProcessLogPump(process, sink, charset);
    }

    /**
     * 返回两条流都读到 EOF 后正常完成的 future。
     *
     * <p>读取或接收端发生异常时异常完成；调用 {@link #close()} 会使其以
     * {@link CancellationException} 异常完成。future 完成不代表进程已经退出，
     * 进程退出状态仍需通过 {@link Process#onExit()} 或 {@link Process#waitFor()} 获取。</p>
     *
     * @return 完成信号
     */
    public CompletableFuture<Void> completion() {
        return completion;
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        completion.completeExceptionally(new CancellationException("Process log pump closed"));
        closeStreams();
        stdoutThread.interrupt();
        stderrThread.interrupt();
    }

    private void pump(InputStream stream, LogLevel level) {
        try (InputStreamReader reader = new InputStreamReader(stream, charset)) {
            char[] buffer = new char[8192];
            int count;
            while (!closed.get() && (count = reader.read(buffer)) != -1) {
                if (count > 0) {
                    deliver(new String(buffer, 0, count), level);
                }
            }
            if (!closed.get() && remainingStreams.decrementAndGet() == 0
                    && closed.compareAndSet(false, true)) {
                completion.complete(null);
            }
        } catch (IOException ex) {
            fail(ex);
        } catch (RuntimeException ex) {
            fail(ex);
        }
    }

    private void deliver(String text, LogLevel level) {
        synchronized (sinkLock) {
            if (closed.get()) {
                return;
            }
            try {
                sink.append(text, level);
            } catch (RuntimeException ex) {
                fail(ex);
            }
        }
    }

    private void fail(Throwable error) {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        completion.completeExceptionally(error);
        closeStreams();
        stdoutThread.interrupt();
        stderrThread.interrupt();
    }

    private void closeStreams() {
        try {
            stdout.close();
        } catch (IOException ignored) {
            // 关闭输出流失败不影响泵的生命周期
        }
        try {
            stderr.close();
        } catch (IOException ignored) {
            // 关闭错误流失败不影响泵的生命周期
        }
    }
}
