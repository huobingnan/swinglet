package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeCellRenderer;
import javax.swing.tree.TreePath;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * 树选择器。
 *
 * <p>参考 Ant Design TreeSelect：输入框展示选中项，下拉树选择，支持搜索、
 * 多选、树形复选框、禁用节点和清空。</p>
 *
 * <pre>{@code
 * JTreeSelect<String> treeSelect = SwingNext.treeSelect(List.of(
 *                 TreeSelectNode.of("design", "设计").child(
 *                         TreeSelectNode.of("ui", "UI 设计"),
 *                         TreeSelectNode.of("ux", "UX 设计"))))
 *         .multiple(true)
 *         .checkable(true)
 *         .showSearch(true)
 *         .build();
 * }</pre>
 *
 * @param <T> 值类型
 */
public final class JTreeSelect<T> extends JPanel {

    private final List<TreeSelectNode<T>> roots = new ArrayList<>();
    private final Map<T, TreeSelectNode<T>> byValue = new LinkedHashMap<>();
    private final Set<T> selectedValues = new LinkedHashSet<>();
    private final JPanel tagsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
    private final JButton clearButton = new JButton("×");
    private final JButton arrowButton = new JButton("▾");
    private final JTextField searchField = new JTextField();
    private final JTree tree = new JTree(new DefaultTreeModel(new DefaultMutableTreeNode()));
    private final CardLayout treeCardsLayout = new CardLayout();
    private final JPanel treeCards = new JPanel(treeCardsLayout);
    private final JLabel emptyLabel = new JLabel("无匹配结果", JLabel.CENTER);
    private final JPanel popupContent = new JPanel(new BorderLayout(0, 8));
    private JWindow popupWindow;

    private boolean multiple;
    private boolean checkable;
    private boolean showSearch = true;
    private boolean allowClear = true;
    private boolean expandAll = true;
    private String placeholder = "请选择";
    private BiConsumer<List<T>, List<String>> onChange;

