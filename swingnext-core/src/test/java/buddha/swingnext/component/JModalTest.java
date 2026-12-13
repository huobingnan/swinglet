package buddha.swingnext.component;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JModalTest {

    private JPanel content;
    private JModal modal;

    @BeforeEach
    void setUp() {
        content = new JPanel();
        content.add(new JLabel("content"));
        modal = new JModal(null, content);
        modal.setTitle("编辑");
    }

    @Test
    void confirmWithoutBeforeCloseSetsConfirmed() {
        modal.confirm();

        assertTrue(modal.isConfirmed());
        assertSame(content, modal.getContent());
        assertEquals("", modal.errorTextForTest());
    }

    @Test
    void beforeCloseCanBlockClose() {
        modal.beforeClose(component -> "不能关闭");
        AtomicInteger confirmed = new AtomicInteger();
        modal.onConfirm(confirmed::incrementAndGet);

        modal.confirm();

        assertFalse(modal.isConfirmed());
        assertEquals(0, confirmed.get());
        assertTrue(modal.errorTextForTest().contains("不能关闭"));
    }

    @Test
    void beforeCloseCanAccessContentAndAllowClose() {
        modal.beforeClose(component -> {
            assertSame(content, component);
            return null;
        });
        AtomicInteger confirmed = new AtomicInteger();
        modal.onConfirm(confirmed::incrementAndGet);

        modal.confirm();

        assertTrue(modal.isConfirmed());
        assertEquals(1, confirmed.get());
    }

    @Test
    void onConfirmFailureBlocksClose() {
        modal.onConfirm(() -> {
            throw new IllegalStateException("保存失败");
        });

        modal.confirm();

        assertFalse(modal.isConfirmed());
        assertTrue(modal.errorTextForTest().contains("保存失败"));
    }

    @Test
    void cancelRunsCallbackAndIsNotConfirmed() {
        AtomicInteger cancelled = new AtomicInteger();
        modal.onCancel(cancelled::incrementAndGet);

        modal.cancel();

        assertFalse(modal.isConfirmed());
        assertEquals(1, cancelled.get());
    }

    @Test
    void configurationIsApplied() {
        modal.setDescription("修改资料");
        modal.setButtonTexts("返回", "保存");
        modal.setPreferredWidth(600);
        modal.setResizable(true);

        assertEquals("编辑", modal.getTitle());
        assertEquals("修改资料", modal.getDescription());
        assertEquals("保存", modal.getOkText());
        assertEquals("返回", modal.getCancelText());
        assertEquals(600, modal.getPreferredWidth());
        assertTrue(modal.isResizable());
    }
}
