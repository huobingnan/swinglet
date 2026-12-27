package buddha.swinglet.component;

import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 折叠面板分组容器。
 *
 * <p>参考 Ant Design Collapse：把多个 {@link JCollapsePanel} 放进同一个分组，
 * 共享外边框，项之间有分隔线；开启手风琴模式后，同一时刻只允许一个面板展开。</p>
 *
 * <p>通常通过 {@code Swinglet.collapse()} 创建：</p>
 *
 * <pre>{@code
 * JCollapse group = Swinglet.collapse()
 *         .panel(Swinglet.collapsePanel("基本信息").content(form))
 *         .panel(Swinglet.collapsePanel("高级设置").content(advanced))
 *         .accordion(true)
 *         .build();
 * }</pre>
 */
public final class JCollapse extends JPanel {

    private final List<JCollapsePanel> panels = new ArrayList<>();
    private final JPanel items = new JPanel(new MigLayout("fillx, wrap 1"));

    private boolean accordion;
    private boolean bordered = true;

    /** 手风琴联动期间的守卫，避免折叠其它面板时反向触发联动。 */
    private boolean syncing;

    /**
     * 创建折叠面板分组。
     */
    public JCollapse() {
        super(new BorderLayout());
        setOpaque(false);
        items.setOpaque(false);
        add(items, BorderLayout.CENTER);
        updateBorder();
    }

    // ------------------------------------------------------------------
    // API
    // ------------------------------------------------------------------

    /**
     * 添加一个折叠面板。
     *
     * @param panel 折叠面板
     */
    public void addPanel(JCollapsePanel panel) {
        Objects.requireNonNull(panel, "panel");
        if (panels.contains(panel)) {
            return;
        }
        if (accordion && panel.isExpanded() && hasExpandedPanel()) {
            syncing = true;
            try {
                // 初始化阶段静默折叠，避免构建期触发面板回调。
                panel.setExpandedSilently(false);
            } finally {
                syncing = false;
            }
        }
        panels.add(panel);
        panel.group = this;
        items.add(panel, "growx, wrap");
        updateDividers();
    }

    /**
     * 移除一个折叠面板。
     *
     * @param panel 折叠面板
     */
    public void removePanel(JCollapsePanel panel) {
        if (panel == null || !panels.remove(panel)) {
            return;
        }
        if (panel.group == this) {
            panel.group = null;
        }
        items.remove(panel);
        updateDividers();
    }

    /**
     * 分组中的折叠面板。
     *
     * @return 面板列表（不可修改）
     */
    public List<JCollapsePanel> getPanels() {
        return Collections.unmodifiableList(new ArrayList<>(panels));
    }

    /**
     * 是否为手风琴模式。
     *
     * @return true 表示手风琴模式
     */
    public boolean isAccordion() {
        return accordion;
    }

    /**
     * 设置是否启用手风琴模式。
     *
     * <p>开启后，同一时刻只允许一个面板展开；已有的多个展开面板会保留第一个，
     * 其余自动折叠。</p>
     *
     * @param accordion 是否启用
     */
    public void setAccordion(boolean accordion) {
        this.accordion = accordion;
        if (!accordion) {
            return;
        }
        syncing = true;
        try {
            boolean kept = false;
            for (JCollapsePanel panel : panels) {
                if (!panel.isExpanded()) {
                    continue;
                }
                if (kept) {
                    // 初始化阶段静默折叠，避免构建期触发面板回调。
                    panel.setExpandedSilently(false);
                } else {
                    kept = true;
                }
            }
        } finally {
            syncing = false;
        }
    }

    /**
     * 是否显示分组外边框。
     *
     * @return true 表示显示
     */
    public boolean isBordered() {
        return bordered;
    }

    /**
     * 设置是否显示分组外边框。
     *
     * @param bordered 是否显示
     */
    public void setBordered(boolean bordered) {
        this.bordered = bordered;
        updateBorder();
    }

    // ------------------------------------------------------------------
    // 内部
    // ------------------------------------------------------------------

    /**
     * 某个面板展开后的联动处理，由 {@link JCollapsePanel} 调用。
     *
     * @param panel 刚展开的面板
     */
    void panelExpanded(JCollapsePanel panel) {
        if (!accordion || syncing) {
            return;
        }
        syncing = true;
        try {
            for (JCollapsePanel other : panels) {
                if (other != panel && other.isExpanded()) {
                    other.setExpanded(false);
                }
            }
        } finally {
            syncing = false;
        }
    }

    private boolean hasExpandedPanel() {
        for (JCollapsePanel panel : panels) {
            if (panel.isExpanded()) {
                return true;
            }
        }
        return false;
    }

    private void updateDividers() {
        for (int index = 0; index < panels.size(); index++) {
            panels.get(index).setDividerVisible(index < panels.size() - 1);
        }
    }

    private void updateBorder() {
        setBorder(bordered ? BorderFactory.createLineBorder(borderColor()) : null);
    }

    private static Color borderColor() {
        Color color = UIManager.getColor("Component.borderColor");
        return color != null ? color : new Color(0xD9D9D9);
    }
}
