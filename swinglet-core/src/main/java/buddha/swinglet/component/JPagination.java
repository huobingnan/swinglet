package buddha.swinglet.component;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * 分页器。
 *
 * <p>参考 Ant Design Pagination：总数、上一页/下一页、页码省略、每页条数、
 * 快速跳页；可以直接绑定 {@link PagedTableModel} 与 JTable 联动。</p>
 *
 * <pre>{@code
 * PagedTableModel paged = new PagedTableModel(sourceModel, 10);
 * JTable table = new JTable(paged);
 *
 * JPagination pagination = Swinglet.pagination(paged)
 *         .showSizeChanger(true)
 *         .showTotal(total -> "共 " + total + " 条")
 *         .build();
 * }</pre>
 */
public final class JPagination extends JPanel {

    private static final Color ACCENT = new Color(0x2563EB);

    private int total;
    private int current = 1;
    private int pageSize = 10;
    private List<Integer> pageSizeOptions = new ArrayList<>(List.of(10, 20, 50, 100));
    private boolean showSizeChanger;
    private boolean showQuickJumper;
    private IntFunction<String> totalFormatter;
    private PaginationChangeListener onChange;
    private PagedTableModel pagedModel;
    private PagedTableModel.Listener modelListener;
    private boolean rebuilding;

