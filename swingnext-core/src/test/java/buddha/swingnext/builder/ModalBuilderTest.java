package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.FormField;
import buddha.swingnext.component.JForm;
import buddha.swingnext.component.JModal;
import org.junit.jupiter.api.Test;

import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ModalBuilderTest {

    @Test
    void appliesModalConfigurationAndWrapsForm() {
        JForm<User> form = SwingNext.form(new User())
                .field("name", "姓名", new JTextField())
                .build();
        JModal<User> modal = SwingNext.modal(form)
                .title("编辑用户")
                .description("修改后保存")
                .okText("保存")
                .cancelText("返回")
                .width(600)
                .resizable(true)
                .build();

        assertEquals(form, modal.getForm());
        assertEquals("编辑用户", modal.getTitle());
        assertEquals("修改后保存", modal.getDescription());
        assertEquals("保存", modal.getOkText());
        assertEquals("返回", modal.getCancelText());
        assertEquals(600, modal.getPreferredWidth());
        assertEquals(true, modal.isResizable());
    }

    @Test
    void widthBelowMinimumIsRejected() {
        JForm<User> form = SwingNext.form(new User()).build();
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> SwingNext.modal(form).width(200));
    }

    @Test
    void formFieldCanBeAddedDirectly() {
        JForm<User> form = SwingNext.form(new User())
                .field(FormField.of("name", "姓名", new JTextField()))
                .build();
        assertNotNull(form);
    }

    public static class User {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
