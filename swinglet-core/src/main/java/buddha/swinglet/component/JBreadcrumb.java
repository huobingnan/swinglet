package buddha.swinglet.component;

import com.formdev.flatlaf.FlatLaf;

import javax.swing.AbstractAction;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 面包屑导航。
 *
 * <p>参考 Ant Design Breadcrumb：按层级展示当前位置的路径，末项为当前项（不可点击），
 * 其余层级可点击并触发导航回调。分隔符支持文本与图标；宽度不足时中间层级会折叠为
 * 省略号，点击省略号可以在弹出菜单里看到被折叠的层级。</p>
 *
 * <p>通常通过 {@code Swinglet.breadcrumb()} 创建：</p>
 *
 * <pre>{@code
 * JBreadcrumb breadcrumb = Swinglet.breadcrumb()
 *         .item("首页", "/")
 *         .item("商品列表", "/products")
 *         .item("商品详情", "/products/1001")
 *         .onNavigate(item -> router.push(item.getValue()))
 *         .build();
 * }</pre>
 */
public final class JBreadcrumb extends JPanel {

    /** 层级之间的默认间距。 */
    private static final int DEFAULT_SPACING = 8;

    /** 折叠后显示的省略号。 */
    private static final String ELLIPSIS = "…";

    private final List<BreadcrumbItem> items = new ArrayList<>();
    private final List<ItemLabel> itemLabels = new ArrayList<>();
    private final List<JLabel> separatorLabels = new ArrayList<>();
    private final OverflowLabel overflowLabel = new OverflowLabel();
    private final List<Integer> visibleIndexes = new ArrayList<>();
    private final List<Integer> hiddenIndexes = new ArrayList<>();

    private BreadcrumbSeparator separator = BreadcrumbSeparator.slash();
    private int currentIndex = -1;
    private boolean clickable = true;
    private boolean collapsible = true;
    private int spacing = DEFAULT_SPACING;
    private boolean componentEnabled = true;
    private Consumer<BreadcrumbItem> onNavigate;

    /**
     * 创建面包屑。
     */
    public JBreadcrumb() {
        setOpaque(false);
        setLayout(null);
        getAccessibleContext().setAccessibleName("面包屑");
        overflowLabel.setVisible(false);
        add(overflowLabel);
    }

    // ------------------------------------------------------------------
    // API
    // ------------------------------------------------------------------

