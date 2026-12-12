package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import org.jdesktop.swingx.JXBusyLabel;
import org.jdesktop.swingx.JXCollapsiblePane;
import org.jdesktop.swingx.JXComboBox;
import org.jdesktop.swingx.JXDatePicker;
import org.jdesktop.swingx.JXHeader;
import org.jdesktop.swingx.JXHyperlink;
import org.jdesktop.swingx.JXList;
import org.jdesktop.swingx.JXMonthView;
import org.jdesktop.swingx.JXSearchField;
import org.jdesktop.swingx.JXStatusBar;
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.JXTaskPaneContainer;
import org.jdesktop.swingx.JXTitledPanel;
import org.jdesktop.swingx.JXTree;
import org.junit.jupiter.api.Test;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingXBuildersTest {

    @Test
    void tableBuilderCreatesJXTable() {
        JXTable table = SwingNext.xTable(
                        new Object[][]{{"Alice", "Admin"}, {"Bob", "User"}},
                        new String[]{"Name", "Role"})
                .columnControl(false)
                .rollover(false)
                .build();

        assertEquals(2, table.getRowCount());
        assertFalse(table.isColumnControlVisible());
    }

    @Test
    void treeBuilderCreatesJXTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Root");
        root.add(new DefaultMutableTreeNode("Child"));

        JXTree tree = SwingNext.xTree(new DefaultTreeModel(root))
                .expandAll()
                .rollover(false)
                .build();

        assertNotNull(tree.getModel());
        assertEquals(2, tree.getRowCount());
    }

    @Test
    void listBuilderCreatesJXList() {
        JXList list = SwingNext.xList(new Object[]{"A", "B"})
                .sortable(true)
                .rollover(false)
                .build();

        assertEquals(2, list.getModel().getSize());
        assertTrue(list.isSortable());
    }

    @Test
    void listBuilderAcceptsListModel() {
        DefaultListModel<String> model = new DefaultListModel<>();
        model.addElement("A");

        JXList list = SwingNext.xList(model).rollover(false).build();

        assertEquals(1, list.getModel().getSize());
    }

    @Test
    void comboBoxBuilderCreatesJXComboBox() {
        JXComboBox comboBox = SwingNext.xComboBox(new Object[]{"A", "B"})
                .selected("B")
                .build();

        assertEquals("B", comboBox.getSelectedItem());
    }

    @Test
    void datePickerBuilderCreatesJXDatePicker() {
        Date date = new Date(0L);
        JXDatePicker picker = SwingNext.xDatePicker(date)
                .formats("yyyy-MM-dd")
                .build();

        assertNotNull(picker.getDate());
        java.util.Calendar expected = java.util.Calendar.getInstance();
        expected.setTime(date);
        java.util.Calendar actual = java.util.Calendar.getInstance();
        actual.setTime(picker.getDate());
        assertEquals(expected.get(java.util.Calendar.YEAR), actual.get(java.util.Calendar.YEAR));
        assertEquals(expected.get(java.util.Calendar.MONTH), actual.get(java.util.Calendar.MONTH));
        assertEquals(expected.get(java.util.Calendar.DAY_OF_MONTH),
                actual.get(java.util.Calendar.DAY_OF_MONTH));
        assertEquals(1, picker.getFormats().length);
    }

    @Test
    void monthViewBuilderCreatesJXMonthView() {
        JXMonthView monthView = SwingNext.xMonthView()
                .selectionDate(new Date(0L))
                .firstDayOfWeek(2)
                .traversable(true)
                .build();

        assertNotNull(monthView.getSelectionDate());
        assertEquals(2, monthView.getFirstDayOfWeek());
        assertTrue(monthView.isTraversable());
    }

    @Test
    void busyLabelBuilderCreatesJXBusyLabel() {
        JXBusyLabel label = SwingNext.xBusyLabel().size(24).build();

        assertTrue(label.isBusy());
    }

    @Test
    void hyperlinkBuilderCreatesJXHyperlink() {
        AtomicInteger clicks = new AtomicInteger();
        JXHyperlink link = SwingNext.xHyperlink("Open")
                .onClick(event -> clicks.incrementAndGet())
                .build();

        assertEquals("Open", link.getText());
        link.doClick();
        assertEquals(1, clicks.get());
    }

    @Test
    void searchFieldBuilderCreatesJXSearchField() {
        JXSearchField field = SwingNext.xSearchField()
                .instantSearch(true)
                .build();

        assertTrue(field.isInstantSearchMode());
    }

    @Test
    void statusBarBuilderAddsComponents() {
        JXStatusBar statusBar = SwingNext.xStatusBar()
                .add(new JLabel("Ready"))
                .build();

        assertTrue(statusBar.getComponentCount() > 0);
    }

    @Test
    void taskPaneBuilderAddsContent() {
        JXTaskPane pane = SwingNext.xTaskPane("Details")
                .collapsed(false)
                .add(new JLabel("Content"))
                .build();

        assertEquals("Details", pane.getTitle());
        assertFalse(pane.isCollapsed());
        assertTrue(pane.getContentPane().getComponentCount() > 0);
    }

    @Test
    void taskPaneContainerBuilderAddsPanes() {
        JXTaskPaneContainer container = SwingNext.xTaskPaneContainer()
                .add(SwingNext.xTaskPane("One").add(new JLabel("1")))
                .add(SwingNext.xTaskPane("Two").add(new JLabel("2")))
                .build();

        assertEquals(2, container.getComponentCount());
    }

    @Test
    void collapsiblePaneBuilderAddsContent() {
        JXCollapsiblePane pane = SwingNext.xCollapsiblePane()
                .direction(JXCollapsiblePane.Direction.LEFT)
                .collapsed(true)
                .content(new JLabel("Content"))
                .build();

        assertTrue(pane.isCollapsed());
        assertNotNull(pane.getContentPane());
    }

    @Test
    void titledPanelBuilderAddsContent() {
        JXTitledPanel panel = SwingNext.xTitledPanel("Title")
                .content(new JLabel("Content"))
                .build();

        assertEquals("Title", panel.getTitle());
        assertNotNull(panel.getContentContainer());
    }

    @Test
    void headerBuilderCreatesJXHeader() {
        JXHeader header = SwingNext.xHeader("Title", "Description").build();

        assertEquals("Title", header.getTitle());
        assertEquals("Description", header.getDescription());
    }

    @Test
    void builderIsSingleUse() {
        JXTableBuilder builder = SwingNext.xTable();
        builder.build();
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, builder::build);
    }
}
