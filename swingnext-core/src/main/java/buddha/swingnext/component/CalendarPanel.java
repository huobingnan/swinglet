package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 日历网格：日 / 月 / 年三种视图。
 */
final class CalendarPanel extends JPanel {

    private static final String DAY_CARD = "day";
    private static final String MONTH_CARD = "month";
    private static final String YEAR_CARD = "year";
    private static final int DAY_COUNT = 42;

    private final Consumer<LocalDate> dateSelected;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final JPanel dayPanel = new JPanel(new BorderLayout(0, 4));
    private final JPanel monthPanel = new JPanel(new GridLayout(4, 3, 4, 4));
    private final JPanel yearPanel = new JPanel(new GridLayout(4, 3, 4, 4));
    private final JButton previousButton;
    private final JButton nextButton;
    private final JButton yearButton;
    private final JButton monthButton;
    private final JLabel rangeLabel;
    private final CalendarGridButton[] dayButtons = new CalendarGridButton[DAY_COUNT];
    private final LocalDate[] dayDates = new LocalDate[DAY_COUNT];
    private final CalendarGridButton[] monthButtons = new CalendarGridButton[12];
    private final CalendarGridButton[] yearButtons = new CalendarGridButton[12];

    private View view = View.DAY;
    private LocalDate selectedDate;
    private LocalDate focusedDate;
    private LocalDate minDate;
    private LocalDate maxDate;
    private YearMonth viewMonth = YearMonth.now();
    private int yearPageStart = (viewMonth.getYear() / 12) * 12;
    private Color accent = new Color(0x2563EB);

    CalendarPanel(Consumer<LocalDate> dateSelected) {
        super(new BorderLayout(0, 8));
        this.dateSelected = Objects.requireNonNull(dateSelected, "dateSelected");
        setOpaque(false);
        getAccessibleContext().setAccessibleName("日历");

        previousButton = iconButton(DateTimePickerIcons.chevronLeft(16), "上一页");
        nextButton = iconButton(DateTimePickerIcons.chevronRight(16), "下一页");
        yearButton = headerButton("", "选择年份");
        monthButton = headerButton("", "选择月份");
        rangeLabel = new JLabel("", SwingConstants.LEFT);
        rangeLabel.setFont(rangeLabel.getFont().deriveFont(java.awt.Font.BOLD));
        rangeLabel.setVisible(false);

        previousButton.addActionListener(event -> page(-1));
        nextButton.addActionListener(event -> page(1));
        yearButton.addActionListener(event -> showView(View.YEAR));
        monthButton.addActionListener(event -> showView(View.MONTH));

        JPanel yearMonthPanel = new JPanel(new MigLayout(
                "insets 0, gap 2, hidemode 3", "[][][]", "[]"));
        yearMonthPanel.setOpaque(false);
        yearMonthPanel.add(yearButton);
        yearMonthPanel.add(monthButton);
        yearMonthPanel.add(rangeLabel);

        JPanel header = new JPanel(new MigLayout("insets 0, fillx", "[]6[grow,fill]6[]", "[]"));
        header.setOpaque(false);
        int navSize = UIScale.scale(28);
        header.add(previousButton, "w " + navSize + "!, h " + navSize + "!");
        header.add(yearMonthPanel, "growx, alignx left");
        header.add(nextButton, "w " + navSize + "!, h " + navSize + "!");
        add(header, BorderLayout.NORTH);

        buildDayView();
        buildMonthView();
        buildYearView();
        cardPanel.setOpaque(false);
        cardPanel.add(dayPanel, DAY_CARD);
        cardPanel.add(monthPanel, MONTH_CARD);
        cardPanel.add(yearPanel, YEAR_CARD);
        add(cardPanel, BorderLayout.CENTER);

        installKeyBindings();
        refresh();
    }

    // ------------------------------------------------------------------
    // 对外配置
    // ------------------------------------------------------------------

    void showMonthView() {
        showView(View.MONTH);
    }

    void showYearView() {
        showView(View.YEAR);
    }

    void showDayView() {
        view = View.DAY;
        cards.show(cardPanel, DAY_CARD);
        refresh();
    }

    void setSelectedDate(LocalDate date) {
        LocalDate value = date == null ? null : clampToRange(date);
        this.selectedDate = value;
        this.focusedDate = value;
        if (value != null) {
            this.viewMonth = YearMonth.from(value);
        }
        refresh();
    }

