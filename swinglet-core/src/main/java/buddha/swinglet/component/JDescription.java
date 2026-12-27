package buddha.swinglet.component;

import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 只读描述列表，用于详情页、订单信息、配置信息等场景。
 *
 * <p>默认是 3 列、带边框、标签在上内容在下的表格样式；也支持无边框和横向标签。
 * 普通项可设置跨列，{@link JDescriptionItem#section(String)} 可插入整行分组标题。</p>
 *
 * <pre>{@code
 * JDescription description = Swinglet.description()
 *         .title("订单详情")
 *         .columns(3)
 *         .item("Product", "Cloud Database")
 *         .item("Billing Mode", "Prepaid")
 *         .item("Automatic Renewal", "YES")
 *         .item("Status", statusLabel, 3)
 *         .section("Config Info")
 *         .item("Region", "cn-hangzhou")
 *         .build();
 * }</pre>
 */
public final class JDescription extends JPanel {

    private final JPanel header;
    private final JLabel titleLabel;
    private final JPanel extraHolder;
    private final JPanel table;
    private final List<JDescriptionItem> items = new ArrayList<>();

    private String title = "";
    private Component extra;
    private int columns = 3;
    private boolean bordered = true;
    private boolean selectable = true;
    private DescriptionLayout descriptionLayout = DescriptionLayout.VERTICAL;

    private Font labelFont;
    private Font valueFont;
    private Font titleFont;
    private Color labelColor;
    private Color valueColor;
    private Color borderColor;

    public JDescription() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        refreshTheme();

        titleLabel = new JLabel();
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(valueColor);
        extraHolder = new JPanel(new BorderLayout());
        extraHolder.setOpaque(false);

        header = new JPanel(new MigLayout("insets 0, fillx", "[grow,fill][]", "[]"));
        header.setOpaque(false);
        header.add(titleLabel, "growx");
        header.add(extraHolder);
        header.setVisible(false);

        table = new JPanel(new MigLayout("insets 0, fillx, wrap 1", "[grow,fill]", "[]"));
        table.setOpaque(false);

        add(header, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        rebuild();
    }

    /**
     * 设置描述列表的值是否可选中复制。
     *
     * <p>开启后值使用 {@link JSelectableLabel}，可以划选并复制；值会进入 Tab 焦点顺序。</p>
     *
     * @param selectable 是否可选中复制
     */
    public void setSelectable(boolean selectable) {
        if (this.selectable == selectable) {
            return;
        }
        this.selectable = selectable;
        rebuild();
    }

    /**
     * 描述列表的值是否可选中复制。
     *
     * @return 是否可选中复制
     */
    public boolean isSelectable() {
        return selectable;
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (table != null) {
            rebuild();
        }
    }

    // ------------------------------------------------------------------
    // 属性
    // ------------------------------------------------------------------

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
        titleLabel.setText(this.title);
        updateHeader();
    }

    public Component getExtra() {
        return extra;
    }

    /**
     * 标题右侧的附加组件，例如“编辑”按钮。
     *
     * @param extra 组件；null 表示移除
     */
    public void setExtra(Component extra) {
        if (this.extra != null) {
            extraHolder.remove(this.extra);
        }
        this.extra = extra;
        if (extra != null) {
            extraHolder.add(extra, BorderLayout.CENTER);
        }
        updateHeader();
        extraHolder.revalidate();
        extraHolder.repaint();
    }

    public int getColumns() {
        return columns;
    }

    public void setColumns(int columns) {
        this.columns = Math.max(1, Math.min(12, columns));
        rebuild();
    }

    public boolean isBordered() {
        return bordered;
    }

    public void setBordered(boolean bordered) {
        this.bordered = bordered;
        rebuild();
    }

    public DescriptionLayout getDescriptionLayout() {
        return descriptionLayout;
    }

    public void setDescriptionLayout(DescriptionLayout descriptionLayout) {
        this.descriptionLayout = descriptionLayout != null
                ? descriptionLayout
                : DescriptionLayout.VERTICAL;
        rebuild();
    }

    public List<JDescriptionItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public void addItem(JDescriptionItem item) {
        items.add(item);
        rebuild();
    }

    public void addItem(String label, Object value) {
        addItem(JDescriptionItem.of(label, value));
    }

    public void addItem(String label, Object value, int span) {
        addItem(JDescriptionItem.of(label, value, span));
    }

    public void addSection(String label) {
        addItem(JDescriptionItem.section(label));
    }

    public void setItems(Collection<JDescriptionItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
        }
        rebuild();
    }

    public void clear() {
        items.clear();
        rebuild();
    }

    // ------------------------------------------------------------------
    // 构建
    // ------------------------------------------------------------------

    private void rebuild() {
        refreshTheme();
        table.removeAll();
        table.setBorder(bordered
                ? new MatteBorder(1, 1, 0, 0, borderColor)
                : BorderFactory.createEmptyBorder());

        List<JDescriptionItem> row = new ArrayList<>();
        int used = 0;
        int rowIndex = 0;
        for (JDescriptionItem item : items) {
            if (item.isSection()) {
                if (!row.isEmpty()) {
                    addRow(row, used, rowIndex++);
                    row.clear();
                    used = 0;
                }
                addRow(List.of(item), columns, rowIndex++);
                continue;
            }
            int span = Math.min(columns, item.getSpan());
            if (used + span > columns && !row.isEmpty()) {
                addRow(row, used, rowIndex++);
                row.clear();
                used = 0;
            }
            row.add(item);
            used += span;
            if (used >= columns) {
                addRow(row, used, rowIndex++);
                row.clear();
                used = 0;
            }
        }
        if (!row.isEmpty()) {
            addRow(row, used, rowIndex);
        }
        table.revalidate();
        table.repaint();
    }

    private void addRow(List<JDescriptionItem> rowItems, int used, int rowIndex) {
        JPanel row = new JPanel(new MigLayout("insets 0, fillx, gap 0",
                columnConstraints(), "[]"));
        row.setOpaque(false);
        if (!bordered && rowIndex > 0) {
            row.setBorder(new EmptyBorder(8, 0, 0, 0));
        }

        int occupied = 0;
        for (JDescriptionItem item : rowItems) {
            int span = item.isSection() ? columns : Math.min(columns, item.getSpan());
            row.add(createCell(item), "span " + span + ", grow");
            occupied += span;
        }
        for (int i = occupied; i < columns; i++) {
            row.add(createSpacer(), "grow");
        }
        table.add(row, "growx");
    }

    private String columnConstraints() {
        StringBuilder constraints = new StringBuilder();
        for (int i = 0; i < columns; i++) {
            constraints.append("[grow,fill]");
        }
        return constraints.toString();
    }

    private JPanel createCell(JDescriptionItem item) {
        JPanel cell = new JPanel();
        cell.setOpaque(false);
        if (bordered) {
            cell.setBorder(new MatteBorder(0, 0, 1, 1, borderColor));
        }

        if (item.isSection()) {
            cell.setLayout(new MigLayout("insets 11 14, fillx", "[grow,fill]", "[]"));
            JLabel label = new JLabel(item.getLabel());
            label.setFont(valueFont);
            label.setForeground(valueColor);
            cell.add(label, "growx");
            return cell;
        }

        JLabel label = new JLabel(item.getLabel());
        label.setFont(labelFont);
        label.setForeground(labelColor);
        Component value = createValue(item.getValue());
        if (descriptionLayout == DescriptionLayout.HORIZONTAL) {
            cell.setLayout(new MigLayout("insets 12 14, fillx", "[]16[grow,fill]", "[]"));
            cell.add(label, "aligny top");
            cell.add(value, "growx, aligny top");
        } else {
            cell.setLayout(new MigLayout(
                    "insets 12 14, fillx, wrap 1", "[grow,fill]", "[]5[]"));
            cell.add(label, "growx");
            cell.add(value, "growx");
        }
        return cell;
    }

    private JPanel createSpacer() {
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        if (bordered) {
            spacer.setBorder(new MatteBorder(0, 0, 1, 1, borderColor));
        }
        return spacer;
    }

    private Component createValue(Object value) {
        if (value instanceof Component component) {
            return component;
        }
        JLabel label;
        if (value instanceof Icon icon) {
            label = new JLabel(icon);
        } else {
            String text = value == null ? "" : String.valueOf(value);
            // 值默认可选中复制（订单号、金额这类内容经常需要复制）
            label = selectable ? new JSelectableLabel(text) : new JLabel(text);
        }
        label.setFont(valueFont);
        label.setForeground(valueColor);
        return label;
    }

    private void updateHeader() {
        titleLabel.setText(title);
        boolean hasExtra = extra != null;
        boolean show = !title.isBlank() || hasExtra;
        header.setVisible(show);
        titleLabel.setVisible(!title.isBlank());
        extraHolder.setVisible(hasExtra);
        revalidate();
        repaint();
    }

    private void refreshTheme() {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        labelFont = base.deriveFont(Math.max(1f, base.getSize2D() - 1f));
        valueFont = base;
        titleFont = base.deriveFont(Font.BOLD, base.getSize2D() + 3f);

        labelColor = UIManager.getColor("Label.disabledForeground");
        if (labelColor == null) {
            labelColor = new Color(0x6B7280);
        }
        valueColor = UIManager.getColor("Label.foreground");
        if (valueColor == null) {
            valueColor = Color.BLACK;
        }
        borderColor = UIManager.getColor("Component.borderColor");
        if (borderColor == null) {
            borderColor = new Color(0xD1D5DB);
        }
        if (FlatLaf.isLafDark()) {
            borderColor = new Color(0x3F3F46);
        } else {
            borderColor = new Color(0xE5E7EB);
        }
        if (titleLabel != null) {
            titleLabel.setFont(titleFont);
            titleLabel.setForeground(valueColor);
        }
    }
}
