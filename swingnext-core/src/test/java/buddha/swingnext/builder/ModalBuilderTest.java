package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JModal;
import org.junit.jupiter.api.Test;

import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ModalBuilderTest {

    @Test
    void appliesModalConfigurationAndFields() {
        JModal<User> modal = SwingNext.modal(new User())
                .title("编辑用户")
                .description("修改后保存")
                .okText("保存")
                .cancelText("返回")
                .width(600)
                .resizable(true)
                .field("name", "姓名", new JTextField())
                .display("id", "ID", new javax.swing.JLabel())
                .beforeClose(user -> null)
                .build();

        assertEquals("编辑用户", modal.getTitle());
        assertEquals("修改后保存", modal.getDescription());
        assertEquals("保存", modal.getOkText());
        assertEquals("返回", modal.getCancelText());
        assertEquals(600, modal.getPreferredWidth());
        assertEquals(true, modal.isResizable());
        assertEquals(2, modal.getFieldCount());
        assertNotNull(modal.getBeforeClose());
    }

    @Test
    void widthBelowMinimumIsRejected() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> SwingNext.modal(new User()).width(200));
    }

    public static class User {
        private String id;
        private String name;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