    LocalDate getSelectedDate() {
        return selectedDate;
    }

    void setDateRange(LocalDate minDate, LocalDate maxDate) {
        if (minDate != null && maxDate != null && minDate.isAfter(maxDate)) {
            throw new IllegalArgumentException("minDate must not be after maxDate");
        }
        this.minDate = minDate;
        this.maxDate = maxDate;
        if (selectedDate != null && !isSelectable(selectedDate)) {
            selectedDate = clampToRange(selectedDate);
            focusedDate = selectedDate;
        }
        refresh();
    }

    void setAccent(Color accent) {
        this.accent = accent != null ? accent : new Color(0x2563EB);
        refresh();
    }

    void focusSelected() {
        LocalDate target = focusedDate != null ? focusedDate
                : selectedDate != null ? selectedDate : LocalDate.now();
        if (view == View.DAY) {
            focusDay(target);
        } else if (view == View.MONTH) {
            int index = Math.max(0, Math.min(11, target.getMonthValue() - 1));
            SwingUtilities.invokeLater(monthButtons[index]::requestFocusInWindow);
        } else {
            int index = Math.max(0, Math.min(11, target.getYear() - yearPageStart));
            SwingUtilities.invokeLater(yearButtons[index]::requestFocusInWindow);
        }
    }

    // ------------------------------------------------------------------
    // 视图
    // ------------------------------------------------------------------

    private void showView(View target) {
        view = target;
        if (target == View.YEAR) {
            int anchorYear = selectedDate != null
                    ? selectedDate.getYear()
                    : viewMonth.getYear();
            yearPageStart = Math.floorDiv(anchorYear, 12) * 12;
        }
        cards.show(cardPanel, switch (target) {
            case DAY -> DAY_CARD;
            case MONTH -> MONTH_CARD;
            case YEAR -> YEAR_CARD;
        });
        refresh();
        focusSelected();
    }

    private void page(int delta) {
        switch (view) {
            case DAY -> viewMonth = viewMonth.plusMonths(delta);
            case MONTH -> viewMonth = viewMonth.plusYears(delta);
            case YEAR -> yearPageStart += delta * 12;
        }
        refresh();
        if (view == View.DAY) {
            focusSelected();
        }
    }

    private void refresh() {
        switch (view) {
            case DAY -> refreshDays();
            case MONTH -> refreshMonths();
            case YEAR -> refreshYears();
        }
        yearButton.setVisible(view != View.YEAR);
        monthButton.setVisible(view == View.DAY);
        rangeLabel.setVisible(view == View.YEAR);
        revalidate();
        repaint();
    }

    private void buildDayView() {
        JPanel weekdays = new JPanel(new GridLayout(1, 7, 2, 0));
        weekdays.setOpaque(false);
        for (String weekday : DateTimeFormats.WEEKDAYS) {
            JLabel label = new JLabel(weekday, SwingConstants.CENTER);
            label.setForeground(UIManager.getColor("Label.disabledForeground"));
            label.setFont(label.getFont().deriveFont(
                    Math.max(1f, label.getFont().getSize2D() - 1f)));
            weekdays.add(label);
        }
        JPanel grid = new JPanel(new GridLayout(6, 7, 2, 2));
        grid.setOpaque(false);
        for (int i = 0; i < DAY_COUNT; i++) {
            CalendarGridButton button = dayButton();
            dayButtons[i] = button;
            grid.add(button);
        }
        dayPanel.setOpaque(false);
        dayPanel.add(weekdays, BorderLayout.NORTH);
        dayPanel.add(grid, BorderLayout.CENTER);
    }

    private void buildMonthView() {
        monthPanel.setOpaque(false);
        for (int i = 0; i < 12; i++) {
            int month = i + 1;
            CalendarGridButton button = gridButton(DateTimeFormats.monthLabel(month));
            button.addActionListener(event -> selectMonth(month));
            monthButtons[i] = button;
            monthPanel.add(button);
        }
    }

    private void buildYearView() {
        yearPanel.setOpaque(false);
        for (int i = 0; i < 12; i++) {
            int offset = i;
            CalendarGridButton button = gridButton("");
            button.addActionListener(event -> selectYear(yearPageStart + offset));
            yearButtons[i] = button;
            yearPanel.add(button);
        }
    }

    // ------------------------------------------------------------------
    // 数据刷新
    // ------------------------------------------------------------------

