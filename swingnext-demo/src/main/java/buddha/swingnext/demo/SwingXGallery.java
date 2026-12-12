package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.util.Date;

/**
 * SwingX 核心增强组件画廊。
 */
public final class SwingXGallery {

    private SwingXGallery() {
    }

    public static JPanel createContent() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("数据", dataTab());
        tabs.addTab("日期", dateTab());
        tabs.addTab("反馈", feedbackTab());
        tabs.addTab("容器", containerTab());
        return SwingNext.panel("fill, insets 16")
                .add(tabs, "grow, push")
                .build();
    }

    private static JPanel dataTab() {
        JScrollPane tableScroll = new JScrollPane(SwingNext.xTable(
                        new Object[][]{{"Alice", "Admin"}, {"Bob", "User"}, {"Carol", "User"}},
                        new String[]{"Name", "Role"})
                .columnControl(true)
                .rollover(false)
                .packAll()
                .build());

        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Users");
        root.add(new DefaultMutableTreeNode("Alice"));
        root.add(new DefaultMutableTreeNode("Bob"));
        JScrollPane treeScroll = new JScrollPane(SwingNext.xTree(new DefaultTreeModel(root))
                .expandAll()
                .rollover(false)
                .build());

        JScrollPane listScroll = new JScrollPane(SwingNext.xList(
                        new Object[]{"Alpha", "Bravo", "Charlie"})
                .sortable(true)
                .rollover(false)
                .build());

        return SwingNext.panel("fill, insets 16, wrap 1", "[grow,fill]", "[]16[]16[grow,fill]")
                .add(tableScroll, "growx, h 180!")
                .add(treeScroll, "growx, h 160!")
                .add(listScroll, "growx, h 120!")
                .build();
    }

    private static JPanel dateTab() {
        return SwingNext.panel("fill, insets 16, wrap 1", "[grow,fill]", "[]16[]")
                .add(SwingNext.xDatePicker(new Date())
                        .formats("yyyy-MM-dd")
                        .build(), "left")
                .add(SwingNext.xMonthView(new Date()).build(), "grow, push")
                .build();
    }

    private static JPanel feedbackTab() {
        return SwingNext.panel("fill, insets 16, wrap 1", "[grow,fill]", "[]16[]16[]16[]")
                .add(SwingNext.xHeader("SwingX 增强组件", "FlatLaf + SwingX 的组合示例")
                        .build(), "growx")
                .add(SwingNext.xSearchField().instantSearch(true).build(), "growx")
                .add(SwingNext.xHyperlink("打开 SwingX 项目主页")
                        .onClick(event -> System.out.println("link clicked"))
                        .build(), "left")
                .add(SwingNext.xBusyLabel().size(32).build(), "left")
                .build();
    }

    private static JPanel containerTab() {
        JPanel taskPaneContent = SwingNext.panel("fill, insets 8")
                .add(new JLabel("任务面板内容"))
                .build();

        return SwingNext.panel("fill, insets 16, wrap 1", "[grow,fill]", "[]16[]16[]")
                .add(SwingNext.xTaskPaneContainer()
                        .add(SwingNext.xTaskPane("常规").add(taskPaneContent))
                        .add(SwingNext.xTaskPane("高级").add(new JLabel("高级设置")))
                        .build(), "growx")
                .add(SwingNext.xTitledPanel("带标题面板")
                        .content(new JLabel("JXTitledPanel 内容"))
                        .build(), "growx")
                .add(SwingNext.xCollapsiblePane()
                        .direction(org.jdesktop.swingx.JXCollapsiblePane.Direction.DOWN)
                        .content(new JLabel("可折叠内容"))
                        .build(), "growx")
                .build();
    }
}
