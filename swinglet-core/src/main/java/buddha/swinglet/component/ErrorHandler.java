package buddha.swinglet.component;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;

/**
 * 全局未捕获异常处理器。
 *
 * <p>安装后，任何线程（包括 EDT）上未被捕获的异常都会弹出一个
 * {@link JErrorDialog}，同时仍然转交安装前的处理器，保证栈信息不丢失。</p>
 *
 * <pre>{@code
 * ErrorHandler.install();
 * ...
 * ErrorHandler.uninstall();
 * }</pre>
 *
 * <p>通常通过 {@code Swinglet.installErrorHandler()} 安装。无头环境下不弹窗，
 * 只把堆栈打印到标准错误。</p>
 */
public final class ErrorHandler {

    private static final Object LOCK = new Object();

    private static Delegate delegate;

    private ErrorHandler() {
    }

    /**
     * 安装全局未捕获异常处理器；重复调用不会叠加。
     */
    public static void install() {
        synchronized (LOCK) {
            if (delegate != null) {
                return;
            }
            Delegate created = new Delegate(Thread.getDefaultUncaughtExceptionHandler());
            delegate = created;
            Thread.setDefaultUncaughtExceptionHandler(created);
        }
    }

    /**
     * 卸载全局处理器，并还原安装前的处理器。
     */
    public static void uninstall() {
        synchronized (LOCK) {
            if (delegate == null) {
                return;
            }
            Thread.setDefaultUncaughtExceptionHandler(delegate.previous());
            delegate = null;
        }
    }

    /**
     * 是否已安装全局处理器。
     *
     * @return true 表示已安装
     */
    public static boolean isInstalled() {
        synchronized (LOCK) {
            return delegate != null;
        }
    }

    /**
     * 手动上报一个异常并弹窗展示，不影响全局处理器状态。
     *
     * @param throwable 要展示的异常，允许为 null
     */
    public static void handle(Throwable throwable) {
        show(Thread.currentThread(), throwable);
    }

    private static void show(Thread thread, Throwable throwable) {
        if (GraphicsEnvironment.isHeadless()) {
            if (throwable != null) {
                throwable.printStackTrace();
            }
            return;
        }
        Runnable task = () -> {
            try {
                JErrorDialog dialog = new JErrorDialog(throwable);
                dialog.setTitle("程序异常");
                if (thread != null) {
                    dialog.setContext("线程: " + thread.getName());
                }
                dialog.showAndWait();
            } catch (RuntimeException | Error ex) {
                if (throwable != null) {
                    throwable.printStackTrace();
                }
            }
        };
        SwingUtilities.invokeLater(task);
    }

    private static final class Delegate implements Thread.UncaughtExceptionHandler {

        private final Thread.UncaughtExceptionHandler previous;

        private Delegate(Thread.UncaughtExceptionHandler previous) {
            this.previous = previous;
        }

        private Thread.UncaughtExceptionHandler previous() {
            return previous;
        }

        @Override
        public void uncaughtException(Thread thread, Throwable throwable) {
            show(thread, throwable);
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            } else if (throwable != null) {
                throwable.printStackTrace();
            }
        }
    }
}
