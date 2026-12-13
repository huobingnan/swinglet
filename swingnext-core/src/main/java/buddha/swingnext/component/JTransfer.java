package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * 穿梭框。
 *
 * <p>参考 Ant Design Transfer：左右两个列表、搜索、全选、复选框、中间移动按钮，
 * 支持禁用项、目标 key 初始化和自定义行内容。</p>
 *
 * <pre>{@code
 * JTransfer<String> transfer = SwingNext.transfer(List.of(
 *                 TransferItem.of("alice", "Alice"),
 *                 TransferItem.of("bob", "Bob")))
 *         .targetKeys(List.of("bob"))
 *         .titles("待选", "已选")
 *         .onChange((source, target) -> System.out.println(target))
 *         .build();
 * }</pre>
 *
 * @param <T> 值类型
 */
public final class JTransfer<T> extends JPanel {

    private final List<TransferItem<T>> allItems = new ArrayList<>();
    private final Set<T> targetKeys = new LinkedHashSet<>();
    private final Set<T> sourceSelected = new LinkedHashSet<>();
    private final Set<T> targetSelected = new LinkedHashSet<>();
    private final ListPanel sourcePanel;
    private final ListPanel targetPanel;
    private final JButton toTarget = new JButton("›");
    private final JButton toSource = new JButton("‹");
    private TransferRenderer<T> renderer;
    private BiConsumer<List<T>, List<T>> onChange;
    private String sourceTitle = "待选";
    private String targetTitle = "已选";
    private boolean showSearch = true;
    private boolean showSelectAll = true;

    public JTransfer() {
        super(new MigLayout("insets 0, fill", "[grow,fill]12[36!]12[grow,fill]",
                "[grow,fill]"));
        setOpaque(false);
        setPreferredSize(new Dimension(680, 400));

        sourcePanel = new ListPanel(true);
        targetPanel = new ListPanel(false);
        add(sourcePanel, "grow");
        add(centerPanel(), "growy");
        add(targetPanel, "grow");
        refresh();
    }

    private JPanel centerPanel() {
        JPanel center = new JPanel(new MigLayout("insets 0, fill, wrap 1", "[36!]",
                "push[]10[]push"));
        center.setOpaque(false);
        styleMoveButton(toTarget, "移到右侧");
        styleMoveButton(toSource, "移到左侧");
        toTarget.addActionListener(event -> moveSelectedToTarget());
        toSource.addActionListener(event -> moveSelectedToSource());
        center.add(toTarget, "w 32!, h 32!, alignx center");
        center.add(toSource, "w 32!, h 32!, alignx center");
        return center;
    }

