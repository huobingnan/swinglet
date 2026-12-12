package buddha.swingnext.builder;

import org.jdesktop.swingx.JXTable;

import javax.swing.table.TableModel;

/**
 * SwingX {@link JXTable} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xTable(...)} 创建。</p>
 */
public final class JXTableBuilder extends ComponentBuilder<JXTable, JXTableBuilder> {

    private TableModel model;
    private boolean columnControl = true;
    private boolean rollover = true;
    private boolean packAll;

    public JXTableBuilder() {
    }

    public JXTableBuilder(TableModel model) {
        this.model = model;
    }

    public JXTableBuilder model(TableModel model) {
        this.model = model;
        return this;
    }

    /**
     * 是否显示右上角的列控制按钮。
     *
     * @param visible 是否显示
     * @return {@code this}
     */
    public JXTableBuilder columnControl(boolean visible) {
        this.columnControl = visible;
        return this;
    }

    /**
     * 是否启用 rollover 效果。无头测试环境建议关闭。
     *
     * @param enabled 是否启用
     * @return {@code this}
     */
    public JXTableBuilder rollover(boolean enabled) {
        this.rollover = enabled;
        return this;
    }

    /**
     * 按内容自动调整所有列宽。
     *
     * @return {@code this}
     */
    public JXTableBuilder packAll() {
        this.packAll = true;
        return this;
    }

    @Override
    protected JXTable create() {
        return model == null ? new JXTable() : new JXTable(model);
    }

    @Override
    protected void apply(JXTable table) {
        super.apply(table);
        table.setColumnControlVisible(columnControl);
        table.setRolloverEnabled(rollover);
        if (packAll) {
            table.packAll();
        }
    }
}
