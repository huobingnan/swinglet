package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JDateTimePicker;
import buddha.swingnext.component.JForm;
import buddha.swingnext.component.JModal;
import buddha.swingnext.component.JSwitch;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Window;

/**
 * JModal Bean 编辑示例。
 */
public final class ModalDemo {

    public enum Role {
        USER, ADMIN
    }

    public static final class User {
        private String id;
        private String name;
        private int age;
        private Role role;
        private boolean active;
        private java.time.LocalDate birthday;
        private String notes;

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

        public java.time.LocalDate getBirthday() {
            return birthday;
        }

        public void setBirthday(java.time.LocalDate birthday) {
            this.birthday = birthday;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }

    private ModalDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            User user = sampleUser();
            JLabel status = SwingNext.label("点击编辑用户").caption().build();
            JButton edit = SwingNext.button("编辑用户").primary().build();
            JFrame frame = SwingNext.frame("swingnext · JModal")
                    .size(680, 420)
                    .center()
                    .content(SwingNext.panel("fill, insets 24", "[grow,fill]", "[]push[]")
                            .add(edit, "alignx left, wrap")
                            .add(status, "growx")
                            .build())
                    .build();
            edit.addActionListener(event -> {
                JModal modal = createModal(frame, user);
                if (modal.showAndWait()) {
                    status.setText("已保存：" + user.getName()
                            + " / " + user.getRole()
                            + " / " + (user.isActive() ? "启用" : "停用"));
                } else {
                    status.setText("已取消");
                }
            });
            frame.setVisible(true);
            return null;
        });
    }

    public static JModal createModal(Window owner, User user) {
        JTextField name = SwingNext.textField().placeholder("姓名").build();
        JTextField age = SwingNext.textField().placeholder("年龄").build();
        JComboBox<Role> role = new JComboBox<>(Role.values());
        JSwitch active = SwingNext.switchButton()
                .compact()
                .tooltip("停用后该用户无法登录")
                .build();
        JDateTimePicker birthday = SwingNext.datePicker().build();

        JTextArea notes = new JTextArea(4, 30);
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(notes);

        JLabel id = new JLabel();

        JForm<User> form = SwingNext.form(user)
                .display("id", "用户 ID", id)
                .field("name", "姓名 *", name)
                .field("age", "年龄 *", age)
                .field("role", "角色", role)
                .field("active", "启用账号", active)
                .field("birthday", "生日", birthday)
                .field("notes", "备注", notesScroll,
                        c -> notes.getText(),
                        (c, value) -> notes.setText(value == null ? "" : String.valueOf(value)))
                .beforeSubmit(candidate -> {
                    if (candidate.getName() == null || candidate.getName().isBlank()) {
                        return "姓名不能为空";
                    }
                    if (candidate.getAge() < 0 || candidate.getAge() > 150) {
                        return "年龄必须在 0 到 150 之间";
                    }
                    return null;
                })
                .build();

        return SwingNext.modal(form)
                .owner(owner)
                .title("编辑用户")
                .description("修改用户资料，带 * 的字段在确认时会校验")
                .beforeClose(content -> form.submit() ? null : form.getErrorMessage())
                .build();
    }

    private static User sampleUser() {
        User user = new User();
        user.setId("U-10086");
        user.setName("Alice");
        user.setAge(30);
        user.setRole(Role.USER);
        user.setActive(true);
        user.setBirthday(java.time.LocalDate.of(1996, 6, 18));
        user.setNotes("负责华东区的客户支持。");
        return user;
    }
}
