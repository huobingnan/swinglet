package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JMultiSelectComboBox;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.List;

/**
 * 多选 ComboBox 示例。
 */
public final class MultiSelectComboBoxDemo {

    private MultiSelectComboBoxDemo() {
    }

    public record User(String name, boolean disabled) {
        @Override
        public String toString() {
            return name;
        }
    }

    static final List<User> USERS = List.of(
            new User("Alice", false),
            new User("Bob", false),
            new User("Carol", false),
            new User("David", true),
            new User("Eve", false),
            new User("Frank", false)
    );

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(MultiSelectComboBoxDemo::show);
    }

    private static void show() {
        JLabel status = Swinglet.label("尚未选择用户").muted().build();

        JMultiSelectComboBox<User> combo = Swinglet.multiSelectComboBox(USERS)
                .itemText(User::name)
                .placeholder("选择用户")
                .searchable(true)
                .selectedItems(List.of(USERS.get(0)))
                .disabledPredicate(User::disabled)
                .build();
        updateStatus(status, combo.getSelectedItems());
        combo.onSelectionChange(selected -> updateStatus(status, selected));

        JPanel content = Swinglet.panel("fill, insets 24", "[grow,fill]", "[]12[]")
                .add(Swinglet.label("多选 ComboBox").title(), "growx, wrap")
                .add(combo, "growx, wrap")
                .add(status, "growx")
                .build();

        Swinglet.frame("JMultiSelectComboBox · swinglet")
                .size(620, 260)
                .center()
                .content(content)
                .show();
    }

    private static void updateStatus(JLabel status, List<User> selected) {
        status.setText(selected.isEmpty()
                ? "尚未选择用户"
                : "已选择：" + selected.stream().map(User::name).toList());
    }
}
