package buddha.swingnext.builder;

import buddha.swingnext.component.JSwitch;

import javax.swing.Icon;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JSwitch} 的链式 Builder。
 *
 * <pre>{@code
 * JSwitch notifications = SwingNext.switchButton("通知")
 *         .hint("接收桌面通知和声音提醒")
 *         .icon(bellIcon)
 *         .selected(true)
 *         .onChange(on -> status.setText(on ? "已开启" : "已关闭"))
 *         .build();
 * }</pre>
 */
public final class SwitchBuilder extends ComponentBuilder<JSwitch, SwitchBuilder> {

    private final String text;
    private String hint;
    private Icon icon;
    private Icon selectedIcon;
    private JComponent labelComponent;
    private boolean showLabel = true;
    private boolean showIcon = true;
    private boolean selected;
    private Color accent;
    private final List<Consumer<Boolean>> changeHandlers = new ArrayList<>();
    private final List<Consumer<ActionEvent>> actionHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.switchButton(...)} 创建。
     *
     * @param text 标题文字，可为空
     */
    public SwitchBuilder(String text) {
        this.text = text == null ? "" : text;
    }

    /**
     * 标题下方的提示文字。
     *
     * @param hint 提示文字
     * @return {@code this}
     */
    public SwitchBuilder hint(String hint) {
        this.hint = hint;
        return this;
    }

    /**
     * 左侧图标。
     *
     * @param icon 图标
     * @return {@code this}
     */
    public SwitchBuilder icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    /**
     * 选中时替换的图标。
     *
     * @param selectedIcon 选中态图标
     * @return {@code this}
     */
    public SwitchBuilder selectedIcon(Icon selectedIcon) {
        this.selectedIcon = selectedIcon;
        return this;
    }

    /**
     * 自定义前置标签组件，替代内建标题/提示文字区域。
     *
     * @param labelComponent 自定义组件
     * @return {@code this}
     */
    public SwitchBuilder label(JComponent labelComponent) {
        this.labelComponent = labelComponent;
        return this;
    }

    /**
     * 是否显示前置标签。集成到 JForm 等已有字段标签的表单里时，可以关闭。
     *
     * @param showLabel 是否显示
     * @return {@code this}
     */
    public SwitchBuilder showLabel(boolean showLabel) {
        this.showLabel = showLabel;
        return this;
    }

    /**
     * 紧凑模式：隐藏前置标签和图标，只保留开关轨道。
     *
     * @return {@code this}
     */
    public SwitchBuilder compact() {
        this.showLabel = false;
        this.showIcon = false;
        return this;
    }

    public SwitchBuilder showIcon(boolean showIcon) {
        this.showIcon = showIcon;
        return this;
    }

    public SwitchBuilder selected(boolean selected) {
        this.selected = selected;
        return this;
    }

    /**
     * 打开开关。
     *
     * @return {@code this}
     */
    public SwitchBuilder checked() {
        return selected(true);
    }

    public SwitchBuilder accent(Color accent) {
        this.accent = accent;
        return this;
    }

    /**
     * 状态变化回调。
     *
     * @param handler 参数为新状态
     * @return {@code this}
     */
    public SwitchBuilder onChange(Consumer<Boolean> handler) {
        changeHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    /**
     * 用户点击切换后的 ActionEvent 回调。
     *
     * @param handler 回调
     * @return {@code this}
     */
    public SwitchBuilder onAction(Consumer<ActionEvent> handler) {
        actionHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JSwitch create() {
        return new JSwitch(text);
    }

    @Override
    protected void apply(JSwitch toggle) {
        if (hint != null) {
            toggle.setHint(hint);
        }
        toggle.setIcon(icon);
        toggle.setSelectedIcon(selectedIcon);
        toggle.setShowIcon(showIcon);
        toggle.setShowLabel(showLabel);
        toggle.setLabelComponent(labelComponent);
        toggle.setSelected(selected);
        if (accent != null) {
            toggle.setAccent(accent);
        }
        for (Consumer<Boolean> handler : changeHandlers) {
            toggle.addChangeConsumer(handler);
        }
        for (Consumer<ActionEvent> handler : actionHandlers) {
            toggle.addActionListener(handler::accept);
        }
        super.apply(toggle);
    }
}
