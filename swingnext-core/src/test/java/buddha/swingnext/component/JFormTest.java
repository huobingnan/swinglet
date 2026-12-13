package buddha.swingnext.component;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JFormTest {

    private User user;
    private JTextField nameField;
    private JTextField ageField;
    private JComboBox<Role> roleCombo;
    private JSwitch activeSwitch;
    private JLabel idLabel;
    private JForm<User> form;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId("U-1");
        user.setName("Alice");
        user.setAge(30);
        user.setRole(Role.USER);
        user.setActive(true);

        nameField = new JTextField();
        ageField = new JTextField();
        roleCombo = new JComboBox<>(Role.values());
        activeSwitch = new JSwitch("启用");
        idLabel = new JLabel();

        form = new JForm<>(user);
        form.addField(FormField.of("id", "ID", idLabel).readOnly());
        form.addField(FormField.of("name", "姓名", nameField));
        form.addField(FormField.of("age", "年龄", ageField));
        form.addField(FormField.of("role", "角色", roleCombo));
        form.addField(FormField.of("active", "状态", activeSwitch));
        form.resetFromBean();
    }

    @Test
    void initializesFieldsFromBean() {
        assertEquals("U-1", idLabel.getText());
        assertEquals("Alice", nameField.getText());
        assertEquals("30", ageField.getText());
        assertEquals(Role.USER, roleCombo.getSelectedItem());
        assertTrue(activeSwitch.isSelected());
    }

    @Test
    void confirmWritesConvertedValuesBackToBean() {
        nameField.setText("Bob");
        ageField.setText("42");
        roleCombo.setSelectedItem(Role.ADMIN);
        activeSwitch.setSelected(false);

        assertTrue(form.submit());

        assertEquals("Bob", user.getName());
        assertEquals(42, user.getAge());
        assertEquals(Role.ADMIN, user.getRole());
        assertEquals(false, user.isActive());
        assertEquals("", form.getErrorMessage());
        assertSame(user, form.getBean());
    }

    @Test
    void readOnlyFieldIsNotWritten() {
        idLabel.setText("changed");
        assertTrue(form.submit());

        assertEquals("U-1", user.getId());
    }

    @Test
    void invalidNumberIsRejectedAndBeanIsUnchanged() {
        ageField.setText("not-a-number");

        assertFalse(form.submit());

        assertEquals(30, user.getAge());
        assertTrue(form.getErrorMessage().contains("年龄"));
        assertSame(user, form.getBean());
    }

    @Test
    void beforeSubmitCanVetoAndRollsBackBean() {
        form.beforeSubmit(candidate -> {
            assertEquals("Bob", candidate.getName());
            return "姓名不能为空";
        });
        nameField.setText("Bob");
        ageField.setText("42");

        assertFalse(form.submit());

        assertEquals("Alice", user.getName());
        assertEquals(30, user.getAge());
        assertTrue(form.getErrorMessage().contains("姓名不能为空"));
        assertSame(user, form.getBean());
    }

    @Test
    void beforeSubmitAllowsSubmitAndReturnsBean() {
        AtomicReference<User> validated = new AtomicReference<>();
        form.beforeSubmit(candidate -> {
            validated.set(candidate);
            return null;
        });
        nameField.setText("Bob");

        assertTrue(form.submit());

        assertSame(user, validated.get());
        assertEquals("Bob", user.getName());
        assertTrue(form.getErrorMessage().isBlank());
    }

    private enum Role {
        USER, ADMIN
    }

    public static class User {
        private String id;
        private String name;
        private int age;
        private Role role;
        private boolean active;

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

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }
}
