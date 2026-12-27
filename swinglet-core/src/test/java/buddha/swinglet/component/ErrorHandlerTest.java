package buddha.swinglet.component;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorHandlerTest {

    @AfterEach
    void tearDown() {
        ErrorHandler.uninstall();
    }

    @Test
    void installIsIdempotent() {
        Thread.UncaughtExceptionHandler original = Thread.getDefaultUncaughtExceptionHandler();

        ErrorHandler.install();
        Thread.UncaughtExceptionHandler installed = Thread.getDefaultUncaughtExceptionHandler();
        assertNotNull(installed);
        assertTrue(ErrorHandler.isInstalled());

        ErrorHandler.install();
        assertSame(installed, Thread.getDefaultUncaughtExceptionHandler());

        ErrorHandler.uninstall();
        assertFalse(ErrorHandler.isInstalled());
        assertSame(original, Thread.getDefaultUncaughtExceptionHandler());
    }

    @Test
    void uninstallWithoutInstallKeepsPreviousHandler() {
        Thread.UncaughtExceptionHandler original = Thread.getDefaultUncaughtExceptionHandler();

        ErrorHandler.uninstall();

        assertFalse(ErrorHandler.isInstalled());
        assertSame(original, Thread.getDefaultUncaughtExceptionHandler());
    }

    @Test
    void handleDoesNotThrowInHeadlessEnvironment() {
        assertDoesNotThrow(() -> ErrorHandler.handle(new IllegalStateException("崩溃")));
        assertDoesNotThrow(() -> ErrorHandler.handle(null));
    }

    @Test
    void uncaughtExceptionIsRoutedThroughDelegate() {
        ErrorHandler.install();
        Thread.UncaughtExceptionHandler handler = Thread.getDefaultUncaughtExceptionHandler();

        assertDoesNotThrow(() -> handler.uncaughtException(
                Thread.currentThread(), new IllegalStateException("崩溃")));
    }

    @Test
    void delegateChainsToPreviousHandler() {
        Thread.UncaughtExceptionHandler original = Thread.getDefaultUncaughtExceptionHandler();
        boolean[] called = {false};
        Thread.UncaughtExceptionHandler previous = (thread, error) -> called[0] = true;
        Thread.setDefaultUncaughtExceptionHandler(previous);

        ErrorHandler.install();
        Thread.getDefaultUncaughtExceptionHandler()
                .uncaughtException(Thread.currentThread(), new IllegalStateException("崩溃"));

        assertTrue(called[0]);

        ErrorHandler.uninstall();
        Thread.setDefaultUncaughtExceptionHandler(original);
    }
}