    private void refreshDays() {
        yearButton.setText(DateTimeFormats.yearLabel(viewMonth.getYear()));
        monthButton.setText(DateTimeFormats.monthLabel(viewMonth.getMonthValue()));

        LocalDate first = viewMonth.atDay(1);
        LocalDate start = first.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        for (int i = 0; i < DAY_COUNT; i++) {
            LocalDate date = start.plusDays(i);
            CalendarGridButton button = dayButtons[i];
            dayDates[i] = date;
            button.setText(String.valueOf(date.getDayOfMonth()));
            button.setEnabled(isSelectable(date));
            button.getAccessibleContext().setAccessibleName(
                    DateTimeFormats.accessibleDate(date));
            boolean selected = date.equals(selectedDate);
            boolean today = date.equals(LocalDate.now());
            boolean adjacent = date.getMonth() != viewMonth.getMonth();
            ((DayButton) button).setState(today, selected);
            applyButtonStyle(button, selected, adjacent);
            button.setToolTipText(DateTimeFormats.accessibleDate(date));
        }
    }

    private void refreshMonths() {
        yearButton.setText(DateTimeFormats.yearLabel(viewMonth.getYear()));
        for (int i = 0; i < 12; i++) {
            int month = i + 1;
            CalendarGridButton button = monthButtons[i];
            boolean selected = selectedDate != null
                    && selectedDate.getYear() == viewMonth.getYear()
                    && selectedDate.getMonthValue() == month;
            button.setEnabled(isMonthSelectable(viewMonth.getYear(), month));
            applyButtonStyle(button, selected, false);
            button.getAccessibleContext().setAccessibleName(
                    viewMonth.getYear() + "年" + month + "月");
        }
    }

    private void refreshYears() {
        rangeLabel.setText(yearPageStart + "–" + (yearPageStart + 11));
        for (int i = 0; i < 12; i++) {
            int year = yearPageStart + i;
            CalendarGridButton button = yearButtons[i];
            button.setText(String.valueOf(year));
            boolean selected = selectedDate != null && selectedDate.getYear() == year;
            button.setEnabled(isYearSelectable(year));
            applyButtonStyle(button, selected, false);
            button.getAccessibleContext().setAccessibleName(year + "年");
        }
    }

    // ------------------------------------------------------------------
    // 选择
    // ------------------------------------------------------------------

    void selectDay(LocalDate date) {
        if (!isSelectable(date)) {
            return;
        }
        selectedDate = date;
        focusedDate = date;
        viewMonth = YearMonth.from(date);
        refresh();
        dateSelected.accept(date);
    }

    void selectMonth(int month) {
        LocalDate base = selectedDate != null ? selectedDate
                : LocalDate.of(viewMonth.getYear(), month, 1);
        LocalDate date = safeDate(viewMonth.getYear(), month, base.getDayOfMonth());
        selectedDate = clampToRange(date);
        focusedDate = selectedDate;
        viewMonth = YearMonth.from(selectedDate);
        showView(View.DAY);
    }

    void selectYear(int year) {
        LocalDate base = selectedDate != null ? selectedDate
                : LocalDate.of(year, viewMonth.getMonthValue(), 1);
        LocalDate date = safeDate(year, base.getMonthValue(), base.getDayOfMonth());
        selectedDate = clampToRange(date);
        focusedDate = selectedDate;
        viewMonth = YearMonth.from(selectedDate);
        showView(View.MONTH);
    }

    private boolean isSelectable(LocalDate date) {
        return (minDate == null || !date.isBefore(minDate))
                && (maxDate == null || !date.isAfter(maxDate));
    }

    private boolean isMonthSelectable(int year, int month) {
        YearMonth value = YearMonth.of(year, month);
        return (minDate == null || !value.atEndOfMonth().isBefore(minDate))
                && (maxDate == null || !value.atDay(1).isAfter(maxDate));
    }

    private boolean isYearSelectable(int year) {
        return (minDate == null || year >= minDate.getYear())
                && (maxDate == null || year <= maxDate.getYear());
    }

    private LocalDate clampToRange(LocalDate date) {
        LocalDate value = date;
        if (minDate != null && value.isBefore(minDate)) {
            value = minDate;
        }
        if (maxDate != null && value.isAfter(maxDate)) {
            value = maxDate;
        }
        return value;
    }

