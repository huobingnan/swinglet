package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 多选 ComboBox。
 *
 * <p>字段区显示选中摘要，下拉区域是带复选框的列表，支持搜索、全选、清空和禁用项。
 * 勾选立即生效；popup 保持打开，外部点击/Esc/“完成”关闭。</p>
 *
 * <p>通常通过 {@code SwingNext.multiSelectComboBox(...)} 创建。</p>
 *
 * @param <E> 选项类型
 */
public final class JMultiSelectComboBox<E> extends JPanel {

    private final MultiSelectModel<E> model = new MultiSelectModel<>();
    private final JLabel summaryLabel = new JLabel();
    private final CopyOnWriteArrayList<Consumer<List<E>>> selectionListeners = new CopyOnWriteArrayList<>();

    private JButton clearButton;
    private JButton arrowButton;
    private MultiSelectPopup<E> popup;
    private String placeholder = "";
    private boolean searchable;
    private boolean selectAllVisible = true;
    private boolean invertVisible = true;
    private boolean clearable = true;
    private int popupHeight = 320;

    public JMultiSelectComboBox() {
        super(new BorderLayout(4, 0));
        setOpaque(true);
        setFocusable(true);
        setBackground(UIManager.getColor("TextField.background"));
        setForeground(UIManager.getColor("TextField.foreground"));
        setFont(UIManager.getFont("TextField.font"));

        summaryLabel.setOpaque(false);
        summaryLabel.setFont(getFont());
        summaryLabel.setBorder(new EmptyBorder(0, 4, 0, 0));
        summaryLabel.setHorizontalAlignment(JLabel.LEFT);
        add(summaryLabel, BorderLayout.CENTER);

        clearButton = createFieldButton("×", "清除选择");
        clearButton.addActionListener(event -> {
            requestFocusInWindow();
            clearSelection();
        });

        arrowButton = createFieldButton("", "展开");
        Icon arrowIcon = UIManager.getIcon("ComboBox.arrowIcon");
        if (arrowIcon != null) {
            arrowButton.setIcon(arrowIcon);
        } else {
            arrowButton.setText("▾");
        }
        arrowButton.addActionListener(event -> {
            requestFocusInWindow();
            togglePopup();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(clearButton);
        actions.add(arrowButton);
        add(actions, BorderLayout.EAST);

        popup = new MultiSelectPopup<>(this);

        MouseAdapter openPopup = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (isEnabled()) {
                    requestFocusInWindow();
                    showPopup();
                }
            }
        };
        addMouseListener(openPopup);
        summaryLabel.addMouseListener(openPopup);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                updateFieldBorder();
            }

