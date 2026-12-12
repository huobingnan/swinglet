package buddha.swingnext.component;

import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;

/**
 * 多选列表的复选框行渲染器。
 */
final class CheckListRenderer<E> extends JCheckBox implements ListCellRenderer<E> {

    private final JMultiSelectComboBox<E> owner;

    CheckListRenderer(JMultiSelectComboBox<E> owner) {
        this.owner = owner;
        setOpaque(true);
        setFocusable(false);
        setBorder(new EmptyBorder(2, 8, 2, 8));
        setFont(UIManager.getFont("List.font"));
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends E> list, E value, int index,
                                                  boolean selected, boolean cellHasFocus) {
        setText(owner.getItemText(value));
        setSelected(owner.isSelected(value));
        setEnabled(!owner.isItemDisabled(value));

        Color background = selected ? list.getSelectionBackground() : list.getBackground();
        if (background == null) {
            background = UIManager.getColor("List.background");
        }
        Color foreground = selected ? list.getSelectionForeground() : list.getForeground();
        if (foreground == null) {
            foreground = UIManager.getColor("List.foreground");
        }
        if (owner.isItemDisabled(value)) {
            Color disabled = UIManager.getColor("Label.disabledForeground");
            if (disabled != null) {
                foreground = disabled;
            }
        }
        setBackground(background);
        setForeground(foreground);
        return this;
    }
}