    private static void styleMoveButton(JButton button, String tooltip) {
        button.setToolTipText(tooltip);
        button.setMargin(new java.awt.Insets(2, 4, 2, 4));
        button.setFocusable(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 15f));
    }

    // ------------------------------------------------------------------
    // 数据 / API
    // ------------------------------------------------------------------

    public List<TransferItem<T>> getSourceItems() {
        List<TransferItem<T>> result = new ArrayList<>();
        for (TransferItem<T> item : allItems) {
            if (!targetKeys.contains(item.getValue())) {
                result.add(item);
            }
        }
        return result;
    }

    public List<TransferItem<T>> getTargetItems() {
        List<TransferItem<T>> result = new ArrayList<>();
        for (TransferItem<T> item : allItems) {
            if (targetKeys.contains(item.getValue())) {
                result.add(item);
            }
        }
        return result;
    }

    public List<T> getSourceValues() {
        return getSourceItems().stream().map(TransferItem::getValue).toList();
    }

    public List<T> getTargetValues() {
        return getTargetItems().stream().map(TransferItem::getValue).toList();
    }

    public List<T> getTargetKeys() {
        return new ArrayList<>(targetKeys);
    }

    public Set<T> getSelectedSourceKeys() {
        return Collections.unmodifiableSet(sourceSelected);
    }

    public Set<T> getSelectedTargetKeys() {
        return Collections.unmodifiableSet(targetSelected);
    }

    public void setItems(Collection<TransferItem<T>> items) {
        allItems.clear();
        Set<T> seen = new LinkedHashSet<>();
        if (items != null) {
            for (TransferItem<T> item : items) {
                if (seen.add(item.getValue())) {
                    allItems.add(item);
                }
            }
        }
        targetKeys.retainAll(seen);
        sourceSelected.retainAll(seen);
        targetSelected.retainAll(seen);
        refresh();
    }

    public void setTargetKeys(Collection<T> keys) {
        targetKeys.clear();
        if (keys != null) {
            targetKeys.addAll(keys);
        }
        targetKeys.retainAll(allValues());
        refresh();
    }

    public void selectSourceKeys(Collection<T> keys) {
        sourcePanel.setSelectedKeys(keys);
    }

    public void selectTargetKeys(Collection<T> keys) {
        targetPanel.setSelectedKeys(keys);
    }

    public void setRenderer(TransferRenderer<T> renderer) {
        this.renderer = renderer;
        sourcePanel.refresh();
        targetPanel.refresh();
    }

    public void setOnChange(BiConsumer<List<T>, List<T>> onChange) {
        this.onChange = onChange;
    }

    public void setTitles(String sourceTitle, String targetTitle) {
        this.sourceTitle = sourceTitle == null ? "待选" : sourceTitle;
        this.targetTitle = targetTitle == null ? "已选" : targetTitle;
        sourcePanel.setTitle(this.sourceTitle);
        targetPanel.setTitle(this.targetTitle);
    }

    public void setShowSearch(boolean showSearch) {
        this.showSearch = showSearch;
        sourcePanel.setSearchVisible(showSearch);
        targetPanel.setSearchVisible(showSearch);
    }

    public void setShowSelectAll(boolean showSelectAll) {
        this.showSelectAll = showSelectAll;
        sourcePanel.setSelectAllVisible(showSelectAll);
        targetPanel.setSelectAllVisible(showSelectAll);
    }

    public void moveSelectedToTarget() {
        List<TransferItem<T>> selected = new ArrayList<>();
        for (TransferItem<T> item : getSourceItems()) {
            if (sourceSelected.contains(item.getValue()) && !item.isDisabled()) {
                selected.add(item);
            }
        }
        if (selected.isEmpty()) {
            return;
        }
        for (TransferItem<T> item : selected) {
            targetKeys.add(item.getValue());
        }
        sourceSelected.clear();
        targetSelected.clear();
        refresh();
        notifyChange();
    }

    public void moveSelectedToSource() {
        List<TransferItem<T>> selected = new ArrayList<>();
        for (TransferItem<T> item : getTargetItems()) {
            if (targetSelected.contains(item.getValue()) && !item.isDisabled()) {
                selected.add(item);
            }
        }
        if (selected.isEmpty()) {
            return;
        }
        for (TransferItem<T> item : selected) {
            targetKeys.remove(item.getValue());
        }
        sourceSelected.clear();
        targetSelected.clear();
        refresh();
        notifyChange();
    }

    private void refresh() {
        sourcePanel.setItems(getSourceItems());
        targetPanel.setItems(getTargetItems());
        updateButtons();
    }

    private void updateButtons() {
        toTarget.setEnabled(!sourceSelected.isEmpty());
        toSource.setEnabled(!targetSelected.isEmpty());
    }

    private void notifyChange() {
        if (onChange != null) {
            onChange.accept(getSourceValues(), getTargetValues());
        }
    }

    private Set<T> allValues() {
        Set<T> values = new LinkedHashSet<>();
        for (TransferItem<T> item : allItems) {
            values.add(item.getValue());
        }
        return values;
    }

    // ------------------------------------------------------------------
    // 单个列表
    // ------------------------------------------------------------------

    private final class ListPanel extends JPanel {

        private final boolean source;
        private final JLabel titleLabel = new JLabel();
        private final JLabel countLabel = new JLabel();
        private final JTextField searchField = new JTextField();
        private final JCheckBox selectAll = new JCheckBox("全选");
        private final JPanel listContent = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1", "[grow,fill]", "[]"));
        private final JScrollPane scroll;
        private final CardLayout cardLayout = new CardLayout();
        private final JPanel listCards = new JPanel(cardLayout);
        private final JLabel emptyLabel = new JLabel("暂无数据", JLabel.CENTER);
        private final Set<T> selected;
        private List<TransferItem<T>> items = new ArrayList<>();
        private List<TransferItem<T>> visibleItems = new ArrayList<>();
        private boolean updatingSelectAll;

        private ListPanel(boolean source) {
            this.source = source;
            this.selected = source ? sourceSelected : targetSelected;
            setOpaque(true);
            setBackground(background());
            setBorder(BorderFactory.createLineBorder(borderColor(), 1, true));
            setLayout(new BorderLayout());

            titleLabel.setFont(titleFont());
            titleLabel.setForeground(foreground());
            countLabel.setFont(captionFont());
            countLabel.setForeground(muted());

            JPanel headerRow = new JPanel(new MigLayout(
                    "insets 0, fillx", "[grow,fill]8[]", "[]"));
            headerRow.setOpaque(false);
            headerRow.add(titleLabel, "growx");
            headerRow.add(countLabel);

            searchField.putClientProperty(
                    FlatClientProperties.PLACEHOLDER_TEXT, "搜索");
            searchField.setPreferredSize(new Dimension(0, 30));
            searchField.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    refresh();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    refresh();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    refresh();
                }
            });

            selectAll.setOpaque(false);
            selectAll.setFocusable(false);
            selectAll.addActionListener(event -> {
                if (!updatingSelectAll) {
                    toggleAllVisible();
                }
            });

            JPanel north = new JPanel(new MigLayout(
                    "insets 10 12 8 12, fillx, wrap 1", "[grow,fill]",
                    "[]6[]6[]"));
            north.setOpaque(false);
            north.add(headerRow, "growx");
            north.add(searchField, "growx");
            north.add(selectAll, "alignx left");
            add(north, BorderLayout.NORTH);

            listContent.setOpaque(false);
            listContent.setBorder(null);
            scroll = new JScrollPane(listContent);
            scroll.setBorder(null);
            scroll.getViewport().setOpaque(false);
            scroll.getVerticalScrollBar().setUnitIncrement(16);

            emptyLabel.setForeground(muted());
            emptyLabel.setFont(captionFont());
            emptyLabel.setOpaque(false);

            listCards.setOpaque(false);
            listCards.add(scroll, "list");
            listCards.add(emptyLabel, "empty");
            add(listCards, BorderLayout.CENTER);

            setTitle(source ? sourceTitle : targetTitle);
        }

        private void setTitle(String title) {
            titleLabel.setText(title);
            refreshCounts();
        }

        private void setItems(List<TransferItem<T>> items) {
            this.items = new ArrayList<>(items);
            Set<T> values = new LinkedHashSet<>();
            for (TransferItem<T> item : items) {
                values.add(item.getValue());
            }
            selected.retainAll(values);
            refresh();
        }

        private void refresh() {
            String query = showSearch
                    ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
            visibleItems = new ArrayList<>();
            for (TransferItem<T> item : items) {
                if (matches(item, query)) {
                    visibleItems.add(item);
                }
            }

            listContent.removeAll();
            for (TransferItem<T> item : visibleItems) {
                listContent.add(createRow(item), "growx");
            }
            listContent.revalidate();
            listContent.repaint();

            if (visibleItems.isEmpty()) {
                emptyLabel.setText(items.isEmpty() ? "暂无数据" : "无匹配结果");
                cardLayout.show(listCards, "empty");
            } else {
                cardLayout.show(listCards, "list");
            }
            refreshCounts();
            refreshSelectAll();
            updateButtons();
        }

        private JPanel createRow(TransferItem<T> item) {
            boolean checked = selected.contains(item.getValue());
            JPanel row = new JPanel(new MigLayout(
                    "insets 6 12, fillx", "[20!]8[grow,fill]", "[]"));
            row.setOpaque(true);
            row.setBackground(checked ? selectionBackground() : listBackground());

            JCheckBox check = new JCheckBox();
            check.setOpaque(false);
            check.setFocusable(false);
            check.setSelected(checked);
            check.setEnabled(!item.isDisabled());
            row.add(check, "aligny center");

            JComponent content = renderer != null
                    ? renderer.render(item, checked)
                    : defaultContent(item);
            row.add(content, "growx, aligny center");

            installRowClick(row, item);
            return row;
        }

        private void installRowClick(Component component, TransferItem<T> item) {
            MouseAdapter listener = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    if (SwingUtilities.isLeftMouseButton(event) && !item.isDisabled()) {
                        toggle(item);
                    }
                }
            };
            component.addMouseListener(listener);
            if (!item.isDisabled()) {
                component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            if (component instanceof Container container) {
                for (Component child : container.getComponents()) {
                    installRowClick(child, item);
                }
            }
        }

        private JComponent defaultContent(TransferItem<T> item) {
            JPanel content = new JPanel(new MigLayout(
                    "insets 0, fillx, wrap 1", "[grow,fill]", "[]2[]"));
            content.setOpaque(false);
            JLabel title = new JLabel(item.getTitle());
            title.setFont(baseFont().deriveFont(Font.BOLD));
            title.setForeground(item.isDisabled() ? muted() : foreground());
            content.add(title, "growx");
            if (!item.getDescription().isBlank()) {
                JLabel description = new JLabel(item.getDescription());
                description.setFont(captionFont());
                description.setForeground(muted());
                content.add(description, "growx");
            }
            return content;
        }

        private boolean matches(TransferItem<T> item, String query) {
            if (query.isBlank()) {
                return true;
            }
            return item.getTitle().toLowerCase(Locale.ROOT).contains(query)
                    || item.getDescription().toLowerCase(Locale.ROOT).contains(query);
        }

        private void refreshCounts() {
            countLabel.setText(selected.size() + " / " + items.size());
        }

        private void refreshSelectAll() {
            boolean hasEnabled = false;
            boolean allSelected = true;
            for (TransferItem<T> item : visibleItems) {
                if (item.isDisabled()) {
                    continue;
                }
                hasEnabled = true;
                if (!selected.contains(item.getValue())) {
                    allSelected = false;
                }
            }
            updatingSelectAll = true;
            selectAll.setEnabled(hasEnabled);
            selectAll.setSelected(hasEnabled && allSelected);
            updatingSelectAll = false;
        }

        private void toggle(TransferItem<T> item) {
            if (item.isDisabled()) {
                return;
            }
            if (!selected.remove(item.getValue())) {
                selected.add(item.getValue());
            }
            refresh();
            updateButtons();
        }

        private void toggleAllVisible() {
            List<TransferItem<T>> enabled = new ArrayList<>();
            for (TransferItem<T> item : visibleItems) {
                if (!item.isDisabled()) {
                    enabled.add(item);
                }
            }
            if (enabled.isEmpty()) {
                return;
            }
            boolean allSelected = true;
            for (TransferItem<T> item : enabled) {
                if (!selected.contains(item.getValue())) {
                    allSelected = false;
                }
            }
            for (TransferItem<T> item : enabled) {
                if (allSelected) {
                    selected.remove(item.getValue());
                } else {
                    selected.add(item.getValue());
                }
            }
            refresh();
            updateButtons();
        }

        private void setSelectedKeys(Collection<T> keys) {
            selected.clear();
            if (keys != null) {
                Set<T> values = new LinkedHashSet<>();
                for (TransferItem<T> item : items) {
                    values.add(item.getValue());
                }
                for (T key : keys) {
                    if (values.contains(key)) {
                        selected.add(key);
                    }
                }
            }
            refresh();
            updateButtons();
        }

        private void setSearchVisible(boolean visible) {
            searchField.setVisible(visible);
            searchField.getParent().revalidate();
            refresh();
        }

        private void setSelectAllVisible(boolean visible) {
            selectAll.setVisible(visible);
            selectAll.getParent().revalidate();
        }

        private void repaintList() {
            listContent.repaint();
        }
    }

    private static Color listBackground() {
        Color color = UIManager.getColor("List.background");
        return color != null ? color : background();
    }

    private static Color selectionBackground() {
        Color color = UIManager.getColor("List.selectionBackground");
        return color != null ? color : new Color(0x2F6FED);
    }

    private static Font baseFont() {
        Font base = UIManager.getFont("Label.font");
        return base != null ? base : new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    }

    private static Font titleFont() {
        return baseFont().deriveFont(Font.BOLD, baseFont().getSize2D() + 1f);
    }

    private static Font captionFont() {
        return baseFont().deriveFont(Math.max(1f, baseFont().getSize2D() - 1f));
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
}
