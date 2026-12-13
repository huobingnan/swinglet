package buddha.swingnext.component;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JModalTest {

    private User user;
    private JTextField name;
    private JForm<User> form;
    private JModal<User> modal;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setName("Alice");
        name = new JTextField();
        form = new JForm<>(user);
        form.addField(FormField.of("name", "姓名", name));
        modal = new JModal<>(null, form);
        modal.setTitle("编辑用户");
    }

    @Test
    void confirmDelegatesToFormAndReturnsBean() {
        name.setText("Bob");

        modal.confirm();

        assertEquals("Bob", user.getName());
        assertSame(user, modal.getResult());
        assertEquals("", modal.errorTextForTest());
    }

    @Test
    void formValidationErrorKeepsModalOpenAndReturnsNoResult() {
        form.beforeSubmit(candidate -> "姓名不能为空");
        name.setText("Bob");

        modal.confirm();

        assertEquals("Alice", user.getName());
        assertNull(modal.getResult());
        assertTrue(modal.errorTextForTest().contains("姓名不能为空"));
    }

    @Test
    void cancelReturnsNull() {
        modal.confirm();
        modal.cancel();

        assertNull(modal.getResult());
    }

    @Test
    void exposesFormAndConfiguration() {
        modal.setDescription("修改资料");
        modal.setButtonTexts("返回", "保存");
        modal.setPreferredWidth(600);

        assertSame(form, modal.getForm());
        assertEquals("编辑用户", modal.getTitle());
        assertEquals("修改资料", modal.getDescription());
        assertEquals("保存", modal.getOkText());
        assertEquals("返回", modal.getCancelText());
        assertEquals(600, modal.getPreferredWidth());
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