            @Override
            public void focusLost(FocusEvent event) {
                updateFieldBorder();
            }
        });
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent event) {
                hidePopup();
            }

            @Override
            public void componentResized(ComponentEvent event) {
                hidePopup();
            }
        });
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && !isShowing()) {
                hidePopup();
            }
        });

        installKeyBindings();
        updateFieldBorder();
        refreshSummary();
        getAccessibleContext().setAccessibleName("多选下拉框");
    }

    // ------------------------------------------------------------------
    // 数据与选择
    // ------------------------------------------------------------------

    public List<E> getItems() {
        return model.getItems();
    }

    public void setItems(Collection<E> items) {
        List<E> before = model.getSelectedItems();
        model.setItems(items == null ? List.of() : items);
        afterSelectionChanged(before);
        if (popup != null) {
            popup.refreshList();
        }
    }

    public List<E> getSelectedItems() {
        return model.getSelectedItems();
    }

    public void setSelectedItems(Collection<E> selectedItems) {
        List<E> before = model.getSelectedItems();
        model.setSelectedItems(selectedItems);
        afterSelectionChanged(before);
    }

    /**
     * 全选所有未禁用选项。
     */
    public void selectAll() {
        selectAllVisible(null);
    }

    void selectAllVisible(String query) {
        List<E> before = model.getSelectedItems();
        model.selectAll(query);
        afterSelectionChanged(before);
    }

    /**
     * 反选所有未禁用选项。
     */
    public void invertSelection() {
        invertVisible(null);
    }

    void invertVisible(String query) {
        List<E> before = model.getSelectedItems();
        model.invert(query);
        afterSelectionChanged(before);
    }

    /**
     * 清空全部已选项（包括禁用项）。
     */
    public void clearSelection() {
        List<E> before = model.getSelectedItems();
        model.clearSelection();
        afterSelectionChanged(before);
    }

    public boolean isSelected(E item) {
        return model.isSelected(item);
    }

    public boolean isItemDisabled(E item) {
        return model.isDisabled(item);
    }

    public String getItemText(E item) {
        return model.getItemText(item);
    }

    public void setItemText(Function<? super E, String> itemText) {
        model.setItemText(itemText);
        refreshSummary();
        if (popup != null) {
            popup.refreshList();
        }
    }

    public void setDisabledPredicate(Predicate<? super E> disabledPredicate) {
        model.setDisabledPredicate(disabledPredicate);
        refreshSummary();
        if (popup != null) {
            popup.refreshList();
        }
    }

    public JMultiSelectComboBox<E> onSelectionChange(Consumer<List<E>> listener) {
        selectionListeners.add(Objects.requireNonNull(listener, "listener"));
        return this;
    }

    public JMultiSelectComboBox<E> removeSelectionListener(Consumer<List<E>> listener) {
        selectionListeners.remove(Objects.requireNonNull(listener, "listener"));
        return this;
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        refreshSummary();
    }

    public void setSearchable(boolean searchable) {
        this.searchable = searchable;
        if (popup != null) {
            popup.refreshMode();
        }
    }

    public void setSelectAllVisible(boolean visible) {
        this.selectAllVisible = visible;
        if (popup != null) {
            popup.refreshActions();
        }
    }

    public void setInvertVisible(boolean visible) {
        this.invertVisible = visible;
        if (popup != null) {
            popup.refreshActions();
        }
    }

    public void setClearable(boolean clearable) {
        this.clearable = clearable;
        refreshSummary();
        if (popup != null) {
            popup.refreshActions();
        }
    }

    public void setPopupHeight(int popupHeight) {
        if (popupHeight <= 0) {
            throw new IllegalArgumentException("popupHeight must be positive");
        }
        this.popupHeight = popupHeight;
    }

    boolean isSearchable() {
        return searchable;
    }

    boolean isSelectAllVisible() {
        return selectAllVisible;
    }

    boolean isInvertVisible() {
        return invertVisible;
    }

    boolean isClearable() {
        return clearable;
    }

    int getPopupHeight() {
        return popupHeight;
    }

    // ------------------------------------------------------------------
    // popup
    // ------------------------------------------------------------------

    public void showPopup() {
        if (!isEnabled() || popup == null || popup.isVisible()) {
            return;
        }
        popup.showPopup();
        updateFieldBorder();
    }

    public void hidePopup() {
        if (popup != null) {
            popup.hidePopup();
        }
        updateFieldBorder();
    }

    public boolean isPopupVisible() {
        return popup != null && popup.isVisible();
    }

    void togglePopup() {
        if (isPopupVisible()) {
            hidePopup();
        } else {
            showPopup();
        }
    }

    void onPopupHidden() {
        updateFieldBorder();
        if (isShowing()) {
            requestFocusInWindow();
        }
    }

    void refreshFieldBorder() {
        updateFieldBorder();
    }

    void toggleItem(E item) {
        List<E> before = model.getSelectedItems();
        model.toggle(item);
        afterSelectionChanged(before);
    }

    List<E> getFilteredItems(String query) {
        return model.getFilteredItems(query);
    }

    MultiSelectPopup<E> popup() {
        return popup;
    }

    String summaryText() {
        List<E> selected = model.getSelectedItems();
        if (selected.isEmpty()) {
            return placeholder == null ? "" : placeholder;
        }
        if (selected.size() == 1) {
            return displayText(selected.get(0));
        }
        if (selected.size() == 2) {
            return displayText(selected.get(0)) + ", " + displayText(selected.get(1));
        }
        return displayText(selected.get(0)) + ", " + displayText(selected.get(1))
                + " +" + (selected.size() - 2);
    }

    // ------------------------------------------------------------------
    // 内部实现
    // ------------------------------------------------------------------

    private void afterSelectionChanged(List<E> before) {
        List<E> after = model.getSelectedItems();
        refreshSummary();
        if (popup != null) {
            popup.selectionChanged();
        }
        if (before.equals(after)) {
            return;
        }
        firePropertyChange("selectedItems", before, after);
        List<E> snapshot = List.copyOf(after);
        Runnable notify = () -> {
            for (Consumer<List<E>> listener : selectionListeners) {
                listener.accept(snapshot);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            notify.run();
        } else {
            SwingUtilities.invokeLater(notify);
        }
    }

    private void refreshSummary() {
        if (summaryLabel == null) {
            return;
        }
        List<E> selected = model.getSelectedItems();
        boolean empty = selected.isEmpty();
        summaryLabel.setText(summaryText());
        Color foreground = empty || !isEnabled()
                ? UIManager.getColor("Label.disabledForeground")
                : getForeground();
        if (foreground == null) {
            foreground = UIManager.getColor("Label.foreground");
        }
        if (foreground != null) {
            summaryLabel.setForeground(foreground);
        }
        summaryLabel.setToolTipText(empty ? null : selected.stream()
                .map(this::displayText)
                .collect(Collectors.joining(", ")));
        if (clearButton != null) {
            clearButton.setVisible(clearable && !empty && isEnabled());
        }
        revalidate();
        repaint();
    }

    private String displayText(E item) {
        return model.getItemText(item);
    }

    private void updateFieldBorder() {
        Color focusColor = UIManager.getColor("Component.focusColor");
        Color borderColor = UIManager.getColor("Component.borderColor");
        boolean focused = isFocusOwner() || (popup != null && popup.isVisible());
        Color color = focused ? focusColor : borderColor;
        if (color == null) {
            color = borderColor == null ? Color.GRAY : borderColor;
        }
        int width = Math.max(1, UIScale.scale(1));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, width, true),
                new EmptyBorder(3, 6, 3, 2)));
    }

    private JButton createFieldButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setFocusable(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setMargin(new Insets(0, 4, 0, 4));
        button.setToolTipText(tooltip);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        return button;
    }

    private void installKeyBindings() {
        InputMap inputMap = getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap actionMap = getActionMap();
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
                "open", event -> showPopup());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                "openEnter", event -> showPopup());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0),
                "openDown", event -> showPopup());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, InputEvent.ALT_DOWN_MASK),
                "openAltDown", event -> showPopup());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                "close", event -> hidePopup());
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

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (summaryLabel != null) {
            summaryLabel.setFont(font);
        }
        if (popup != null) {
            popup.setFont(font);
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setFocusable(enabled);
        if (summaryLabel != null) {
            summaryLabel.setEnabled(enabled);
        }
        if (clearButton != null) {
            clearButton.setEnabled(enabled);
        }
        if (arrowButton != null) {
            arrowButton.setEnabled(enabled);
        }
        if (!enabled) {
            hidePopup();
        }
        Color background = UIManager.getColor(enabled
                ? "TextField.background"
                : "TextField.disabledBackground");
        if (background != null) {
            setBackground(background);
        }
        refreshSummary();
        updateFieldBorder();
    }
}
