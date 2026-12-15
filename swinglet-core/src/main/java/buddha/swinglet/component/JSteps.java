package buddha.swinglet.component;

import com.formdev.flatlaf.FlatLaf;

import javax.swing.Icon;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

/**
 * 步骤条。
 *
 * <p>参考 Ant Design Steps：支持水平/垂直、当前步骤、完成/进行中/等待/错误状态、
 * 自定义图标、小尺寸和点击切换。通常通过 {@code Swinglet.steps()} 创建：</p>
 *
 * <pre>{@code
 * JSteps steps = Swinglet.steps()
 *         .current(1)
 *         .item("填写信息", "基本信息")
 *         .item("确认订单", "核对商品和地址")
 *         .item("完成", "等待发货")
 *         .build();
 * }</pre>
 */
public final class JSteps extends JPanel {

    private static final Color ACCENT = new Color(0x2563EB);
    private static final Color DANGER = new Color(0xDC2626);
    private static final int PADDING = 8;

    private final List<StepItem> items = new ArrayList<>();
    private final List<StepLayout> layouts = new ArrayList<>();
    private int current;
    private StepsOrientation orientation = StepsOrientation.HORIZONTAL;
    private boolean small;
    private boolean clickable;
    private IntConsumer onChange;
    private int layoutWidth = -1;
    private int layoutHeight;

    public JSteps() {
        setOpaque(false);
        setFocusable(false);
        getAccessibleContext().setAccessibleName("步骤条");
        installKeyboardNavigation();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (clickable && isEnabled() && event.getButton() == MouseEvent.BUTTON1) {
                    ensureLayout();
                    int index = stepAt(event.getX(), event.getY());
                    if (index >= 0 && index != current) {
                        selectStep(index);
                    }
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // API
    // ------------------------------------------------------------------

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int current) {
        if (items.isEmpty()) {
            this.current = 0;
        } else {
            this.current = Math.max(0, Math.min(items.size() - 1, current));
        }
        invalidateLayout();
        updateAccessibleDescription();
        repaint();
    }

    public List<StepItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public void setItems(Collection<StepItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
        }
        if (current >= this.items.size()) {
            current = Math.max(0, this.items.size() - 1);
        }
        invalidateLayout();
        updateAccessibleDescription();
        revalidate();
        repaint();
    }

    public void addItem(StepItem item) {
        items.add(Objects.requireNonNull(item, "item"));
        invalidateLayout();
        updateAccessibleDescription();
        revalidate();
        repaint();
    }

    public StepsOrientation getOrientation() {
        return orientation;
    }

    public void setOrientation(StepsOrientation orientation) {
        this.orientation = orientation != null ? orientation : StepsOrientation.HORIZONTAL;
        invalidateLayout();
        revalidate();
        repaint();
    }

    public boolean isSmall() {
        return small;
    }

    public void setSmall(boolean small) {
        this.small = small;
        invalidateLayout();
        revalidate();
        repaint();
    }

    public boolean isClickable() {
        return clickable;
    }

