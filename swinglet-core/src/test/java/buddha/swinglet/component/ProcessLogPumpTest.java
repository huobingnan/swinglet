package buddha.swinglet.component;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProcessLogPumpTest {

    @Test
    void forwardsStdoutAsInfoAndStderrAsError() throws Exception {
        RecordingSink sink = new RecordingSink();
        StubProcess process = new StubProcess(
                new ByteArrayInputStream("out-a\nout-b\n".getBytes(StandardCharsets.UTF_8)),
                new ByteArrayInputStream("err-a\n".getBytes(StandardCharsets.UTF_8)));

        ProcessLogPump pump = ProcessLogPump.attach(process, sink, StandardCharsets.UTF_8);
        pump.completion().get(5, TimeUnit.SECONDS);

        assertEquals("out-a\nout-b\n", sink.textFor(LogLevel.INFO));
        assertEquals("err-a\n", sink.textFor(LogLevel.ERROR));
    }

    @Test
    void decodesMultibyteCharactersSplitAcrossReads() throws Exception {
        byte[] bytes = "日志 ✓".getBytes(StandardCharsets.UTF_8);
        InputStream chunked = new FilterInputStream(new ByteArrayInputStream(bytes)) {
            @Override
            public int read(byte[] buffer, int offset, int length) throws IOException {
                return super.read(buffer, offset, Math.min(length, 1));
            }
        };
        RecordingSink sink = new RecordingSink();
        StubProcess process = new StubProcess(chunked, new ByteArrayInputStream(new byte[0]));

        ProcessLogPump pump = ProcessLogPump.attach(process, sink, StandardCharsets.UTF_8);
        pump.completion().get(5, TimeUnit.SECONDS);

        assertEquals("日志 ✓", sink.textFor(LogLevel.INFO));
    }

    @Test
    void deliversChunksWithoutWaitingForNewlineAndWaitsForBothStreams() throws Exception {
        PipedOutputStream outWriter = new PipedOutputStream();
        PipedOutputStream errWriter = new PipedOutputStream();
        PipedInputStream outReader = new PipedInputStream(outWriter);
        PipedInputStream errReader = new PipedInputStream(errWriter);
        CountDownLatch received = new CountDownLatch(1);
        List<String> chunks = new CopyOnWriteArrayList<>();

        LogSink sink = (text, level) -> {
            chunks.add(text);
            received.countDown();
        };
        StubProcess process = new StubProcess(outReader, errReader);
        ProcessLogPump pump = ProcessLogPump.attach(process, sink, StandardCharsets.UTF_8);
        try {
            outWriter.write("partial".getBytes(StandardCharsets.UTF_8));
            outWriter.flush();

            assertTrue(received.await(5, TimeUnit.SECONDS));
            assertTrue(chunks.contains("partial"));
            assertFalse(pump.completion().isDone());

            outWriter.close();
            assertFalse(pump.completion().isDone());
            errWriter.close();
            pump.completion().get(5, TimeUnit.SECONDS);
            assertTrue(pump.completion().isDone());
        } finally {
            outWriter.close();
            errWriter.close();
        }
    }

    @Test
    void closeCancelsCompletionWithoutDestroyingProcess() throws Exception {
        PipedOutputStream outWriter = new PipedOutputStream();
        PipedOutputStream errWriter = new PipedOutputStream();
        PipedInputStream outReader = new PipedInputStream(outWriter);
        PipedInputStream errReader = new PipedInputStream(errWriter);
        StubProcess process = new StubProcess(outReader, errReader);
        RecordingSink sink = new RecordingSink();
        ProcessLogPump pump = ProcessLogPump.attach(process, sink, StandardCharsets.UTF_8);
        try {
            pump.close();
            pump.close();

            assertThrows(CancellationException.class,
                    () -> pump.completion().get(5, TimeUnit.SECONDS));
            assertFalse(process.destroyed);
        } finally {
            outWriter.close();
            errWriter.close();
        }
    }

    @Test
    void sinkFailureEndsPumpWithException() throws Exception {
        LogSink failing = (text, level) -> {
            throw new IllegalStateException("sink failed");
        };
        StubProcess process = new StubProcess(
                new ByteArrayInputStream("out".getBytes(StandardCharsets.UTF_8)),
                new ByteArrayInputStream(new byte[0]));

        ProcessLogPump pump = ProcessLogPump.attach(process, failing, StandardCharsets.UTF_8);
        ExecutionException failure = assertThrows(ExecutionException.class,
                () -> pump.completion().get(5, TimeUnit.SECONDS));
        assertInstanceOf(IllegalStateException.class, failure.getCause());
    }

    @Test
    void readsRealProcessBuilderOutputAndObserversExitCode() throws Exception {
        String java = javaExecutable();
        String testClasses = Path.of(ProcessLogPumpTestMain.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toString();
        Process process = new ProcessBuilder(
                java, "-cp", testClasses, ProcessLogPumpTestMain.class.getName())
                .redirectErrorStream(false)
                .start();
        RecordingSink sink = new RecordingSink();
        ProcessLogPump pump = ProcessLogPump.attach(process, sink, StandardCharsets.UTF_8);
        try {
            pump.completion().get(10, TimeUnit.SECONDS);
            assertTrue(process.waitFor(10, TimeUnit.SECONDS));
            assertEquals(3, process.exitValue());
            assertEquals("stdout-part-done\n", sink.textFor(LogLevel.INFO));
            assertEquals("stderr-line\n", sink.textFor(LogLevel.ERROR));
        } finally {
            process.destroyForcibly();
        }
    }

    @Test
    void closeDoesNotDestroyRealProcess() throws Exception {
        String java = javaExecutable();
        String testClasses = Path.of(ProcessLogPumpTestMain.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toString();
        Process process = new ProcessBuilder(
                java, "-cp", testClasses, ProcessLogPumpTestMain.class.getName(), "sleep")
                .start();
        ProcessLogPump pump = ProcessLogPump.attach(process, new RecordingSink(), StandardCharsets.UTF_8);
        try {
            pump.close();
            assertTrue(process.isAlive());
        } finally {
            process.destroyForcibly();
            process.waitFor(5, TimeUnit.SECONDS);
        }
    }

    private static String javaExecutable() {
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        return Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java").toString();
    }

    private record Event(LogLevel level, String text) {
    }

    private static final class RecordingSink implements LogSink {

        private final List<Event> events = new CopyOnWriteArrayList<>();

        @Override
        public void append(String text, LogLevel level) {
            events.add(new Event(level, text));
        }

        String textFor(LogLevel level) {
            StringBuilder builder = new StringBuilder();
            for (Event event : events) {
                if (event.level() == level) {
                    builder.append(event.text());
                }
            }
            return builder.toString();
        }
    }

    private static final class StubProcess extends Process {

        private final InputStream stdout;
        private final InputStream stderr;
        private boolean destroyed;

        private StubProcess(InputStream stdout, InputStream stderr) {
            this.stdout = stdout;
            this.stderr = stderr;
        }

        @Override
        public OutputStream getOutputStream() {
            return new ByteArrayOutputStream();
        }

        @Override
        public InputStream getInputStream() {
            return stdout;
        }

        @Override
        public InputStream getErrorStream() {
            return stderr;
        }

        @Override
        public int waitFor() {
            return 0;
        }

        @Override
        public int exitValue() {
            return 0;
        }

        @Override
        public void destroy() {
            destroyed = true;
        }
    }
}
