package buddha.swinglet.component;

/**
 * ProcessLogPumpTest 启动的真实子进程入口。
 */
public final class ProcessLogPumpTestMain {

    private ProcessLogPumpTestMain() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "sleep".equals(args[0])) {
            Thread.sleep(5000);
            return;
        }
        System.out.print("stdout-part");
        System.out.flush();
        Thread.sleep(50);
        System.out.print("-done\n");
        System.out.flush();
        System.err.println("stderr-line");
        System.err.flush();
        System.exit(3);
    }
}