    public JPagination() {
        super(new FlowLayout(FlowLayout.LEFT, 6, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
    }

    // ------------------------------------------------------------------
    // 配置
    // ------------------------------------------------------------------

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = Math.max(0, total);
        current = clampPage(current);
        rebuild();
    }

    public int getCurrent() {
        return current;
    }

    /**
     * 编程设置当前页，不触发 onChange；绑定模型时会同步更新 TableModel。
     *
     * @param current 页码，从 1 开始
     */
    public void setCurrent(int current) {
        changePage(current, false);
    }

    public int getPageSize() {
        return pageSize;
    }

    /**
     * 编程设置每页条数，重置到第 1 页，不触发 onChange。
     *
     * @param pageSize 每页条数
     */
    public void setPageSize(int pageSize) {
        changePageSize(pageSize, false);
    }

    public int getPageCount() {
        return Math.max(1, (int) (((long) total + pageSize - 1L) / pageSize));
    }

    public boolean isShowSizeChanger() {
        return showSizeChanger;
    }

    public void setShowSizeChanger(boolean showSizeChanger) {
        this.showSizeChanger = showSizeChanger;
        rebuild();
    }

    public boolean isShowQuickJumper() {
        return showQuickJumper;
    }

    public void setShowQuickJumper(boolean showQuickJumper) {
        this.showQuickJumper = showQuickJumper;
        rebuild();
    }

    public void setShowTotal(IntFunction<String> formatter) {
        this.totalFormatter = formatter;
        rebuild();
    }

    public void setPageSizeOptions(int... options) {
        List<Integer> values = new ArrayList<>();
        for (int option : options) {
            if (option > 0 && !values.contains(option)) {
                values.add(option);
            }
        }
        if (values.isEmpty()) {
            values.add(pageSize);
        }
        if (!values.contains(pageSize)) {
            values.add(pageSize);
        }
        this.pageSizeOptions = values;
        rebuild();
    }

    public void setOnChange(PaginationChangeListener onChange) {
        this.onChange = onChange;
    }

    /**
     * 绑定分页表格模型；分页器与 JTable 共享页码、每页条数和总行数。
     *
     * @param model 分页表格模型
     * @return {@code this}
     */
    public JPagination bind(PagedTableModel model) {
        if (pagedModel != null && modelListener != null) {
            pagedModel.removeListener(modelListener);
        }
        pagedModel = model;
        if (model != null) {
            modelListener = this::syncFromModel;
            model.addListener(modelListener);
            syncFromModel();
        } else {
            rebuild();
        }
        return this;
    }

    public void unbind() {
        bind(null);
    }

    private void syncFromModel() {
        total = pagedModel.getTotalRowCount();
        pageSize = pagedModel.getPageSize();
        current = pagedModel.getPage();
        if (!pageSizeOptions.contains(pageSize)) {
            pageSizeOptions = new ArrayList<>(pageSizeOptions);
            pageSizeOptions.add(pageSize);
        }
        rebuild();
    }

    // ------------------------------------------------------------------
    // 操作
    // ------------------------------------------------------------------

    private void changePage(int page, boolean fire) {
        int next = clampPage(page);
        if (next == current) {
            return;
        }
        current = next;
        if (pagedModel != null) {
            pagedModel.setPage(next);
        }
        rebuild();
        if (fire && onChange != null) {
            onChange.onChange(current, pageSize);
        }
    }

    private void changePageSize(int size, boolean fire) {
        int next = Math.max(1, size);
        if (next == pageSize) {
            return;
        }
        pageSize = next;
        current = 1;
        if (!pageSizeOptions.contains(pageSize)) {
            pageSizeOptions = new ArrayList<>(pageSizeOptions);
            pageSizeOptions.add(pageSize);
        }
        if (pagedModel != null) {
            pagedModel.setPageSize(next);
        }
        rebuild();
        if (fire && onChange != null) {
            onChange.onChange(current, pageSize);
        }
    }

    private int clampPage(int page) {
        return Math.max(1, Math.min(getPageCount(), page));
    }

    // ------------------------------------------------------------------
    // 渲染
    // ------------------------------------------------------------------

    private void rebuild() {
        if (rebuilding) {
            return;
        }
        rebuilding = true;
        try {
            removeAll();
            if (totalFormatter != null) {
                JLabel totalLabel = new JLabel(totalFormatter.apply(total));
                totalLabel.setForeground(muted());
                totalLabel.setFont(baseFont());
                add(totalLabel);
            }

            JButton previous = createArrowButton("‹", "上一页",
                    current > 1, () -> changePage(current - 1, true));
            add(previous);

            for (Integer page : pageNumbers()) {
                if (page == null) {
                    JLabel ellipsis = new JLabel("…");
                    ellipsis.setForeground(muted());
                    ellipsis.setFont(baseFont());
                    ellipsis.getAccessibleContext().setAccessibleName("更多页码");
                    add(ellipsis);
                    continue;
                }
                JButton button = createPageButton(page);
                add(button);
            }

            JButton next = createArrowButton("›", "下一页",
                    current < getPageCount(), () -> changePage(current + 1, true));
            add(next);

            if (showSizeChanger) {
                JComboBox<Integer> sizeBox = new JComboBox<>(
                        pageSizeOptions.toArray(Integer[]::new));
                sizeBox.setSelectedItem(pageSize);
                sizeBox.setFocusable(false);
                sizeBox.setPreferredSize(new java.awt.Dimension(64, 30));
                sizeBox.addActionListener(event -> {
                    if (!rebuilding && sizeBox.getSelectedItem() instanceof Integer size) {
                        changePageSize(size, true);
                    }
                });
                add(sizeBox);
                JLabel suffix = new JLabel("条/页");
                suffix.setForeground(muted());
                suffix.setFont(baseFont());
                add(suffix);
            }

            if (showQuickJumper) {
                JLabel prefix = new JLabel("跳至");
                prefix.setForeground(muted());
                prefix.setFont(baseFont());
                add(prefix);
                JTextField jumper = new JTextField(3);
                jumper.setHorizontalAlignment(JTextField.CENTER);
                jumper.addActionListener(event -> {
                    try {
                        int page = Integer.parseInt(jumper.getText().trim());
                        changePage(page, true);
                    } catch (NumberFormatException ignored) {
                        jumper.setText(String.valueOf(current));
                    }
                });
                jumper.putClientProperty(
                        FlatClientProperties.PLACEHOLDER_TEXT, String.valueOf(current));
                add(jumper);
                JLabel suffix = new JLabel("页");
                suffix.setForeground(muted());
                suffix.setFont(baseFont());
                add(suffix);
            }

            revalidate();
            repaint();
        } finally {
            rebuilding = false;
        }
    }

    private List<Integer> pageNumbers() {
        List<Integer> pages = new ArrayList<>();
        int count = getPageCount();
        if (count <= 7) {
            for (int i = 1; i <= count; i++) {
                pages.add(i);
            }
            return pages;
        }
        if (current <= 4) {
            pages.addAll(java.util.Arrays.asList(1, 2, 3, 4, 5, null, count));
        } else if (current >= count - 3) {
            pages.addAll(java.util.Arrays.asList(1, null, count - 4, count - 3,
                    count - 2, count - 1, count));
        } else {
            pages.addAll(java.util.Arrays.asList(1, null, current - 1, current,
                    current + 1, null, count));
        }
        return pages;
    }

    private JButton createPageButton(int page) {
        JButton button = createBorderlessButton(String.valueOf(page));
        button.setToolTipText("第 " + page + " 页");
        button.getAccessibleContext().setAccessibleName("第 " + page + " 页");
        if (page == current) {
            button.setForeground(ACCENT);
            button.setFont(baseFont().deriveFont(Font.BOLD));
            button.getAccessibleContext().setAccessibleDescription("当前页");
        }
        button.addActionListener(event -> changePage(page, true));
        button.setPreferredSize(new java.awt.Dimension(30, 30));
        return button;
    }

    private JButton createArrowButton(String text, String tooltip,
                                      boolean enabled, Runnable action) {
        JButton button = createBorderlessButton(text);
        button.setToolTipText(tooltip);
        button.setEnabled(enabled);
        button.setFont(baseFont().deriveFont(Font.PLAIN, 15f));
        button.setPreferredSize(new java.awt.Dimension(30, 30));
        button.addActionListener(event -> action.run());
        return button;
    }

    private JButton createBorderlessButton(String text) {
        JButton button = new JButton(text);
        // Keep page controls in the normal tab sequence so the pager is fully keyboard operable.
        button.setMargin(new java.awt.Insets(0, 4, 0, 4));
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        return button;
    }

    private static Font baseFont() {
        Font base = UIManager.getFont("Label.font");
        return base != null ? base : new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    }

    private static Color muted() {
        Color color = UIManager.getColor("Label.disabledForeground");
        return color != null ? color : new Color(0x6B7280);
    }
}
