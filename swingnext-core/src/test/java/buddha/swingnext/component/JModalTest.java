package buddha.swingnext.component;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JModalTest {

    private User user;
    private JTextField nameField;
    private JTextField ageField;
    private JComboBox<Role> roleCombo;
    private JSwitch activeSwitch;
    private JLabel idLabel;
    private JModal<User> modal;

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

        modal = new JModal<>(null, user);
        modal.addField(ModalField.of("id", "ID", idLabel).readOnly());
        modal.addField(ModalField.of("name", "姓名", nameField));
        modal.addField(ModalField.of("age", "年龄", ageField));
        modal.addField(ModalField.of("role", "角色", roleCombo));
        modal.addField(ModalField.of("active", "状态", activeSwitch));
        modal.resetFromBean();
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

        modal.confirm();

        assertEquals("Bob", user.getName());
        assertEquals(42, user.getAge());
        assertEquals(Role.ADMIN, user.getRole());
        assertEquals(false, user.isActive());
        assertEquals("", modal.errorTextForTest());
        assertSame(user, modal.getResult());
    }

    @Test
    void readOnlyFieldIsNotWritten() {
        idLabel.setText("changed");
        modal.confirm();

        assertEquals("U-1", user.getId());
    }

    @Test
    void invalidNumberIsRejectedAndBeanIsUnchanged() {
        ageField.setText("not-a-number");

        modal.confirm();

        assertEquals(30, user.getAge());
        assertTrue(modal.errorTextForTest().contains("年龄"));
        assertNull(modal.getResult());
    }

    @Test
    void beforeCloseCanVetoAndRollsBackBean() {
        modal.setBeforeClose(candidate -> {
            assertEquals("Bob", candidate.getName());
            return "姓名不能为空";
        });
        nameField.setText("Bob");
        ageField.setText("42");

        modal.confirm();

        assertEquals("Alice", user.getName());
        assertEquals(30, user.getAge());
        assertTrue(modal.errorTextForTest().contains("姓名不能为空"));
        assertNull(modal.getResult());
    }

    @Test
    void beforeCloseAllowClosesAndReturnsBean() {
        AtomicReference<User> validated = new AtomicReference<>();
        modal.setBeforeClose(candidate -> {
            validated.set(candidate);
            return null;
        });
        nameField.setText("Bob");

        modal.confirm();

        assertSame(user, validated.get());
        assertEquals("Bob", user.getName());
        assertTrue(modal.errorTextForTest().isBlank());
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