    public JTreeSelect() {
        super(new BorderLayout());
        setOpaque(true);
        setBackground(background());
        setFocusable(true);
        setPreferredSize(new Dimension(320, 36));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        tagsPanel.setOpaque(false);
        add(tagsPanel, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        clearButton.setFocusable(false);
        clearButton.setToolTipText("清空");
        clearButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        clearButton.setMargin(new java.awt.Insets(0, 2, 0, 2));
        clearButton.addActionListener(event -> clearSelection());
        arrowButton.setFocusable(false);
        arrowButton.setToolTipText("展开");
        arrowButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        arrowButton.setMargin(new java.awt.Insets(0, 2, 0, 2));
        arrowButton.addActionListener(event -> togglePopup());
        actions.add(clearButton);
        actions.add(arrowButton);
        add(actions, BorderLayout.EAST);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    openPopup();
                }
            }
        });
        tagsPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    openPopup();
                }
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                updateBorder();
            }

            @Override
            public void focusLost(FocusEvent event) {
                updateBorder();
            }
        });
        installKeyboard();

        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "搜索");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                rebuildTree();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                rebuildTree();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                rebuildTree();
            }
        });

        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.setRowHeight(28);
        tree.setCellRenderer(new Renderer());
        tree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    TreePath path = tree.getPathForLocation(event.getX(), event.getY());
                    if (path == null) {
                        return;
                    }
                    if (path.getLastPathComponent() instanceof DefaultMutableTreeNode treeNode
                            && treeNode.getUserObject() instanceof TreeSelectNode<?> raw) {
                        @SuppressWarnings("unchecked")
                        TreeSelectNode<T> node = (TreeSelectNode<T>) raw;
                        Rectangle bounds = tree.getPathBounds(path);
                        if (!node.getChildren().isEmpty() && bounds != null
                                && event.getX() < bounds.x + 18) {
                            return;
                        }
                        toggleNode(node);
                    }
                }
            }
        });

        JScrollPane treeScroll = new JScrollPane(tree);
        treeScroll.setBorder(null);
        treeScroll.getVerticalScrollBar().setUnitIncrement(16);
        treeScroll.setPreferredSize(new Dimension(300, 260));

        emptyLabel.setForeground(muted());
        emptyLabel.setOpaque(false);
        treeCards.setOpaque(false);
        treeCards.add(treeScroll, "tree");
        treeCards.add(emptyLabel, "empty");

        popupContent.setBorder(new EmptyBorder(8, 8, 8, 8));
        popupContent.setBackground(background());
        popupContent.add(searchField, BorderLayout.NORTH);
        popupContent.add(treeCards, BorderLayout.CENTER);

        updateBorder();
        refreshDisplay();
        rebuildTree();
    }

    // ------------------------------------------------------------------
    // API
    // ------------------------------------------------------------------

    public void setItems(Collection<TreeSelectNode<T>> nodes) {
        roots.clear();
        if (nodes != null) {
            roots.addAll(nodes);
        }
        byValue.clear();
        for (TreeSelectNode<T> root : roots) {
            flatten(root);
        }
        selectedValues.retainAll(byValue.keySet());
        refreshDisplay();
        rebuildTree();
    }

    public List<TreeSelectNode<T>> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(roots));
    }

    public List<T> getSelectedValues() {
        return new ArrayList<>(selectedValues);
    }

    public List<String> getSelectedLabels() {
        List<String> labels = new ArrayList<>();
        for (T value : selectedValues) {
            TreeSelectNode<T> node = byValue.get(value);
            if (node != null) {
                labels.add(node.getTitle());
            }
        }
        return labels;
    }

    public void setSelectedValues(Collection<T> values) {
        selectedValues.clear();
        if (values != null) {
            for (T value : values) {
                if (byValue.containsKey(value)) {
                    selectedValues.add(value);
                }
            }
        }
        refreshDisplay();
        tree.repaint();
    }

    public boolean isMultiple() {
        return multiple;
    }

    public void setMultiple(boolean multiple) {
        this.multiple = multiple;
        if (!multiple) {
            checkable = false;
        }
        if (!multiple && selectedValues.size() > 1) {
            T first = selectedValues.iterator().next();
            selectedValues.clear();
            selectedValues.add(first);
        }
        refreshDisplay();
        tree.repaint();
    }

    public boolean isCheckable() {
        return checkable;
    }

    public void setCheckable(boolean checkable) {
        this.checkable = checkable;
        if (checkable) {
            multiple = true;
        }
        tree.repaint();
    }

    public boolean isShowSearch() {
        return showSearch;
    }

    public void setShowSearch(boolean showSearch) {
        this.showSearch = showSearch;
        searchField.setVisible(showSearch);
        popupContent.revalidate();
    }

    public boolean isAllowClear() {
        return allowClear;
    }

    public void setAllowClear(boolean allowClear) {
        this.allowClear = allowClear;
        refreshDisplay();
    }

    public boolean isExpandAll() {
        return expandAll;
    }

    public void setExpandAll(boolean expandAll) {
        this.expandAll = expandAll;
        rebuildTree();
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "请选择" : placeholder;
        refreshDisplay();
    }

    public void setOnChange(BiConsumer<List<T>, List<String>> onChange) {
        this.onChange = onChange;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (clearButton != null) {
            clearButton.setEnabled(enabled);
        }
        if (arrowButton != null) {
            arrowButton.setEnabled(enabled);
        }
        setCursor(enabled
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        if (!enabled) {
            closePopup();
        }
        if (clearButton != null) {
            updateBorder();
        }
    }

    public void setDisabled(boolean disabled) {
        setEnabled(!disabled);
    }

    public boolean isPopupVisible() {
        return popupWindow != null && popupWindow.isVisible();
    }

    public void openPopup() {
        if (!isEnabled() || isPopupVisible()) {
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        if (owner == null) {
            return;
        }
        if (!searchField.getText().isEmpty()) {
            searchField.setText("");
        }
        rebuildTree();
        if (popupWindow == null || popupWindow.getOwner() != owner) {
            if (popupWindow != null) {
                popupWindow.dispose();
            }
            popupWindow = new JWindow(owner);
            popupWindow.getContentPane().add(popupContent);
            popupWindow.addWindowFocusListener(new WindowAdapter() {
                @Override
                public void windowLostFocus(WindowEvent event) {
                    closePopup();
                }
            });
        }
        int width = Math.max(getWidth(), 280);
        int height = 320;
        Point location = getLocationOnScreen();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int x = Math.max(screen.x, Math.min(location.x, screen.x + screen.width - width));
        int y = location.y + getHeight() + 2;
        if (y + height > screen.y + screen.height) {
            y = Math.max(screen.y, location.y - height - 2);
        }
        popupWindow.setBounds(x, y, width, height);
        popupWindow.setVisible(true);
        popupWindow.toFront();
        SwingUtilities.invokeLater(() -> {
            if (searchField.isShowing()) {
                searchField.requestFocusInWindow();
            }
        });
    }

    public void closePopup() {
        if (popupWindow != null) {
            popupWindow.setVisible(false);
        }
        requestFocusInWindow();
    }

    private void togglePopup() {
        if (isPopupVisible()) {
            closePopup();
        } else {
            openPopup();
        }
    }

    private void clearSelection() {
        if (selectedValues.isEmpty()) {
            return;
        }
        selectedValues.clear();
        refreshDisplay();
        tree.repaint();
        notifyChange();
    }

    private void toggleNode(TreeSelectNode<T> node) {
        if (node.isDisabled() || !node.isSelectable()) {
            return;
        }
        if (!multiple) {
            selectedValues.clear();
            selectedValues.add(node.getValue());
            refreshDisplay();
            tree.repaint();
            closePopup();
            notifyChange();
            return;
        }
        if (checkable) {
            boolean selected = selectedValues.contains(node.getValue());
            setSubtreeSelected(node, !selected);
        } else if (!selectedValues.remove(node.getValue())) {
            selectedValues.add(node.getValue());
        }
        refreshDisplay();
        tree.repaint();
        notifyChange();
    }

    private void setSubtreeSelected(TreeSelectNode<T> node, boolean selected) {
        if (node.isDisabled() || !node.isSelectable()) {
            return;
        }
        if (selected) {
            selectedValues.add(node.getValue());
        } else {
            selectedValues.remove(node.getValue());
        }
        for (TreeSelectNode<T> child : node.getChildren()) {
            setSubtreeSelected(child, selected);
        }
    }

    private void notifyChange() {
        if (onChange != null) {
            onChange.accept(getSelectedValues(), getSelectedLabels());
        }
    }

    private void flatten(TreeSelectNode<T> node) {
        byValue.put(node.getValue(), node);
        for (TreeSelectNode<T> child : node.getChildren()) {
            flatten(child);
        }
    }

    // ------------------------------------------------------------------
    // 显示 / 树
    // ------------------------------------------------------------------

    private void refreshDisplay() {
        tagsPanel.removeAll();
        if (selectedValues.isEmpty()) {
            JLabel placeholderLabel = new JLabel(placeholder);
            placeholderLabel.setForeground(muted());
            placeholderLabel.setFont(baseFont());
            installOpenListener(placeholderLabel);
            tagsPanel.add(placeholderLabel);
        } else {
            for (T value : selectedValues) {
                TreeSelectNode<T> node = byValue.get(value);
                if (node == null) {
                    continue;
                }
                JLabel tag = new JLabel(node.getTitle());
                tag.setFont(baseFont());
                tag.setForeground(foreground());
                if (multiple) {
                    tag.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(borderColor(), 1, true),
                            new EmptyBorder(1, 6, 1, 6)));
                    tag.setOpaque(true);
                    tag.setBackground(chipBackground());
                }
                installOpenListener(tag);
                tagsPanel.add(tag);
            }
        }
        clearButton.setVisible(allowClear && !selectedValues.isEmpty());
        revalidate();
        repaint();
    }

    private void installOpenListener(Component component) {
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    openPopup();
                }
            }
        });
    }

    private void updateBorder() {
        Color color = hasFocus() ? ACCENT : borderColor();
        Border line = new LineBorder(color, hasFocus() ? 2 : 1, true);
        setBorder(BorderFactory.createCompoundBorder(line,
                new EmptyBorder(2, 8, 2, 4)));
    }

    private void installKeyboard() {
        getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "open");
        getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "open");
        getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, KeyEvent.ALT_DOWN_MASK), "open");
        getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        getActionMap().put("open", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                openPopup();
            }
        });
        getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                closePopup();
            }
        });
    }

    private void rebuildTree() {
        String query = showSearch
                ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        DefaultMutableTreeNode root = new DefaultMutableTreeNode();
        boolean any = false;
        for (TreeSelectNode<T> node : roots) {
            if (appendNode(root, node, query, false)) {
                any = true;
            }
        }
        tree.setModel(new DefaultTreeModel(root));
        if (any) {
            if (expandAll || !query.isBlank()) {
                for (int i = 0; i < tree.getRowCount(); i++) {
                    tree.expandRow(i);
                }
            }
            treeCardsLayout.show(treeCards, "tree");
        } else {
            emptyLabel.setText(roots.isEmpty() ? "暂无数据" : "无匹配结果");
            treeCardsLayout.show(treeCards, "empty");
        }
        tree.repaint();
    }

    private boolean appendNode(DefaultMutableTreeNode parent,
                               TreeSelectNode<T> node, String query, boolean includeAll) {
        boolean selfMatch = includeAll || query.isBlank()
                || node.getTitle().toLowerCase(Locale.ROOT).contains(query);
        DefaultMutableTreeNode treeNode = new DefaultMutableTreeNode(node);
        boolean childAdded = false;
        for (TreeSelectNode<T> child : node.getChildren()) {
            if (appendNode(treeNode, child, query, selfMatch)) {
                childAdded = true;
            }
        }
        if (selfMatch || childAdded) {
            parent.add(treeNode);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // 渲染
    // ------------------------------------------------------------------

    private final class Renderer implements TreeCellRenderer {

        @Override
        public Component getTreeCellRendererComponent(JTree source, Object value,
                                                      boolean selected, boolean expanded,
                                                      boolean leaf, int row,
                                                      boolean hasFocus) {
            DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) value;
            Object userObject = treeNode.getUserObject();
            JPanel rowPanel = new JPanel(new MigLayout(
                    "insets 0 4, fillx", "[18!]6[grow,fill]", "[]"));
            rowPanel.setOpaque(false);
            if (!(userObject instanceof TreeSelectNode<?> raw)) {
                return rowPanel;
            }
            @SuppressWarnings("unchecked")
            TreeSelectNode<T> node = (TreeSelectNode<T>) raw;
            if (checkable) {
                JCheckBox check = new JCheckBox();
                check.setOpaque(false);
                check.setFocusable(false);
                check.setSelected(selectedValues.contains(node.getValue()));
                check.setEnabled(!node.isDisabled() && node.isSelectable());
                rowPanel.add(check, "aligny center");
            }
            JLabel label = new JLabel(node.getTitle());
            label.setFont(baseFont());
            label.setForeground(node.isDisabled() ? muted() : foreground());
            rowPanel.add(label, "growx, aligny center");
            return rowPanel;
        }
    }

    private static final Color ACCENT = new Color(0x2563EB);

    private static Font baseFont() {
        Font base = UIManager.getFont("Label.font");
        return base != null ? base : new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    }

    private static Color background() {
        Color color = UIManager.getColor("Panel.background");
        return color != null ? color : Color.WHITE;
    }

    private static Color foreground() {
        Color color = UIManager.getColor("Label.foreground");
        return color != null ? color : Color.BLACK;
    }

    private static Color muted() {
        Color color = UIManager.getColor("Label.disabledForeground");
        return color != null ? color : new Color(0x6B7280);
    }

    private static Color borderColor() {
        return FlatLaf.isLafDark() ? new Color(0x4B5563) : new Color(0xD1D5DB);
    }

    private static Color chipBackground() {
        return FlatLaf.isLafDark() ? new Color(0x374151) : new Color(0xF3F4F6);
    }
}