    /**
     * 当前层级。
     *
     * @return 不可变副本
     */
    public List<BreadcrumbItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    /**
     * 替换全部层级。
     *
     * @param items 层级集合，允许为 null
     */
    public void setItems(Collection<BreadcrumbItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
        }
        if (currentIndex >= this.items.size()) {
            currentIndex = this.items.size() - 1;
        }
        rebuild();
    }

    /**
     * 追加一级层级。
     *
     * @param item 层级
     */
    public void addItem(BreadcrumbItem item) {
        items.add(Objects.requireNonNull(item, "item"));
        rebuild();
    }

    /**
     * 当前分隔符。
     *
     * @return 分隔符
     */
    public BreadcrumbSeparator getSeparator() {
        return separator;
    }

    /**
     * 设置分隔符。
     *
     * @param separator 分隔符，null 视为默认的斜杠
     */
    public void setSeparator(BreadcrumbSeparator separator) {
        this.separator = separator != null ? separator : BreadcrumbSeparator.slash();
        rebuild();
    }

    /**
     * 当前项索引。
     *
     * @return 索引；没有层级时为 -1
     */
    public int getCurrentIndex() {
        if (items.isEmpty()) {
            return -1;
        }
        return currentIndex < 0 ? items.size() - 1 : currentIndex;
    }

    /**
     * 设置当前项。
     *
     * @param index 索引，-1 表示末项；越界时收敛到末项
     */
    public void setCurrentIndex(int index) {
        if (items.isEmpty()) {
            currentIndex = -1;
        } else if (index < 0) {
            currentIndex = -1;
        } else {
            currentIndex = Math.min(index, items.size() - 1);
        }
        refreshAppearance();
        updateAccessibleDescription();
        repaint();
    }

    /**
     * 是否允许点击导航。
     *
     * @return true 表示允许
     */
    public boolean isClickable() {
        return clickable;
    }

    /**
     * 设置是否允许点击导航。
     *
     * @param clickable 是否允许
     */
    public void setClickable(boolean clickable) {
        this.clickable = clickable;
        refreshAppearance();
        repaint();
    }

    /**
     * 宽度不足时是否折叠中间层级。
     *
     * @return true 表示折叠
     */
    public boolean isCollapsible() {
        return collapsible;
    }

    /**
     * 设置宽度不足时是否折叠中间层级。
     *
     * @param collapsible 是否折叠
     */
    public void setCollapsible(boolean collapsible) {
        this.collapsible = collapsible;
        revalidate();
        repaint();
    }

    /**
     * 层级与分隔符之间的间距。
     *
     * @return 间距
     */
    public int getSpacing() {
        return spacing;
    }

    /**
     * 设置层级与分隔符之间的间距。
     *
     * @param spacing 间距，不能为负数
     */
    public void setSpacing(int spacing) {
        if (spacing < 0) {
            throw new IllegalArgumentException("spacing must not be negative");
        }
        this.spacing = spacing;
        rebuild();
    }

    /**
     * 注册导航回调。点击可导航层级时回传被点击的层级。
     *
     * @param onNavigate 回调，允许为 null
     */
    public void setOnNavigate(Consumer<BreadcrumbItem> onNavigate) {
        this.onNavigate = onNavigate;
    }

    /**
     * 以编程方式触发一次导航。
     *
     * <p>当前项、禁用项以及未开启点击导航时不会触发回调。</p>
     *
     * @param index 层级索引
     * @return true 表示确实触发了导航
     */
    public boolean navigate(int index) {
        if (!isNavigable(index)) {
            return false;
        }
        BreadcrumbItem item = items.get(index);
        if (onNavigate != null) {
            onNavigate.accept(item);
        }
        return true;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        this.componentEnabled = enabled;
        refreshAppearance();
        repaint();
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        // 父类构造期间字体可能已经被设置一次，那时子组件还不存在。
        if (itemLabels == null) {
            return;
        }
        refreshAppearance();
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------------
    // 包内可见
    // ------------------------------------------------------------------

    /**
     * 当前可见的层级索引。
     *
     * @return 索引列表
     */
    List<Integer> getVisibleItemIndexes() {
        return Collections.unmodifiableList(new ArrayList<>(visibleIndexes));
    }

    /**
     * 当前被折叠隐藏的层级。
     *
     * @return 层级列表
     */
    List<BreadcrumbItem> getHiddenItems() {
        List<BreadcrumbItem> hidden = new ArrayList<>();
        for (int index : hiddenIndexes) {
            hidden.add(items.get(index));
        }
        return Collections.unmodifiableList(hidden);
    }

    // ------------------------------------------------------------------
    // 内部
    // ------------------------------------------------------------------

    private boolean isNavigable(int index) {
        if (!clickable || !isEnabled()) {
            return false;
        }
        if (index < 0 || index >= items.size()) {
            return false;
        }
        if (items.get(index).isDisabled()) {
            return false;
        }
        return index != getCurrentIndex();
    }

    private void rebuild() {
        removeAll();
        itemLabels.clear();
        separatorLabels.clear();
        visibleIndexes.clear();
        hiddenIndexes.clear();

        for (int i = 0; i < items.size(); i++) {
            ItemLabel label = new ItemLabel(items.get(i), i);
            itemLabels.add(label);
            add(label);
        }
        for (int i = 0; i < Math.max(0, items.size() - 1); i++) {
            JLabel label = new JLabel();
            label.setOpaque(false);
            label.setIcon(separator.getIcon());
            label.setText(separator.getIcon() != null ? "" : separator.getText());
            label.setForeground(muted());
            label.setBorder(new EmptyBorder(0, spacing, 0, spacing));
            separatorLabels.add(label);
            add(label);
        }
        overflowLabel.setBorder(new EmptyBorder(0, spacing, 0, spacing));
        overflowLabel.setForeground(muted());
        overflowLabel.setVisible(false);
        add(overflowLabel);

        refreshAppearance();
        updateAccessibleDescription();
        revalidate();
        repaint();
    }

    private void refreshAppearance() {
        for (int i = 0; i < itemLabels.size(); i++) {
            itemLabels.get(i).refreshAppearance();
        }
    }

    private void updateAccessibleDescription() {
        if (items.isEmpty()) {
            getAccessibleContext().setAccessibleDescription("无层级");
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(" / ");
            }
            builder.append(items.get(i).getText());
        }
        getAccessibleContext().setAccessibleDescription(builder.toString());
    }

    // ------------------------------------------------------------------
    // 布局
    // ------------------------------------------------------------------

    @Override
    public void doLayout() {
        layoutCells();
    }

    @Override
    public Dimension getPreferredSize() {
        int count = items.size();
        if (count == 0) {
            return new Dimension(0, 0);
        }
        int width = 0;
        int height = 0;
        for (ItemLabel label : itemLabels) {
            Dimension size = label.getPreferredSize();
            width += size.width;
            height = Math.max(height, size.height);
        }
        if (count > 1) {
            Dimension size = separatorLabels.get(0).getPreferredSize();
            width += size.width * (count - 1);
            height = Math.max(height, size.height);
        }
        return new Dimension(width, height);
    }

    private void layoutCells() {
        int count = items.size();
        visibleIndexes.clear();
        hiddenIndexes.clear();
        if (count == 0) {
            overflowLabel.setVisible(false);
            for (JLabel label : separatorLabels) {
                label.setVisible(false);
            }
            for (ItemLabel label : itemLabels) {
                label.setVisible(false);
            }
            return;
        }

        int[] widths = new int[count];
        int height = 0;
        for (int i = 0; i < count; i++) {
            Dimension size = itemLabels.get(i).getPreferredSize();
            widths[i] = size.width;
            height = Math.max(height, size.height);
        }
        int separatorWidth = 0;
        if (count > 1) {
            Dimension size = separatorLabels.get(0).getPreferredSize();
            separatorWidth = size.width;
            height = Math.max(height, size.height);
        }
        Dimension overflowSize = overflowLabel.getPreferredSize();
        int overflowWidth = overflowSize.width;
        height = Math.max(height, overflowSize.height);

        int total = 0;
        for (int width : widths) {
            total += width;
        }
        total += separatorWidth * (count - 1);

        int available = getWidth() > 0 ? getWidth() : total;
        List<Integer> visible = new ArrayList<>();
        boolean withOverflow = false;
        if (total <= available || !collapsible || count < 3) {
            for (int i = 0; i < count; i++) {
                visible.add(i);
            }
        } else {
            int base = widths[0] + separatorWidth + overflowWidth + separatorWidth + widths[count - 1];
            List<Integer> suffix = new ArrayList<>();
            if (base <= available) {
                int remaining = available - base;
                for (int i = count - 2; i >= 1; i--) {
                    int cost = widths[i] + separatorWidth;
                    if (remaining - cost >= 0) {
                        suffix.add(i);
                        remaining -= cost;
                    } else {
                        break;
                    }
                }
                withOverflow = true;
            }
            visible.add(0);
            for (int i = suffix.size() - 1; i >= 0; i--) {
                visible.add(suffix.get(i));
            }
            visible.add(count - 1);
            for (int i = 1; i < count - 1; i++) {
                if (!visible.contains(i)) {
                    hiddenIndexes.add(i);
                }
            }
        }
        visibleIndexes.addAll(visible);

        boolean[] shown = new boolean[count];
        for (int index : visible) {
            shown[index] = true;
        }

        int x = 0;
        int componentHeight = getHeight();
        int first = visible.get(0);
        place(itemLabels.get(first), x, widths[first], componentHeight, height);
        x += widths[first];

        int separatorCursor = 0;
        if (withOverflow) {
            JLabel label = separatorLabels.get(separatorCursor++);
            place(label, x, separatorWidth, componentHeight, height);
            x += separatorWidth;
            place(overflowLabel, x, overflowWidth, componentHeight, height);
            x += overflowWidth;
        }
        for (int i = 1; i < visible.size(); i++) {
            JLabel label = separatorLabels.get(separatorCursor++);
            place(label, x, separatorWidth, componentHeight, height);
            x += separatorWidth;
            int index = visible.get(i);
            place(itemLabels.get(index), x, widths[index], componentHeight, height);
            x += widths[index];
        }

        for (int i = separatorCursor; i < separatorLabels.size(); i++) {
            separatorLabels.get(i).setVisible(false);
        }
        for (int i = 0; i < itemLabels.size(); i++) {
            if (!shown[i]) {
                itemLabels.get(i).setVisible(false);
            }
        }
        overflowLabel.setVisible(withOverflow);
    }

    private void place(JComponent component, int x, int width, int componentHeight, int height) {
        component.setVisible(true);
        component.setBounds(x, Math.max(0, (componentHeight - height) / 2), width, height);
    }

    // ------------------------------------------------------------------
    // 样式
    // ------------------------------------------------------------------

    private Font baseFont() {
        Font font = getFont();
        if (font == null) {
            font = UIManager.getFont("Label.font");
        }
        if (font == null) {
            font = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        return font;
    }

    private static Color accentColor() {
        return FlatLaf.isLafDark() ? new Color(0x60A5FA) : new Color(0x2563EB);
    }

    private static Color muted() {
        Color color = UIManager.getColor("Label.disabledForeground");
        return color != null ? color : new Color(0x9CA3AF);
    }

    private static Color foreground() {
        Color color = UIManager.getColor("Label.foreground");
        return color != null ? color : Color.BLACK;
    }

    // ------------------------------------------------------------------
    // 内部组件
    // ------------------------------------------------------------------

    /**
     * 单个层级的标签：可点击、可聚焦、悬停带下划线。
     */
    private final class ItemLabel extends JLabel {

        private final BreadcrumbItem item;
        private final int index;
        private boolean hovered;

        ItemLabel(BreadcrumbItem item, int index) {
            super(item.getText());
            this.item = item;
            this.index = index;
            setOpaque(false);
            setIcon(item.getIcon());
            setToolTipText(item.getTooltip());
            getAccessibleContext().setAccessibleName(item.getText());
            installMouseSupport();
            installKeyboardSupport();
            refreshAppearance();
        }

        void refreshAppearance() {
            boolean navigable = isNavigable(index);
            setEnabled(componentEnabled && !item.isDisabled());
            setFocusable(navigable);
            setCursor(navigable
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            if (item.isDisabled()) {
                setForeground(null);
            } else if (navigable) {
                setForeground(accentColor());
            } else {
                setForeground(foreground());
            }
            setFont(baseFont().deriveFont(index == getCurrentIndex() ? Font.BOLD : Font.PLAIN));
        }

        private void installMouseSupport() {
            MouseAdapter listener = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    if (event.getButton() != MouseEvent.BUTTON1) {
                        return;
                    }
                    if (!isNavigable(index)) {
                        return;
                    }
                    requestFocusInWindow();
                    navigate(index);
                }

                @Override
                public void mouseEntered(MouseEvent event) {
                    if (!isNavigable(index)) {
                        return;
                    }
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            };
            addMouseListener(listener);
        }

        private void installKeyboardSupport() {
            getInputMap(JComponent.WHEN_FOCUSED)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "navigate");
            getInputMap(JComponent.WHEN_FOCUSED)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "navigate");
            getActionMap().put("navigate", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    navigate(index);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            boolean navigable = isNavigable(index);
            if (navigable && hovered) {
                drawUnderline(graphics);
            }
            if (hasFocus() && navigable) {
                drawFocusRing(graphics);
            }
        }

        private void drawUnderline(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(accentColor());
                g.setStroke(new BasicStroke(1f));
                FontMetrics metrics = getFontMetrics(getFont());
                int iconWidth = getIcon() != null ? getIcon().getIconWidth() : 0;
                int x = getInsets().left + iconWidth;
                int y = getInsets().top + metrics.getAscent() + 2;
                g.drawLine(x, y, x + metrics.stringWidth(getText()), y);
            } finally {
                g.dispose();
            }
        }

        private void drawFocusRing(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color focus = UIManager.getColor("Component.focusColor");
                g.setColor(focus != null ? focus : accentColor());
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(1, 1, Math.max(0, getWidth() - 3),
                        Math.max(0, getHeight() - 3), 6, 6);
            } finally {
                g.dispose();
            }
        }
    }

    /**
     * 折叠后显示的省略号标签，点击展开被折叠的层级。
     */
    private final class OverflowLabel extends JLabel {

        private boolean hovered;

        OverflowLabel() {
            super(ELLIPSIS);
            setOpaque(false);
            setToolTipText("显示被折叠的层级");
            getAccessibleContext().setAccessibleName("被折叠的层级");
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            installMouseSupport();
        }

        private void installMouseSupport() {
            MouseAdapter listener = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    if (event.getButton() != MouseEvent.BUTTON1) {
                        return;
                    }
                    showOverflowMenu();
                }

                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            };
            addMouseListener(listener);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (!hovered) {
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(foreground());
                g.setStroke(new BasicStroke(1f));
                FontMetrics metrics = getFontMetrics(getFont());
                int x = getInsets().left;
                int y = getInsets().top + metrics.getAscent() + 2;
                g.drawLine(x, y, x + metrics.stringWidth(getText()), y);
            } finally {
                g.dispose();
            }
        }
    }

    private void showOverflowMenu() {
        JPopupMenu menu = createOverflowMenu();
        if (menu == null) {
            return;
        }
        menu.show(this, overflowLabel.getX(), overflowLabel.getY() + overflowLabel.getHeight());
    }

    /**
     * 构建被折叠层级的弹出菜单。
     *
     * @return 菜单；没有折叠层级时返回 null
     */
    JPopupMenu createOverflowMenu() {
        if (hiddenIndexes.isEmpty()) {
            return null;
        }
        JPopupMenu menu = new JPopupMenu();
        for (int index : hiddenIndexes) {
            BreadcrumbItem item = items.get(index);
            JMenuItem entry = new JMenuItem(item.getText());
            entry.setIcon(item.getIcon());
            entry.setToolTipText(item.getTooltip());
            entry.addActionListener(event -> navigate(index));
            menu.add(entry);
        }
        return menu;
    }
}
