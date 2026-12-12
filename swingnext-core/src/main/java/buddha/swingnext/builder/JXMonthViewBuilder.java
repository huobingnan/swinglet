package buddha.swingnext.builder;

import org.jdesktop.swingx.JXMonthView;
import org.jdesktop.swingx.calendar.DateSelectionModel;

import java.util.Date;

/**
 * SwingX {@link JXMonthView} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xMonthView(...)} 创建。</p>
 */
public final class JXMonthViewBuilder extends ComponentBuilder<JXMonthView, JXMonthViewBuilder> {

    private Date selectionDate;
    private Integer firstDayOfWeek;
    private Boolean traversable;
    private DateSelectionModel.SelectionMode selectionMode;

    public JXMonthViewBuilder() {
    }

    public JXMonthViewBuilder(Date selectionDate) {
        this.selectionDate = selectionDate;
    }

    public JXMonthViewBuilder selectionDate(Date selectionDate) {
        this.selectionDate = selectionDate;
        return this;
    }

    public JXMonthViewBuilder firstDayOfWeek(int firstDayOfWeek) {
        this.firstDayOfWeek = firstDayOfWeek;
        return this;
    }

    public JXMonthViewBuilder traversable(boolean traversable) {
        this.traversable = traversable;
        return this;
    }

    public JXMonthViewBuilder selectionMode(DateSelectionModel.SelectionMode selectionMode) {
        this.selectionMode = selectionMode;
        return this;
    }

    @Override
    protected JXMonthView create() {
        return new JXMonthView();
    }

    @Override
    protected void apply(JXMonthView monthView) {
        super.apply(monthView);
        if (selectionDate != null) {
            monthView.setSelectionDate(selectionDate);
        }
        if (firstDayOfWeek != null) {
            monthView.setFirstDayOfWeek(firstDayOfWeek);
        }
        if (traversable != null) {
            monthView.setTraversable(traversable);
        }
        if (selectionMode != null) {
            monthView.setSelectionMode(selectionMode);
        }
    }
}
