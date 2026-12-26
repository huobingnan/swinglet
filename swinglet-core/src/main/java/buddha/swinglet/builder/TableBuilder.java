package buddha.swinglet.builder;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.awt.Color;
import java.util.Objects;

/**
 * {@link JTable} 的链式 Builder。
 *
 * <p>默认套用 FlatLaf 的表格外观：更宽松的行高、只保留横向分隔线、圆角选中。
 * 这些都通过 FlatLaf 的 {@code style} 客户端属性下发，因此可以继续用
 * {@link ComponentBuilder#style(String)} 追加自定义属性——Builder 的默认值会被
 * 用户显式设置的部分覆盖。</p>
 *
 * <pre>{@code
 * JTable table = Swinglet.table(model)
 *         .rowHeight(40)
 *         .roundedSelection(true)
 *         .autoResizeMode(AutoSizeMode.AUTO_RESIZE_ALL_COLUMNS)
 *         .build();
 * }</pre>
 */
public final class TableBuilder extends ComponentBuilder<JTable, TableBuilder> {

    /** 默认行高（逻辑像素）。 */
    private static final int DEFAULT_ROW_HEIGHT = 36;

    /** 圆角选中的圆角半径（FlatLaf {@code selectionArc}）。 */
    private static final int SELECTION_ARC = 8;

    private TableModel model;
    private int rowHeight = DEFAULT_ROW_HEIGHT;
    private boolean verticalLines;
    private boolean horizontalLines = true;
    private boolean roundedSelection = true;
    private Color selectionBackground;
    private Color selectionForeground;
    private boolean fillsViewportHeight = true;
    private int autoResizeMode = JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS;
    private int selectionMode = ListSelectionModel.MULTIPLE_INTERVAL_SELECTION;
    private Boolean autoCreateRowSorter;

    /**
     * 通常通过 {@code Swinglet.table(...)} 创建。
     */
    public TableBuilder() {
    }

    /**
     * 通常通过 {@code Swinglet.table(...)} 创建。
     *
     * @param model 数据模型
     */
    public TableBuilder(TableModel model) {
        this.model = model;
    }

    /**
     * 设置数据模型。
     *
     * @param model 数据模型
     * @return {@code this}
     */
    public TableBuilder model(TableModel model) {
        this.model = model;
        return this;
    }

    /**
     * 用二维数组直接构造数据。
     *
     * @param data    行数据
     * @param columns 列名
     * @return {@code this}
     */
    public TableBuilder rows(Object[][] data, String[] columns) {
        this.model = new DefaultTableModel(data, columns);
        return this;
    }

    /**
     * 行高（逻辑像素）。默认 36。
     *
     * @param rowHeight 行高
     * @return {@code this}
     */
    public TableBuilder rowHeight(int rowHeight) {
        if (rowHeight <= 0) {
            throw new IllegalArgumentException("rowHeight must be positive");
        }
        this.rowHeight = rowHeight;
        return this;
    }

    /**
     * 是否显示竖向网格线。默认不显示。
     *
     * @param visible 是否显示
     * @return {@code this}
     */
    public TableBuilder verticalLines(boolean visible) {
        this.verticalLines = visible;
        return this;
    }

    /**
     * 是否显示横向分隔线。默认显示。
     *
     * @param visible 是否显示
     * @return {@code this}
     */
    public TableBuilder horizontalLines(boolean visible) {
        this.horizontalLines = visible;
        return this;
    }

    /**
     * 选中行是否使用圆角。默认开启（FlatLaf {@code selectionArc}）。
     *
     * @param enabled 是否开启
     * @return {@code this}
     */
    public TableBuilder roundedSelection(boolean enabled) {
        this.roundedSelection = enabled;
        return this;
    }

    /**
     * 自定义选中配色。
     *
     * @param background 选中背景色
     * @param foreground 选中前景色
     * @return {@code this}
     */
    public TableBuilder selectionColors(Color background, Color foreground) {
        this.selectionBackground = background;
        this.selectionForeground = foreground;
        return this;
    }

    /**
     * 行数不足时是否用空白铺满视图区。默认开启。
     *
     * @param enabled 是否开启
     * @return {@code this}
     */
    public TableBuilder fillsViewportHeight(boolean enabled) {
        this.fillsViewportHeight = enabled;
        return this;
    }

    /**
     * 列宽自适应策略，取 {@link JTable} 的 {@code AUTO_RESIZE_*} 常量。
     *
     * @param mode 自适应模式
     * @return {@code this}
     */
    public TableBuilder autoResizeMode(int mode) {
        this.autoResizeMode = mode;
        return this;
    }

    /**
     * 选择模式，取 {@link ListSelectionModel} 常量。
     *
     * @param mode 选择模式
     * @return {@code this}
     */
    public TableBuilder selectionMode(int mode) {
        this.selectionMode = mode;
        return this;
    }

    /**
     * 是否启用表格自带的排序器（只在当前数据范围内排序）。
     *
     * <p>分页表格请使用 {@code PagedTableBuilder.sortable(boolean)}，它会把排序器
     * 装在源模型上，排序才能跨页生效。</p>
     *
     * @param enabled 是否启用
     * @return {@code this}
     */
    public TableBuilder autoCreateRowSorter(boolean enabled) {
        this.autoCreateRowSorter = enabled;
        return this;
    }

    @Override
    protected JTable create() {
        return model == null ? new JTable() : new JTable(model);
    }

    @Override
    protected void apply(JTable table) {
        // 原生属性先落，随后由用户的 style 覆盖（FlatLaf 样式后写覆盖先写）。
        table.setRowHeight(UIScale.scale(rowHeight));
        table.setFillsViewportHeight(fillsViewportHeight);
        table.setAutoResizeMode(autoResizeMode);
        table.setSelectionMode(selectionMode);
        if (autoCreateRowSorter != null) {
            table.setAutoCreateRowSorter(autoCreateRowSorter);
        }

        super.apply(table);

        // FlatLaf 外观：默认值在前，用户自定义的 style 在后（后者优先）。
        String defaults = buildDefaultStyle();
        String userStyle = FlatStyles.current(table);
        table.putClientProperty(FlatClientProperties.STYLE,
                userStyle == null ? defaults : FlatStyles.merge(defaults, userStyle));
    }

    private String buildDefaultStyle() {
        StringBuilder style = new StringBuilder();
        style.append("rowHeight: ").append(rowHeight);
        style.append("; showVerticalLines: ").append(verticalLines);
        style.append("; showHorizontalLines: ").append(horizontalLines);
        if (roundedSelection) {
            style.append("; selectionArc: ").append(SELECTION_ARC);
        }
        if (selectionBackground != null) {
            style.append("; selectionBackground: ").append(hex(selectionBackground));
        }
        if (selectionForeground != null) {
            style.append("; selectionForeground: ").append(hex(selectionForeground));
        }
        return style.toString();
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }
}
