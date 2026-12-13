package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JTreeSelect;
import buddha.swingnext.component.TreeSelectNode;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.List;

/**
 * JTreeSelect 树选择器示例。
 */
public final class TreeSelectDemo {

    private TreeSelectDemo() {
    }

    public static JTreeSelect<String> createTreeSelect() {
        return SwingNext.treeSelect(List.of(
                        TreeSelectNode.of("design", "设计")
                                .child(TreeSelectNode.of("ui", "UI 设计"))
                                .child(TreeSelectNode.of("ux", "UX 设计"))
                                .child(TreeSelectNode.of("interaction", "交互设计")),
                        TreeSelectNode.of("dev", "研发")
                                .child(TreeSelectNode.of("frontend", "前端"))
                                .child(TreeSelectNode.of("backend", "后端"))
                                .child(TreeSelectNode.of("qa", "测试")),
                        TreeSelectNode.of("ops", "运维")
                                .child(TreeSelectNode.of("dba", "数据库"))
                                .child(TreeSelectNode.of("sre", "SRE").disabled(true))))
                .values(List.of("ui", "frontend"))
                .multiple(true)
                .checkable(true)
                .showSearch(true)
                .allowClear(true)
                .expandAll(true)
                .placeholder("选择角色")
                .build();
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            JTreeSelect<String> treeSelect = createTreeSelect();
            JLabel status = SwingNext.label("已选：" + String.join("、", treeSelect.getSelectedLabels()))
                    .caption().build();
            treeSelect.setOnChange((values, labels) ->
                    status.setText("已选：" + String.join("、", labels)));

            JPanel content = SwingNext.panel("insets 32, fillx, wrap 1", "[grow,fill]",
                            "[]8[480!]24[]push[]")
                    .add(SwingNext.label("选择角色").subtitle().build(), "growx")
                    .add(treeSelect, "growx")
                    .add(status, "growx")
                    .build();
            JFrame frame = SwingNext.frame("swingnext · JTreeSelect")
                    .size(720, 420)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
