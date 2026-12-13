package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JModal;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModalBuilderTest {

    @Test
    void supportsArbitraryContentAndConfiguration() {
        JPanel content = new JPanel();
        JModal modal = SwingNext.modal(content)
                .title("编辑用户")
                .description("修改后保存")
                .okText("保存")
                .cancelText("返回")
                .width(600)
                .resizable(true)
                .beforeClose(c -> null)
                .build();

        assertEquals(content, modal.getContent());
        assertEquals("编辑用户", modal.getTitle());
        assertEquals("修改后保存", modal.getDescription());
        assertEquals("保存", modal.getOkText());
        assertEquals("返回", modal.getCancelText());
        assertEquals(600, modal.getPreferredWidth());
        assertTrue(modal.isResizable());
        assertNotNull(modal.getBeforeClose());
    }

    @Test
    void widthBelowMinimumIsRejected() {
        JPanel content = new JPanel();
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> SwingNext.modal(content).width(200));
    }

}
