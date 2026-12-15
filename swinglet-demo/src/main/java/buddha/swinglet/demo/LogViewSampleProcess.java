package buddha.swinglet.demo;

import java.io.PrintStream;

/**
 * 被 {@link LogViewDemo} 通过 ProcessBuilder 启动的示例子进程。
 *
 * <p>向标准输出写入带 ANSI 颜色和回车刷新的普通日志，向标准错误写入失败信息。
 * 传入 {@code --fail} 时以退出码 2 结束，用于演示失败场景。</p>
 */
public final class LogViewSampleProcess {

    private static final String ESC = "\u001B";

    private LogViewSampleProcess() {
    }

    public static void main(String[] args) throws Exception {
        boolean failing = args.length > 0 && "--fail".equals(args[0]);
        PrintStream out = System.out;
        PrintStream err = System.err;

        printLine(out, ESC + "[1;36m[INFO]" + ESC + "[0m 启动示例构建任务");
        printLine(out, ESC + "[34m[INFO]" + ESC + "[0m 工作目录: " + System.getProperty("user.dir"));
        Thread.sleep(150);

        for (String step : new String[]{"解析配置", "扫描模块", "编译源码", "校验资源", "生成报告"}) {
            printLine(out, ESC + "[34m[INFO]" + ESC + "[0m 正在" + step + "…");
            Thread.sleep(120);
        }

        int moduleCount = failing ? 8 : 24;
        for (int i = 1; i <= moduleCount; i++) {
            printLine(out, ESC + "[34m[INFO]" + ESC + "[0m 处理模块 module-" + String.format("%02d", i));
            Thread.sleep(35);
        }

        for (int percent = 20; percent <= 100; percent += 20) {
            out.print("\r" + ESC + "[2K" + ESC + "[32m[进度]" + ESC + "[0m 下载依赖 "
                    + percent + "%");
            out.flush();
            Thread.sleep(130);
        }
        out.println();
        out.flush();

        if (failing) {
            Thread.sleep(150);
            printLine(err, ESC + "[31m[ERROR]" + ESC + "[0m 编译失败：module-08 中存在无法解析的符号");
            printLine(err, ESC + "[31m[ERROR]" + ESC + "[0m 构建中止，共发现 2 个错误");
            err.flush();
            Thread.sleep(350);
            System.exit(2);
        }

        printLine(out, ESC + "[1;32m[ OK ]" + ESC + "[0m 构建完成，所有模块通过校验");
        printLine(out, "提示：这一行不使用 ANSI 颜色，仅作为普通文本输出。");
        out.flush();
    }

    private static void printLine(PrintStream stream, String line) {
        stream.println(line);
        stream.flush();
    }
}
