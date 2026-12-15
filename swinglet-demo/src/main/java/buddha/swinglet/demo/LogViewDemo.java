package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JLogView;
import buddha.swinglet.component.JSwitch;
import buddha.swinglet.component.LogLevel;
import buddha.swinglet.component.ProcessLogPump;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Color;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionException;

/**
 * JLogView 示例：通过 ProcessBuilder 启动子进程，把输出实时写入只读日志组件。
 */
public final class LogViewDemo {

    private final JLogView logView;
    private final JLabel statusLabel;
    private final JButton runButton;
    private final JButton failButton;
    private final JButton stopButton;
    private final JButton clearButton;
    private final JPanel content;

    private Process process;
    private ProcessLogPump pump;
    private long runSequence;
    private boolean busy;
    private boolean stopRequested;
    private boolean closing;

    private LogViewDemo() {
        logView = Swinglet.logView()
                .maxLines(2000)
                .wrap(true)
                .following(true)
                .build();
        Color borderColor = UIManager.getColor("Component.borderColor");
        logView.setBorder(BorderFactory.createLineBorder(
                borderColor != null ? borderColor : new Color(0x808080)));

        runButton = Swinglet.button("运行成功示例")
                .primary()
                .onClick(event -> start(false))
                .build();
        failButton = Swinglet.button("运行失败示例")
                .onClick(event -> start(true))
                .build();
        stopButton = Swinglet.button("停止")
                .enabled(false)
                .onClick(event -> stopProcess())
                .build();
        clearButton = Swinglet.button("清空")
                .onClick(event -> logView.clear())
                .build();
        JSwitch wrapSwitch = Swinglet.switchButton("自动换行")
                .selected(true)
                .onChange(logView::setWrap)
                .build();
        statusLabel = Swinglet.label("空闲").caption().build();

        JPanel toolbar = Swinglet.panel("insets 0, gapx 8", "[]", "[]")
                .add(runButton)
                .add(failButton)
                .add(stopButton)
                .add(clearButton)
                .add(wrapSwitch)
                .build();

        content = Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]6[]14[]12[grow]8[]")
                .add(Swinglet.label("JLogView 日志输出").title().build(), "growx")
                .add(Swinglet.label("ProcessBuilder 启动示例子进程；stdout 为 INFO，stderr 为 ERROR，"
                        + "实时写入只读日志组件。").caption().build(), "growx")
                .add(toolbar, "growx")
                .add(logView, "grow")
                .add(statusLabel, "growx")
                .build();

        logView.appendLine("点击“运行成功示例”，观察子进程输出实时写入。", LogLevel.DEBUG);
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(LogViewDemo::show);
    }

    private static void show() {
        LogViewDemo demo = new LogViewDemo();
        Swinglet.frame("swinglet · JLogView")
                .size(1000, 700)
                .minimumSize(720, 480)
                .center()
                .content(demo.content)
                .onClose(event -> demo.dispose())
                .show();
    }

    private void start(boolean failing) {
        if (busy || closing) {
            return;
        }
        busy = true;
        stopRequested = false;
        long runId = ++runSequence;
        updateButtons();
        logView.clear();
        statusLabel.setText("正在启动子进程…");
        logView.appendLine("ProcessBuilder 启动子进程：" + LogViewSampleProcess.class.getSimpleName()
                + (failing ? " --fail" : ""), LogLevel.DEBUG);

        List<String> command = buildCommand(failing);
        Thread launcher = new Thread(() -> {
            try {
                Process started = new ProcessBuilder(command)
                        .redirectErrorStream(false)
                        .start();
                ProcessLogPump attached = ProcessLogPump.attach(started, logView, StandardCharsets.UTF_8);
                Swinglet.onEdt(() -> processStarted(runId, started, attached));
            } catch (IOException ex) {
                Swinglet.onEdt(() -> processStartFailed(runId, ex));
            }
        }, "swinglet-logview-launcher");
        launcher.setDaemon(true);
        launcher.start();
    }

    private void processStarted(long runId, Process started, ProcessLogPump attached) {
        if (closing || runId != runSequence) {
            started.destroyForcibly();
            attached.close();
            return;
        }
        process = started;
        pump = attached;
        statusLabel.setText("子进程运行中…");
        updateButtons();

        attached.completion()
                .thenCombine(started.onExit(), (ignored, exited) -> exited.exitValue())
                .whenComplete((exitCode, error) -> Swinglet.onEdt(
                        () -> processFinished(runId, exitCode, error)));
    }

    private void processStartFailed(long runId, IOException error) {
        if (closing || runId != runSequence) {
            return;
        }
        process = null;
        pump = null;
        busy = false;
        appendStatusLine("启动子进程失败：" + error.getMessage(), LogLevel.ERROR);
        statusLabel.setText("启动失败");
        updateButtons();
    }

    private void processFinished(long runId, Integer exitCode, Throwable error) {
        if (closing || runId != runSequence) {
            return;
        }
        process = null;
        pump = null;
        busy = false;
        boolean stopped = stopRequested;
        stopRequested = false;

        if (error != null) {
            appendStatusLine("读取子进程输出失败：" + rootMessage(error), LogLevel.ERROR);
            statusLabel.setText("输出读取失败");
        } else {
            int code = exitCode == null ? -1 : exitCode;
            if (stopped) {
                appendStatusLine("子进程已停止（退出码 " + code + "）。", LogLevel.WARN);
                statusLabel.setText("已停止");
            } else if (code == 0) {
                appendStatusLine("子进程结束，退出码 0。", LogLevel.INFO);
                statusLabel.setText("已完成（退出码 0）");
            } else {
                appendStatusLine("子进程结束，退出码 " + code + "。", LogLevel.ERROR);
                statusLabel.setText("失败（退出码 " + code + "）");
            }
        }
        updateButtons();
    }

    private void stopProcess() {
        if (process == null || stopRequested) {
            return;
        }
        stopRequested = true;
        stopButton.setEnabled(false);
        statusLabel.setText("正在停止子进程…");
        process.destroy();
    }

    private void dispose() {
        closing = true;
        runSequence++;
        if (process != null) {
            stopRequested = true;
            process.destroy();
            process = null;
        }
        if (pump != null) {
            pump.close();
            pump = null;
        }
    }

    private void appendStatusLine(String message, LogLevel level) {
        String current = logView.getText();
        if (!current.isEmpty() && !current.endsWith("\n")) {
            logView.append("\n");
        }
        logView.appendLine(message, level);
    }

    private void updateButtons() {
        runButton.setEnabled(!busy);
        failButton.setEnabled(!busy);
        stopButton.setEnabled(process != null && !stopRequested);
    }

    private static List<String> buildCommand(boolean failing) {
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        String java = Path.of(System.getProperty("java.home"), "bin",
                windows ? "java.exe" : "java").toString();
        List<String> command = new ArrayList<>();
        command.add(java);
        command.add("-Dfile.encoding=UTF-8");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(LogViewSampleProcess.class.getName());
        if (failing) {
            command.add("--fail");
        }
        return command;
    }

    private static String rootMessage(Throwable error) {
        Throwable current = error;
        while (current instanceof CompletionException && current.getCause() != null) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return message == null || message.isBlank() ? current.getClass().getSimpleName() : message;
    }
}
