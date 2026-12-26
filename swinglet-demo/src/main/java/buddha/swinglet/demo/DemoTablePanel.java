package buddha.swinglet.demo;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;

/**
 * 无头渲染用的表格面板。
 *
 * <p>无头环境下滚动区的表头不会绘制，这里把表头单独放进面板，保证截图里能看到
 * 表头（含排序箭头）。</p>
 */
final class DemoTablePanel extends JPanel {

    DemoTablePanel(JTable table) {
        super(new BorderLayout());
        setOpaque(false);

        JTableHeader header = new JTableHeader(table.getColumnModel()) {
            @Override
            public Rectangle getVisibleRect() {
                if (!isShowing() && getWidth() > 0 && getHeight() > 0) {
                    return new Rectangle(0, 0, getWidth(), getHeight());
                }
                return super.getVisibleRect();
            }
        };
        table.setTableHeader(header);
        header.setPreferredSize(new Dimension(0,
                Math.max(24, header.getPreferredSize().height)));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(null);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }
}
