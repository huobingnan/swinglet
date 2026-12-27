package buddha.swinglet;

import buddha.swinglet.component.JErrorDialog;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingletErrorHandlerTest {

    @AfterEach
    void tearDown() {
        Swinglet.uninstallErrorHandler();
    }

    @Test
    void errorDialogFactoryKeepsThrowable() {
        RuntimeException error = new IllegalStateException("保存失败");

        JErrorDialog dialog = Swinglet.errorDialog(error).build();

        assertSame(error, dialog.getThrowable());
    }

    @Test
    void errorDialogFactoryAcceptsCustomMessage() {
        JErrorDialog dialog = Swinglet.errorDialog("自定义摘要",
                new IllegalStateException("保存失败")).build();

        assertEquals("自定义摘要", dialog.getSummaryText());
    }

    @Test
    void errorHandlerInstallIsDelegated() {
        assertFalse(Swinglet.isErrorHandlerInstalled());

        Swinglet.installErrorHandler();
        assertTrue(Swinglet.isErrorHandlerInstalled());

        Swinglet.uninstallErrorHandler();
        assertFalse(Swinglet.isErrorHandlerInstalled());
    }

    @Test
    void installDoesNotInstallErrorHandler() {
        Swinglet.install();

        assertFalse(Swinglet.isErrorHandlerInstalled());
    }
}
