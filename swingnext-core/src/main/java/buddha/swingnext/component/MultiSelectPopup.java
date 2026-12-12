package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.DefaultListModel;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 多选 ComboBox 的弹层：搜索、复选框列表、全选/清空/完成。
 */
final class MultiSelectPopup<E> extends JPopupMenu {

    private static final String CARD_LIST = "list";
    private static final String CARD_EMPTY = "empty";

    private final JMultiSelectComboBox<E> owner;
    private final JTextField searchField;
    private final JPanel searchPanel;
    private final DefaultListModel<E> listModel = new DefaultListModel<>();
    private final JList<E> list = new JList<>(listModel);
    private final JPanel cards = new JPanel(new CardLayout());
    private final JLabel emptyLabel;
    private final JButton selectAllButton;
    private final JButton invertButton;
    private final JButton clearButton;
    private final JButton doneButton;

    MultiSelectPopup(JMultiSelectComboBox<E> owner) {
        this.owner = owner;
        setFocusable(true);
        setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout(0, 4));
        content.setBorder(new EmptyBorder(6, 6, 6, 6));
        content.setOpaque(false);

        searchField = new JTextField();
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "搜索…");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshList();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshList();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshList();
            }
        });
        searchPanel = new JPanel(new BorderLayout());
        searchPanel.setOpaque(false);
        searchPanel.add(searchField, BorderLayout.CENTER);
        content.add(searchPanel, BorderLayout.NORTH);

        list.setCellRenderer(new CheckListRenderer<>(owner));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(28);
        list.setVisibleRowCount(8);
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                toggleAt(event.getPoint());
            }
        });
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(null);

        emptyLabel = new JLabel("无匹配项", SwingConstants.CENTER);
        emptyLabel.setForeground(UIManager.getColor("Label.disabledForeground"));
        cards.add(scrollPane, CARD_LIST);
        cards.add(emptyLabel, CARD_EMPTY);
        content.add(cards, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        actions.setOpaque(false);
        selectAllButton = linkButton("全选", event ->
                owner.selectAllVisible(currentQuery()));
        invertButton = linkButton("反选", event ->
                owner.invertVisible(currentQuery()));
        invertButton.setToolTipText("反选当前筛选结果");
        clearButton = linkButton("清空", event -> owner.clearSelection());
        doneButton = linkButton("完成", event -> owner.hidePopup());
        actions.add(selectAllButton);
        actions.add(invertButton);
        actions.add(clearButton);
        footer.add(actions, BorderLayout.WEST);
        footer.add(doneButton, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
        installKeyBindings();
        addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent event) {
                // no-op
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent event) {
                owner.onPopupHidden();
                searchField.setText("");
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent event) {
                owner.onPopupHidden();
            }
        });

        refreshMode();
        refreshActions();
        refreshList();
    }

    void refreshMode() {
        boolean searchable = owner.isSearchable();
        searchPanel.setVisible(searchable);
        if (!searchable) {
            searchField.setText("");
        }
        revalidate();
        repaint();
    }

    void refreshActions() {
        selectAllButton.setVisible(owner.isSelectAllVisible());
        invertButton.setVisible(owner.isInvertVisible());
        clearButton.setVisible(owner.isClearable());
        revalidate();
        repaint();
    }

    void refreshList() {
        String query = currentQuery();
        List<E> visible = owner.getFilteredItems(query);
        E previous = list.getSelectedValue();

        listModel.clear();
        for (E item : visible) {
            listModel.addElement(item);
        }
        if (!visible.isEmpty()) {
            if (previous != null && visible.contains(previous)) {
                list.setSelectedValue(previous, false);
            } else {
                list.setSelectedIndex(0);
            }
        }

        CardLayout layout = (CardLayout) cards.getLayout();
        layout.show(cards, visible.isEmpty() ? CARD_EMPTY : CARD_LIST);
        revalidate();
        repaint();
    }

    void selectionChanged() {
        list.repaint();
    }

    void setSearchText(String text) {
        searchField.setText(text == null ? "" : text);
    }

    int visibleItemCount() {
        return listModel.size();
    }

    void showPopup() {
        if (!owner.isShowing()) {
            return;
        }
        refreshMode();
        refreshActions();
        refreshList();

        int width = Math.max(260, owner.getWidth());
        int height = owner.getPopupHeight();
        setPopupSize(new Dimension(width, height));

        Point location = owner.getLocationOnScreen();
        Rectangle screen = owner.getGraphicsConfiguration().getBounds();
        int y = owner.getHeight();
        if (location.y + y + height > screen.y + screen.height) {
            y = -height;
        }
        show(owner, 0, y);
        updateFieldFocus();
        SwingUtilities.invokeLater(() -> {
            if (owner.isSearchable()) {
                searchField.requestFocusInWindow();
            } else if (!listModel.isEmpty()) {
                list.requestFocusInWindow();
            }
        });
    }

    void hidePopup() {
        setVisible(false);
    }

    void updateFieldFocus() {
        owner.refreshFieldBorder();
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (searchField != null) {
            searchField.setFont(font);
        }
        if (list != null) {
            list.setFont(font);
        }
        if (selectAllButton != null) {
            selectAllButton.setFont(font);
            clearButton.setFont(font);
            doneButton.setFont(font);
        }
    }

    private String currentQuery() {
        return owner.isSearchable() ? searchField.getText() : "";
    }

    private void toggleAt(Point point) {
        int index = list.locationToIndex(point);
        if (index < 0) {
            return;
        }
        Rectangle bounds = list.getCellBounds(index, index);
        if (bounds == null || !bounds.contains(point)) {
            return;
        }
        E item = listModel.getElementAt(index);
        if (owner.isItemDisabled(item)) {
            return;
        }
        owner.toggleItem(item);
        list.setSelectedIndex(index);
        list.repaint();
    }

    private void installKeyBindings() {
        InputMap listInput = list.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap listActions = list.getActionMap();
        bind(listInput, listActions, KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
                "toggle", event -> toggleSelected());
        bind(listInput, listActions, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                "toggleEnter", event -> toggleSelected());
        bind(listInput, listActions, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                "close", event -> owner.hidePopup());
        bind(listInput, listActions, KeyStroke.getKeyStroke(KeyEvent.VK_A, KeyEvent.CTRL_DOWN_MASK),
                "selectAll", event -> owner.selectAllVisible(currentQuery()));

        InputMap searchInput = searchField.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap searchActions = searchField.getActionMap();
        bind(searchInput, searchActions, KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0),
                "focusList", event -> {
                    if (!listModel.isEmpty()) {
                        list.requestFocusInWindow();
                        list.setSelectedIndex(0);
                    }
                });
        bind(searchInput, searchActions, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                "close", event -> owner.hidePopup());
    }

    private void toggleSelected() {
        E item = list.getSelectedValue();
        if (item == null || owner.isItemDisabled(item)) {
            return;
        }
        owner.toggleItem(item);
        list.repaint();
    }

    private static void bind(InputMap inputMap, ActionMap actionMap, KeyStroke keyStroke,
                             String name, ActionListener listener) {
        inputMap.put(keyStroke, name);
        actionMap.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                listener.actionPerformed(event);
            }
        });
    }

    private static JButton linkButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFocusable(false);
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        button.addActionListener(listener);
        return button;
    }
}