    public void setClickable(boolean clickable) {
        this.clickable = clickable;
        setFocusable(clickable);
        setCursor(clickable
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        repaint();
    }

    private void installKeyboardNavigation() {
        bindKey(KeyEvent.VK_LEFT, "previous-horizontal", -1, false);
        bindKey(KeyEvent.VK_RIGHT, "next-horizontal", 1, false);
        bindKey(KeyEvent.VK_UP, "previous-vertical", -1, true);
        bindKey(KeyEvent.VK_DOWN, "next-vertical", 1, true);
        getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0), "first");
        getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_END, 0), "last");
        getActionMap().put("first", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { if (clickable) selectStep(0); }
        });
        getActionMap().put("last", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                if (clickable && !items.isEmpty()) selectStep(items.size() - 1);
            }
        });
    }

    private void bindKey(int key, String name, int delta, boolean vertical) {
        getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key, 0), name);
        getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                boolean matchingAxis = vertical == (orientation == StepsOrientation.VERTICAL);
                if (clickable && matchingAxis) selectStep(current + delta);
            }
        });
    }

    private void selectStep(int index) {
        if (!clickable || !isEnabled() || items.isEmpty()) return;
        int next = Math.max(0, Math.min(items.size() - 1, index));
        if (next == current) return;
        setCurrent(next);
        if (onChange != null) onChange.accept(next);
    }

    private void updateAccessibleDescription() {
        if (items.isEmpty()) {
            getAccessibleContext().setAccessibleDescription("无步骤");
            return;
        }
        StepItem item = items.get(current);
        getAccessibleContext().setAccessibleDescription("第 " + (current + 1) + " 步，共 "
                + items.size() + " 步：" + item.getTitle() + "，状态：" + getStatus(current));
    }

    public void setOnChange(IntConsumer onChange) {
        this.onChange = onChange;
    }

    /**
     * 当前有效状态：显式状态优先，否则按 current 推导。
     *
     * @param index 步骤索引
     * @return 状态
     */
    public StepStatus getStatus(int index) {
        if (index < 0 || index >= items.size()) {
            throw new IndexOutOfBoundsException("index: " + index);
        }
        StepStatus explicit = items.get(index).getStatus();
        if (explicit != null) {
            return explicit;
        }
        if (index < current) {
            return StepStatus.FINISH;
        }
        if (index == current) {
            return StepStatus.PROCESS;
        }
        return StepStatus.WAIT;
    }

    private void invalidateLayout() {
        layoutWidth = -1;
        layouts.clear();
    }

    // ------------------------------------------------------------------
    // 布局
    // ------------------------------------------------------------------

    @Override
    public void doLayout() {
        ensureLayout();
    }

    @Override
    public Dimension getPreferredSize() {
        int width = getWidth() > 0 ? getWidth() : 600;
        calculateLayout(width);
        return new Dimension(width, Math.max(layoutHeight, 40));
    }

    private void ensureLayout() {
        int width = getWidth();
        if (width <= 0) {
            width = getPreferredSize().width;
        }
        if (width != layoutWidth) {
            calculateLayout(width);
        }
    }

    private void calculateLayout(int width) {
        layouts.clear();
        if (width <= 0) {
            layoutWidth = 0;
            layoutHeight = 0;
            return;
        }
        int n = items.size();
        if (n == 0) {
            layoutWidth = width;
            layoutHeight = 0;
            return;
        }
        int diameter = small ? 20 : 28;
        Font titleFont = titleFont();
        Font descFont = descFont();
        FontMetrics titleMetrics = getFontMetrics(titleFont);
        FontMetrics descMetrics = getFontMetrics(descFont);
        layoutHeight = 0;

        if (orientation == StepsOrientation.HORIZONTAL) {
            int stepWidth = Math.max(1, (width - PADDING * 2) / n);
            int labelWidth = Math.max(40, stepWidth - 8);
            for (int i = 0; i < n; i++) {
                StepItem item = items.get(i);
                StepLayout layout = new StepLayout();
                layout.titleLines = wrap(item.getTitle(), titleMetrics, labelWidth);
                layout.descLines = wrap(item.getDescription(), descMetrics, labelWidth);
                layout.columnX = PADDING + stepWidth * i;
                layout.columnWidth = stepWidth;
                layout.centerX = layout.columnX + stepWidth / 2;
                layout.centerY = PADDING + diameter / 2;
                layout.titleX = layout.columnX + 4;
                layout.titleY = PADDING + diameter + 8;
                layout.titleWidth = labelWidth;
                layout.titleHeight = layout.titleLines.size() * titleMetrics.getHeight();
                int descHeight = layout.descLines.size() * descMetrics.getHeight();
                layout.descY = layout.titleY + layout.titleHeight + 3;
                layout.rowTop = 0;
                layout.rowHeight = layout.descY + descHeight + PADDING;
                layoutHeight = Math.max(layoutHeight, layout.rowHeight);
                layouts.add(layout);
            }
        } else {
            int labelX = PADDING + diameter + 12;
            int labelWidth = Math.max(40, width - labelX - PADDING);
            int rowTop = PADDING;
            for (int i = 0; i < n; i++) {
                StepItem item = items.get(i);
                StepLayout layout = new StepLayout();
                layout.titleLines = wrap(item.getTitle(), titleMetrics, labelWidth);
                layout.descLines = wrap(item.getDescription(), descMetrics, labelWidth);
                layout.columnX = PADDING;
                layout.columnWidth = width - PADDING * 2;
                layout.centerX = PADDING + diameter / 2;
                layout.centerY = rowTop + diameter / 2;
                layout.titleX = labelX;
                layout.titleY = rowTop;
                layout.titleWidth = labelWidth;
                layout.titleHeight = layout.titleLines.size() * titleMetrics.getHeight();
                int descHeight = layout.descLines.size() * descMetrics.getHeight();
                layout.descY = layout.titleY + layout.titleHeight + 3;
                layout.rowTop = rowTop;
                int contentHeight = layout.titleHeight + (descHeight > 0 ? 3 + descHeight : 0);
                layout.rowHeight = Math.max(diameter, contentHeight) + 14;
                rowTop += layout.rowHeight;
                layouts.add(layout);
            }
            layoutHeight = rowTop + PADDING;
        }
        layoutWidth = width;
    }

    // ------------------------------------------------------------------
    // 绘制
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics graphics) {
        ensureLayout();
        if (layouts.isEmpty()) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int diameter = small ? 20 : 28;
            int radius = diameter / 2;
            Color border = borderColor();

            if (clickable && hasFocus()) {
                Color focus = UIManager.getColor("Component.focusColor");
                g.setColor(focus != null ? focus : ACCENT);
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(1, 1, Math.max(0, getWidth() - 3), Math.max(0, getHeight() - 3), 8, 8);
            }

            // connectors
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < layouts.size() - 1; i++) {
                StepLayout from = layouts.get(i);
                StepLayout to = layouts.get(i + 1);
                g.setColor(getStatus(i) == StepStatus.FINISH ? ACCENT : border);
                if (orientation == StepsOrientation.HORIZONTAL) {
                    int y = from.centerY;
                    g.drawLine(from.centerX + radius + 6, y,
                            to.centerX - radius - 6, y);
                } else {
                    g.drawLine(from.centerX, from.centerY + radius + 6,
                            to.centerX, to.centerY - radius - 6);
                }
            }

            Font titleFont = titleFont();
            Font descFont = descFont();
            Font numberFont = numberFont();
            FontMetrics titleMetrics = getFontMetrics(titleFont);
            FontMetrics descMetrics = getFontMetrics(descFont);
            FontMetrics numberMetrics = getFontMetrics(numberFont);

            for (int i = 0; i < items.size(); i++) {
                StepItem item = items.get(i);
                StepLayout layout = layouts.get(i);
                StepStatus status = getStatus(i);
                Color color = statusColor(status);
                if (item.getIcon() != null) {
                    Icon icon = item.getIcon();
                    icon.paintIcon(this, g,
                            layout.centerX - icon.getIconWidth() / 2,
                            layout.centerY - icon.getIconHeight() / 2);
                } else {
                    g.setColor(status == StepStatus.WAIT ? background() : color);
                    g.fill(new Ellipse2D.Double(layout.centerX - radius,
                            layout.centerY - radius, diameter, diameter));
                    if (status == StepStatus.WAIT) {
                        g.setColor(border);
                        g.setStroke(new BasicStroke(1.5f));
                        g.draw(new Ellipse2D.Double(layout.centerX - radius + 0.5,
                                layout.centerY - radius + 0.5,
                                diameter - 1, diameter - 1));
                    }
                    g.setColor(status == StepStatus.WAIT ? muted() : Color.WHITE);
                    g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND));
                    switch (status) {
                        case FINISH -> drawCheck(g, layout.centerX, layout.centerY, diameter);
                        case ERROR -> drawCross(g, layout.centerX, layout.centerY, diameter);
                        default -> {
                            String number = String.valueOf(i + 1);
                            g.setFont(numberFont);
                            int x = layout.centerX - numberMetrics.stringWidth(number) / 2;
                            int y = layout.centerY + (numberMetrics.getAscent()
                                    - numberMetrics.getDescent()) / 2;
                            g.drawString(number, x, y);
                        }
                    }
                }

                g.setFont(titleFont);
                g.setColor(titleColor(status));
                int baseline = layout.titleY + titleMetrics.getAscent();
                for (String line : layout.titleLines) {
                    int x = labelX(layout, titleMetrics, line);
                    g.drawString(line, x, baseline);
                    baseline += titleMetrics.getHeight();
                }
                if (!layout.descLines.isEmpty()) {
                    g.setFont(descFont);
                    g.setColor(muted());
                    int descBaseline = layout.descY + descMetrics.getAscent();
                    for (String line : layout.descLines) {
                        int x = labelX(layout, descMetrics, line);
                        g.drawString(line, x, descBaseline);
                        descBaseline += descMetrics.getHeight();
                    }
                }
            }
        } finally {
            g.dispose();
        }
    }

    private int labelX(StepLayout layout, FontMetrics metrics, String line) {
        if (orientation == StepsOrientation.VERTICAL) {
            return layout.titleX;
        }
        return layout.titleX + Math.max(0,
                (layout.titleWidth - metrics.stringWidth(line)) / 2);
    }

    private static void drawCheck(Graphics2D g, int cx, int cy, int diameter) {
        Path2D check = new Path2D.Double();
        check.moveTo(cx - diameter * 0.22, cy);
        check.lineTo(cx - diameter * 0.05, cy + diameter * 0.17);
        check.lineTo(cx + diameter * 0.24, cy - diameter * 0.18);
        g.draw(check);
    }

    private static void drawCross(Graphics2D g, int cx, int cy, int diameter) {
        int d = Math.round(diameter * 0.18f);
        g.drawLine(cx - d, cy - d, cx + d, cy + d);
        g.drawLine(cx + d, cy - d, cx - d, cy + d);
    }

    private int stepAt(int x, int y) {
        if (layouts.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < layouts.size(); i++) {
            StepLayout layout = layouts.get(i);
            if (orientation == StepsOrientation.HORIZONTAL) {
                if (x >= layout.columnX && x < layout.columnX + layout.columnWidth) {
                    return i;
                }
            } else if (y >= layout.rowTop && y < layout.rowTop + layout.rowHeight) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // 样式
    // ------------------------------------------------------------------

    private static List<String> wrap(String text, FontMetrics metrics, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return lines;
        }
        for (String paragraph : text.split("\\n", -1)) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            int lastSpace = -1;
            for (int i = 0; i < paragraph.length(); i++) {
                char c = paragraph.charAt(i);
                if (metrics.stringWidth(line.toString() + c) > maxWidth
                        && line.length() > 0 && !isClosingPunctuation(c)) {
                    int breakAt = lastSpace > 0 ? lastSpace : line.length();
                    lines.add(line.substring(0, breakAt).stripTrailing());
                    String rest = line.substring(breakAt).stripLeading() + c;
                    line = new StringBuilder(rest);
                    lastSpace = -1;
                } else {
                    line.append(c);
                    if (c == ' ') {
                        lastSpace = line.length() - 1;
                    }
                }
            }
            if (line.length() > 0) {
                lines.add(line.toString());
            }
        }
        return lines;
    }

    private static boolean isClosingPunctuation(char c) {
        return "。，、；：！？）》】」』”’".indexOf(c) >= 0;
    }

    private Color statusColor(StepStatus status) {
        return switch (status) {
            case FINISH, PROCESS -> ACCENT;
            case ERROR -> DANGER;
            case WAIT -> borderColor();
        };
    }

    private Color titleColor(StepStatus status) {
        return switch (status) {
            case PROCESS -> ACCENT;
            case ERROR -> DANGER;
            case WAIT -> muted();
            case FINISH -> foreground();
        };
    }

    private Font titleFont() {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.BOLD, 13);
        }
        return base.deriveFont(Font.BOLD,
                small ? Math.max(1f, base.getSize2D() - 1f) : base.getSize2D());
    }

    private Font descFont() {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        }
        return base.deriveFont(Math.max(1f, base.getSize2D() - 1f));
    }

    private Font numberFont() {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = getFont();
        }
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.BOLD, 13);
        }
        return base.deriveFont(Font.BOLD);
    }

    private static Color borderColor() {
        return FlatLaf.isLafDark() ? new Color(0x4B5563) : new Color(0xD1D5DB);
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

    private static final class StepLayout {
        private List<String> titleLines;
        private List<String> descLines;
        private int columnX;
        private int columnWidth;
        private int centerX;
        private int centerY;
        private int titleX;
        private int titleY;
        private int titleWidth;
        private int titleHeight;
        private int descY;
        private int rowTop;
        private int rowHeight;
    }
}