    private static LocalDate safeDate(int year, int month, int day) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return yearMonth.atDay(Math.min(day, yearMonth.lengthOfMonth()));
    }

    // ------------------------------------------------------------------
    // 键盘
    // ------------------------------------------------------------------

    private void installKeyBindings() {
        bind(KeyEvent.VK_LEFT, 0, "dayLeft", () -> moveFocus(-1, 0));
        bind(KeyEvent.VK_RIGHT, 0, "dayRight", () -> moveFocus(1, 0));
        bind(KeyEvent.VK_UP, 0, "dayUp", () -> moveFocus(0, -7));
        bind(KeyEvent.VK_DOWN, 0, "dayDown", () -> moveFocus(0, 7));
        bind(KeyEvent.VK_PAGE_UP, 0, "previousMonth", () -> moveMonth(-1));
        bind(KeyEvent.VK_PAGE_DOWN, 0, "nextMonth", () -> moveMonth(1));
        bind(KeyEvent.VK_PAGE_UP, InputEvent.CTRL_DOWN_MASK, "previousYear", () -> moveYear(-1));
        bind(KeyEvent.VK_PAGE_DOWN, InputEvent.CTRL_DOWN_MASK, "nextYear", () -> moveYear(1));
        bind(KeyEvent.VK_HOME, 0, "weekStart", () -> moveFocusTo(
                focusedOrSelected().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))));
        bind(KeyEvent.VK_END, 0, "weekEnd", () -> moveFocusTo(
                focusedOrSelected().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))));
    }

    private void bindDayKey(DayButton button, int keyCode, int modifiers,
                            String name, Runnable action) {
        button.getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(keyCode, modifiers), name);
        button.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (view == View.DAY) {
                    action.run();
                }
            }
        });
    }

    private void bind(int keyCode, int modifiers, String name, Runnable action) {
        InputMap inputMap = getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(keyCode, modifiers), name);
        actionMap.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (view == View.DAY) {
                    action.run();
                }
            }
        });
    }

    private void moveFocus(int days, int weeks) {
        moveFocusTo(focusedOrSelected().plusDays(days + weeks));
    }

    private void moveMonth(int delta) {
        moveFocusTo(focusedOrSelected().plusMonths(delta));
    }

    private void moveYear(int delta) {
        moveFocusTo(focusedOrSelected().plusYears(delta));
    }

    private void moveFocusTo(LocalDate date) {
        LocalDate target = clampToRange(date);
        focusedDate = target;
        if (!YearMonth.from(target).equals(viewMonth)) {
            viewMonth = YearMonth.from(target);
            refresh();
        }
        focusDay(target);
    }

    private LocalDate focusedOrSelected() {
        if (focusedDate != null) {
            return focusedDate;
        }
        return selectedDate != null ? selectedDate : LocalDate.now();
    }

    private void focusDay(LocalDate date) {
        if (date == null) {
            return;
        }
        if (!YearMonth.from(date).equals(viewMonth)) {
            viewMonth = YearMonth.from(date);
            refresh();
        }
        for (int i = 0; i < dayDates.length; i++) {
            if (date.equals(dayDates[i])) {
                CalendarGridButton button = dayButtons[i];
                button.requestFocusInWindow();
                return;
            }
        }
    }

    // ------------------------------------------------------------------
    // UI 辅助
    // ------------------------------------------------------------------

    private CalendarGridButton dayButton() {
        DayButton button = new DayButton();
        int index = -1;
        for (int i = 0; i < dayButtons.length; i++) {
            if (dayButtons[i] == null) {
                index = i;
                break;
            }
        }
        int slot = index;
        button.addActionListener(event -> {
            LocalDate date = dayDates[slot];
            if (date != null) {
                selectDay(date);
            }
        });
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                if (dayDates[slot] != null) {
                    focusedDate = dayDates[slot];
                }
            }
        });
        return button;
    }

    private CalendarGridButton gridButton(String text) {
        return new CalendarGridButton(text);
    }

    private JButton iconButton(javax.swing.Icon icon, String tooltip) {
        JButton button = new JButton(icon);
        button.setFocusable(true);
        button.putClientProperty(
                FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        button.setToolTipText(tooltip);
        button.getAccessibleContext().setAccessibleName(tooltip);
        return button;
    }

    private JButton headerButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setFocusable(true);
        button.putClientProperty(
                FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        button.setToolTipText(tooltip);
        button.setFont(button.getFont().deriveFont(java.awt.Font.BOLD));
        button.getAccessibleContext().setAccessibleName(tooltip);
        return button;
    }

    private void applyButtonStyle(CalendarGridButton button, boolean selected, boolean adjacent) {
        button.setSelectedLook(selected, accent);
        if (selected) {
            button.setForeground(Color.WHITE);
        } else if (adjacent) {
            button.setForeground(UIManager.getColor("Label.disabledForeground"));
        } else {
            button.setForeground(UIManager.getColor("Label.foreground"));
        }
        button.getAccessibleContext().setAccessibleDescription(selected ? "已选择" : null);
    }

    private enum View {
        DAY, MONTH, YEAR
    }

    private class CalendarGridButton extends JButton {
        private boolean selectedLook;
        private Color selectedColor = accent;

        private CalendarGridButton() {
            this("");
        }

        private CalendarGridButton(String text) {
            super(text);
            setFocusable(true);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent event) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent event) {
                    repaint();
                }
            });
            setVerticalTextPosition(SwingConstants.CENTER);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            getModel().addChangeListener(event -> {
                if (getModel().isRollover()) {
                    repaint();
                }
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent event) {
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent event) {
                    repaint();
                }
            });
        }

        private void setSelectedLook(boolean selected, Color color) {
            this.selectedLook = selected;
            this.selectedColor = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                if (selectedLook) {
                    g.setColor(selectedColor);
                    g.fill(new java.awt.geom.RoundRectangle2D.Double(
                            1, 1, getWidth() - 2, getHeight() - 2, 8, 8));
                } else if (getModel().isRollover() && isEnabled()) {
                    Color hover = UIManager.getColor("Component.borderColor");
                    if (hover != null) {
                        g.setColor(new Color(hover.getRed(), hover.getGreen(),
                                hover.getBlue(), 70));
                        g.fill(new java.awt.geom.RoundRectangle2D.Double(
                                1, 1, getWidth() - 2, getHeight() - 2, 8, 8));
                    }
                }
            } finally {
                g.dispose();
            }
            super.paintComponent(graphics);
            if (isFocusOwner()) {
                Graphics2D focus = (Graphics2D) graphics.create();
                try {
                    focus.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    focus.setColor(accent);
                    focus.setStroke(new java.awt.BasicStroke(1.5f));
                    focus.draw(new java.awt.geom.RoundRectangle2D.Double(
                            1.5, 1.5, getWidth() - 3, getHeight() - 3, 8, 8));
                } finally {
                    focus.dispose();
                }
            }
        }
    }

    private final class DayButton extends CalendarGridButton {
        private boolean today;
        private boolean selectedDay;

        private DayButton() {
            bindDayKey(this, KeyEvent.VK_LEFT, 0, "dayLeftButton", () -> moveFocus(-1, 0));
            bindDayKey(this, KeyEvent.VK_RIGHT, 0, "dayRightButton", () -> moveFocus(1, 0));
            bindDayKey(this, KeyEvent.VK_UP, 0, "dayUpButton", () -> moveFocus(0, -7));
            bindDayKey(this, KeyEvent.VK_DOWN, 0, "dayDownButton", () -> moveFocus(0, 7));
            bindDayKey(this, KeyEvent.VK_PAGE_UP, 0, "prevMonthButton", () -> moveMonth(-1));
            bindDayKey(this, KeyEvent.VK_PAGE_DOWN, 0, "nextMonthButton", () -> moveMonth(1));
            bindDayKey(this, KeyEvent.VK_PAGE_UP, InputEvent.CTRL_DOWN_MASK,
                    "prevYearButton", () -> moveYear(-1));
            bindDayKey(this, KeyEvent.VK_PAGE_DOWN, InputEvent.CTRL_DOWN_MASK,
                    "nextYearButton", () -> moveYear(1));
            bindDayKey(this, KeyEvent.VK_HOME, 0, "weekStartButton", () -> moveFocusTo(
                    focusedOrSelected().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))));
            bindDayKey(this, KeyEvent.VK_END, 0, "weekEndButton", () -> moveFocusTo(
                    focusedOrSelected().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))));
        }

        void setState(boolean today, boolean selectedDay) {
            this.today = today;
            this.selectedDay = selectedDay;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (today && !selectedDay) {
                graphics.setColor(accent);
                int width = 4;
                int x = (getWidth() - width) / 2;
                int y = getHeight() - 7;
                graphics.fillOval(x, y, width, width);
            }
        }
    }
}
