package buddha.swinglet.component;

import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * 折叠面板（单项）。
 *
 * <p>参考 Ant Design Collapse 的折叠项：一个可点击的头部（箭头图标 + 标题 + 可选附加内容）
 * 和一块内容区域。点击头部或按 Enter / Space 展开、折叠内容。</p>
 *
 * <p>通常通过 {@code Swinglet.collapsePanel(...)} 创建：</p>
 *
 * <pre>{@code
 * JCollapsePanel panel = Swinglet.collapsePanel("基本信息")
 *         .content(form)
 *         .onToggle(expanded -> status.setText(expanded ? "展开" : "折叠"))
 *         .build();
 * }</pre>
 *
 * <p>多个面板可以用 {@link JCollapse} 组成分组容器，并开启手风琴模式。</p>
 */
public final class JCollapsePanel extends JPanel {

    private static final int HEADER_PADDING_V = 12;
    private static final int HEADER_PADDING_H = 16;
    private static final int CONTENT_PADDING = 16;
    private static final int ICON_TEXT_GAP = 12;

    private final JPanel header = new JPanel();
    private final JLabel iconLabel = new JLabel();
    private final JLabel titleLabel = new JLabel();
    private final JPanel contentHolder = new JPanel(new BorderLayout());

    private final CollapseIcons.ChevronIcon chevron = new CollapseIcons.ChevronIcon();

    private Component extra;
    private boolean expanded = true;
    private boolean collapsible = true;
    private CollapseIconPosition iconPosition = CollapseIconPosition.LEFT;
    private Consumer<Boolean> onToggle;

    /** 最近一次处理过的鼠标事件，用于避免同一次点击被重复处理。 */
    private MouseEvent lastHandledMouseEvent;

    /** 所属分组（可为空）。 */
    JCollapse group;

    /**
     * 创建折叠面板。
     */
    public JCollapsePanel() {
        this("");
    }

