package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.builder.PanelBuilder;
import buddha.swinglet.component.DropdownItem;
import buddha.swinglet.component.DropdownPlacement;
import buddha.swinglet.component.DropdownTrigger;
import buddha.swinglet.component.JDropdown;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;

/**
 * JDropdown 示例：触发方式、子菜单、弹出位置、自定义弹层与受控状态。
 */
public final class DropdownDemo {

    private DropdownDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(DropdownDemo::show);
    }

    private static void show() {
        Swinglet.frame("swinglet · JDropdown")
                .size(920, 660)
                .center()
                .content(createContent())
                .show();
    }

    /**
     * 创建示例内容，供窗口和无头截图复用。
     *
     * @return 内容面板
     */
    static JPanel createContent() {
        JLabel status = Swinglet.label("就绪：打开任意菜单试试。").caption().build();

        JPanel cards = Swinglet.panel("fill, wrap 2, insets 0",
                        "[grow,fill][grow,fill]", "[]12[]12[]")
                .add(createActionsCard(status), "growx, top, h pref!")
                .add(createTriggerCard(status), "growx, top, h pref!")
                .add(createPlacementCard(status), "growx, top, h pref!")
                .add(createCustomPopupCard(status), "growx, top, h pref!")
                .add(createControlledCard(), "growx, top, span 2, h pref!")
                .build();

        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "")
                .add(Swinglet.label("JDropdown 下拉菜单").title().build(), "growx")
                .add(Swinglet.label("点击、悬停或右键打开，支持子菜单、位置切换、自定义弹层和受控状态。")
                        .caption().build(), "growx, gaptop 4")
                .add(cards, "growx, gaptop 14, pushy, h pref!")
                .add(status, "growx")
                .build();
    }

    private static JPanel createActionsCard(JLabel status) {
        JDropdown dropdown = Swinglet.dropdown(Swinglet.button("更多操作").primary().build())
                .triggerMode(DropdownTrigger.CLICK)
                .item(DropdownItem.of("view", "查看详情").icon(icon("icons/search.svg")))
                .item(DropdownItem.of("mail", "发送邮件").icon(icon("icons/mail.svg")))
                .divider()
                .item(DropdownItem.submenu("export", "导出为",
                        DropdownItem.of("export-csv", "CSV 文件"),
                        DropdownItem.of("export-pdf", "PDF 文档")))
                .divider()
                .item(DropdownItem.of("archive", "归档（无权限）")
                        .icon(icon("icons/lock.svg"))
                        .disabled(true))
                .item(DropdownItem.of("delete", "删除项目")
                        .danger()
                        .onClick(() -> status.setText("已触发删除操作（仅演示，不会真的删除）")))
                .onSelect(item -> status.setText("已选择：" + item.getKey() + " / " + item.getLabel()))
                .build();

        return card("操作菜单", "点击打开：图标、子菜单、禁用项和危险项。", dropdown);
    }

    private static JPanel createTriggerCard(JLabel status) {
        JDropdown hover = Swinglet.dropdown(Swinglet.button("悬停打开").build())
                .item("profile", "个人资料")
                .item("preferences", "偏好设置")
                .item("sign-out", "退出登录")
                .onSelect(item -> status.setText("已选择：" + item.getLabel()))
                .build();

        JDropdown context = Swinglet.dropdown(Swinglet.button("右键点击我").build())
                .triggerMode(DropdownTrigger.CONTEXT_MENU)
                .item("copy", "复制")
                .item("paste", "粘贴")
                .item("refresh", "刷新")
                .onSelect(item -> status.setText("已选择：" + item.getLabel()))
                .build();

        JPanel hoverRow = row(Swinglet.label("悬停（默认）").caption().build(), hover);
        JPanel contextRow = row(Swinglet.label("右键").caption().build(), context);

        return card("触发方式", "默认悬停打开，也可改用右键或组合多种方式。", hoverRow, contextRow);
    }

    private static JPanel createPlacementCard(JLabel status) {
        JComboBox<DropdownPlacement> placements =
                new JComboBox<>(DropdownPlacement.values());
        placements.setSelectedItem(DropdownPlacement.BOTTOM_LEFT);

        JDropdown preview = Swinglet.dropdown(Swinglet.button("按所选位置打开").build())
                .triggerMode(DropdownTrigger.CLICK)
                .placement(DropdownPlacement.BOTTOM_LEFT)
                .item("first", "操作一")
                .item("second", "操作二")
                .item("third", "操作三")
                .onSelect(item -> status.setText("已选择：" + item.getLabel()))
                .build();

        placements.addActionListener(event -> {
            DropdownPlacement selected = (DropdownPlacement) placements.getSelectedItem();
            if (selected != null) {
                preview.setPlacement(selected);
                status.setText("弹出位置：" + selected);
            }
        });

        JPanel controls = row(placements, preview);
        return card("弹出位置", "共 12 种位置，靠近屏幕边缘时自动翻转。", controls);
    }

    private static JPanel createCustomPopupCard(JLabel status) {
        JTextField keyword = Swinglet.textField()
                .placeholder("例如：订单编号")
                .build();
        JButton apply = Swinglet.button("应用").primary().build();

        JPanel filterPanel = Swinglet.panel("fill, insets 12, wrap 1", "[grow,fill]", "")
                .add(Swinglet.label("快速筛选").subtitle().build(), "growx")
                .add(Swinglet.label("输入关键字后应用到列表。").caption().build(), "growx")
                .add(keyword, "w 240!")
                .add(apply, "right")
                .build();

        JDropdown filter = Swinglet.dropdown(Swinglet.button("筛选").build())
                .triggerMode(DropdownTrigger.CLICK)
                .popupContent(filterPanel)
                .build();

        apply.addActionListener(event -> {
            String value = keyword.getText().strip();
            status.setText(value.isEmpty() ? "筛选条件为空" : "已应用筛选：" + value);
            filter.hidePopup();
        });

        return card("自定义弹层", "用任意 Swing 内容替换菜单项列表。", filter);
    }

    private static JPanel createControlledCard() {
        JLabel state = Swinglet.label("菜单状态：已关闭").caption().build();
        JButton open = Swinglet.button("打开").build();
        JButton close = Swinglet.button("关闭").build();

        JDropdown controlled = Swinglet.dropdown(Swinglet.button("受控菜单").build())
                .triggerMode(DropdownTrigger.CLICK)
                .item("copy", "复制")
                .item("rename", "重命名")
                .item(DropdownItem.of("delete", "删除").danger())
                .onOpenChange((opened, source) -> state.setText(
                        (opened ? "菜单状态：已打开" : "菜单状态：已关闭") + "（" + source.name() + "）"))
                .build();

        open.addActionListener(event -> controlled.setOpen(true));
        close.addActionListener(event -> controlled.setOpen(false));

        JPanel controls = row(open, close, Swinglet.switchButton("禁用菜单")
                .onChange(controlled::setDisabled)
                .build());

        return card("受控状态",
                "由 setOpen / setDisabled 控制，并通过 onOpenChange 观察来源。",
                controls, state);
    }

    private static JPanel card(String title, String description, Component... contents) {
        PanelBuilder builder = Swinglet.panel("fillx, insets 16, wrap 1", "[grow,fill]", "");
        builder.add(Swinglet.label(title).subtitle().build(), "growx");
        builder.add(Swinglet.label(description).caption().build(), "growx, gaptop 2");
        for (Component content : contents) {
            builder.add(content, "left, gaptop 10, w pref!, h pref!");
        }
        return builder.build();
    }

    private static JPanel row(Component... components) {
        PanelBuilder builder = Swinglet.panel("insets 0, gapx 12", "[]", "[]");
        for (Component component : components) {
            builder.add(component);
        }
        return builder.build();
    }

    private static FlatSVGIcon icon(String path) {
        return new FlatSVGIcon(path, 16, 16);
    }
}