    /**
     * 创建折叠面板。
     *
     * @param title 头部标题
     */
    public JCollapsePanel(String title) {
        super(new BorderLayout());
        setOpaque(false);

        iconLabel.setIcon(chevron);
        chevron.setExpanded(expanded);
        titleLabel.setText(title == null ? "" : title);
        titleLabel.setFont(boldFont());
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        header.setFocusable(true);
        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.getAccessibleContext().setAccessibleName(titleLabel.getText());
        // 箭头与标题是头部里的子组件，鼠标事件不会自动冒泡，需要分别注册。
        MouseAdapter toggleMouseListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                if (isInsideExtra(event.getSource())) {
                    return;
                }
                if (event == lastHandledMouseEvent) {
                    return;
                }
                lastHandledMouseEvent = event;
                header.requestFocusInWindow();
                toggleFromUser();
            }
        };
        header.addMouseListener(toggleMouseListener);
        iconLabel.addMouseListener(toggleMouseListener);
        titleLabel.addMouseListener(toggleMouseListener);
        installKeyboardSupport();

        contentHolder.setBorder(BorderFactory.createEmptyBorder(
                CONTENT_PADDING, CONTENT_PADDING, CONTENT_PADDING, CONTENT_PADDING));

        add(header, BorderLayout.NORTH);
        add(contentHolder, BorderLayout.CENTER);

        rebuildHeader();
        updateHeaderBorder();
    }

    // ------------------------------------------------------------------
    // API
    // ------------------------------------------------------------------

    /**
     * 头部标题。
     *
     * @return 标题
     */
    public String getTitle() {
        return titleLabel.getText();
    }

    /**
     * 设置头部标题。
     *
     * @param title 标题
     */
    public void setTitle(String title) {
        titleLabel.setText(title == null ? "" : title);
        header.getAccessibleContext().setAccessibleName(titleLabel.getText());
    }

    /**
     * 内容组件。
     *
     * @return 内容，可能为 null
     */
    public Component getContent() {
        return contentHolder.getComponentCount() == 0
                ? null
                : contentHolder.getComponent(0);
    }

    /**
     * 设置内容组件。
     *
     * @param content 内容，允许为 null
     */
    public void setContent(Component content) {
        contentHolder.removeAll();
        if (content != null) {
            contentHolder.add(content, BorderLayout.CENTER);
        }
        contentHolder.revalidate();
        contentHolder.repaint();
    }

    /**
     * 设置头部右侧的附加内容（对应 Ant Design 的 {@code extra}）。
     *
     * @param extra 附加内容，允许为 null
     */
    public void setExtra(Component extra) {
        this.extra = extra;
        rebuildHeader();
    }

    /**
     * 是否处于展开状态。
     *
     * @return true 表示展开
     */
    public boolean isExpanded() {
        return expanded;
    }

    /**
     * 展开或折叠内容。
     *
     * <p>状态真正变化时才会通知分组（手风琴联动）并触发回调。</p>
     *
     * @param expanded 是否展开
     */
    public void setExpanded(boolean expanded) {
        applyExpanded(expanded, true);
    }

    /**
     * 展开或折叠内容，可选择是否触发回调。供分组在初始化时静默折叠其它面板。
     *
     * @param expanded 是否展开
     * @param notify   是否触发回调
     */
    void setExpandedSilently(boolean expanded) {
        applyExpanded(expanded, false);
    }

    private void applyExpanded(boolean expanded, boolean notify) {
        if (this.expanded == expanded) {
            return;
        }
        this.expanded = expanded;
        contentHolder.setVisible(expanded);
        chevron.setExpanded(expanded);
        iconLabel.repaint();
        updateHeaderBorder();
        revalidate();
        repaint();

        if (group != null) {
            group.panelExpanded(this);
        }
        if (notify && onToggle != null) {
            onToggle.accept(expanded);
        }
    }

    /**
     * 切换展开状态。
     */
    public void toggle() {
        setExpanded(!expanded);
    }

    /**
     * 是否允许用户折叠。
     *
     * <p>为 false 时用户只能展开，不能折叠（对应 Ant Design 的
     * {@code collapsible: false}）。</p>
     *
     * @return true 表示允许折叠
     */
    public boolean isCollapsible() {
        return collapsible;
    }

    /**
     * 设置是否允许用户折叠。
     *
     * @param collapsible 是否允许折叠
     */
    public void setCollapsible(boolean collapsible) {
        this.collapsible = collapsible;
    }

    /**
     * 展开箭头的位置。
     *
     * @return 箭头位置
     */
    public CollapseIconPosition getIconPosition() {
        return iconPosition;
    }

    /**
     * 设置展开箭头的位置。
     *
     * @param position 箭头位置
     */
    public void setIconPosition(CollapseIconPosition position) {
        this.iconPosition = position != null ? position : CollapseIconPosition.LEFT;
        rebuildHeader();
    }

    /**
     * 注册展开状态变化回调，参数为切换后的状态。
     *
     * @param listener 回调
     */
    public void setOnToggle(Consumer<Boolean> listener) {
        this.onToggle = listener;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        header.setEnabled(enabled);
        iconLabel.setEnabled(enabled);
        titleLabel.setEnabled(enabled);
        contentHolder.setEnabled(enabled);
    }

    // ------------------------------------------------------------------
    // 内部
    // ------------------------------------------------------------------

    private void toggleFromUser() {
        if (!isEnabled() || !header.isEnabled()) {
            return;
        }
        if (expanded && !collapsible) {
            return;
        }
        setExpanded(!expanded);
    }

    private void installKeyboardSupport() {
        header.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "toggle");
        header.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggle");
        header.getActionMap().put("toggle", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                toggleFromUser();
            }
        });
    }

    private void rebuildHeader() {
        header.removeAll();
        // 不使用 MigLayout 的间隔列：间隔列不参与列号计算，容易错位。
        // 箭头与标题之间的间距改由箭头标签自身的内边距提供。
        MigLayout layout = iconPosition == CollapseIconPosition.LEFT
                ? new MigLayout("fillx, insets " + HEADER_PADDING_V + " " + HEADER_PADDING_H,
                "[][grow,fill][]")
                : new MigLayout("fillx, insets " + HEADER_PADDING_V + " " + HEADER_PADDING_H,
                "[grow,fill][][]");
        header.setLayout(layout);

        // MigLayout 的 cell 约束是「列 行」，且行列都是 0 起始。
        if (iconPosition == CollapseIconPosition.LEFT) {
            iconLabel.setBorder(new EmptyBorder(0, 0, 0, ICON_TEXT_GAP));
            header.add(iconLabel, "cell 0 0");
            header.add(titleLabel, "cell 1 0, left");
            if (extra != null) {
                header.add(extra, "cell 2 0, right");
            }
        } else {
            iconLabel.setBorder(new EmptyBorder(0, ICON_TEXT_GAP, 0, 0));
            header.add(titleLabel, "cell 0 0, left");
            if (extra != null) {
                header.add(extra, "cell 1 0, right");
            }
            header.add(iconLabel, "cell 2 0");
        }
        header.revalidate();
        header.repaint();
    }

    private void updateHeaderBorder() {
        header.setBorder(expanded
                ? new MatteBorder(0, 0, 1, 0, borderColor())
                : null);
    }

    /**
     * 设置是否绘制底部分隔线（分组内非末项才画）。仅供 {@link JCollapse} 调用。
     *
     * @param visible 是否显示分隔线
     */
    void setDividerVisible(boolean visible) {
        setBorder(visible
                ? new MatteBorder(0, 0, 1, 0, borderColor())
                : null);
    }

    private boolean isInsideExtra(Object source) {
        return extra != null && source instanceof Component component
                && SwingUtilities.isDescendingFrom(component, extra);
    }

    private static Font boldFont() {
        Font font = UIManager.getFont("Label.font");
        return font != null ? font.deriveFont(Font.BOLD) : new Font(Font.DIALOG, Font.BOLD, 12);
    }

    private static Color borderColor() {
        Color color = UIManager.getColor("Component.borderColor");
        return color != null ? color : new Color(0xD9D9D9);
    }

    /**
     * 便于测试与定制：返回头部容器。
     *
     * @return 头部容器
     */
    public JComponent getHeader() {
        return header;
    }
}
