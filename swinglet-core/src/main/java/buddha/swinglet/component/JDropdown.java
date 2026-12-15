package buddha.swinglet.component;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.Component;
import java.awt.Container;
import java.awt.Insets;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 锚定于任意 Swing 触发组件的下拉菜单。
 *
 * <p>默认使用悬停触发，支持 12 种弹出位置、菜单项选择、子菜单、自定义弹层内容和
 * 受控开关。通常通过 {@code Swinglet.dropdown()} 创建。</p>
 */
public final class JDropdown extends JPanel {

    private static final int HOVER_CLOSE_DELAY_MS = 180;

    private final JPopupMenu popupMenu = new JPopupMenu();
    private final Timer hoverCloseTimer;
    private final MouseAdapter triggerMouseListener = new MouseAdapter() {
        private boolean openWhenPressed;
        private boolean contextShown;

        @Override
        public void mouseEntered(MouseEvent event) {
            if (triggerModes.contains(DropdownTrigger.HOVER) && canOpen()) {
                hoverCloseTimer.stop();
                showPopup(DropdownOpenSource.TRIGGER, null);
            }
        }

        @Override
        public void mouseExited(MouseEvent event) {
            if (triggerModes.contains(DropdownTrigger.HOVER)) {
                scheduleHoverClose();
            }
        }

        @Override
        public void mousePressed(MouseEvent event) {
            openWhenPressed = popupMenu.isVisible();
            contextShown = false;
            if (triggerModes.contains(DropdownTrigger.CONTEXT_MENU)
                    && event.isPopupTrigger() && canOpen()) {
                showPopup(DropdownOpenSource.TRIGGER, event.getPoint());
                contextShown = true;
            }
        }

        @Override
        public void mouseReleased(MouseEvent event) {
            if (triggerModes.contains(DropdownTrigger.CONTEXT_MENU)
                    && event.isPopupTrigger() && !contextShown && canOpen()) {
                showPopup(DropdownOpenSource.TRIGGER, event.getPoint());
                contextShown = true;
            }
            if (triggerModes.contains(DropdownTrigger.CLICK)
                    && SwingUtilities.isLeftMouseButton(event) && canOpen()) {
                if (openWhenPressed) {
                    hidePopup(DropdownOpenSource.TRIGGER);
                } else {
                    showPopup(DropdownOpenSource.TRIGGER, null);
                }
            }
        }
    };
    private final MouseAdapter popupHoverListener = new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent event) {
            hoverCloseTimer.stop();
        }

        @Override
        public void mouseExited(MouseEvent event) {
            if (triggerModes.contains(DropdownTrigger.HOVER)) {
                scheduleHoverClose();
            }
        }
    };

    private Component trigger;
    private boolean triggerWasEnabled = true;
    private boolean disabled;
    private boolean closeOnItemClick = true;
    private boolean autoAdjustOverflow = true;
    private boolean open;
    private DropdownPlacement placement = DropdownPlacement.BOTTOM_LEFT;
    private EnumSet<DropdownTrigger> triggerModes = EnumSet.of(DropdownTrigger.HOVER);
    private List<DropdownItem> items = List.of();
    private Consumer<DropdownItem> onSelect;
    private BiConsumer<Boolean, DropdownOpenSource> onOpenChange;
    private DropdownOpenSource requestedOpenSource = DropdownOpenSource.MENU;

    /** 通常通过 {@code Swinglet.dropdown()} 创建。 */
    public JDropdown() {
        super();
        setLayout(new java.awt.BorderLayout());
        setOpaque(false);
        hoverCloseTimer = new Timer(HOVER_CLOSE_DELAY_MS, event -> closeIfPointerOutside());
        hoverCloseTimer.setRepeats(false);
        popupMenu.setFocusable(true);
        popupMenu.addMouseListener(popupHoverListener);
        if (UIManager.getBorder("PopupMenu.border") != null) {
            popupMenu.setBorder(UIManager.getBorder("PopupMenu.border"));
        }
        popupMenu.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent event) {
                if (!open) {
                    open = true;
                    fireOpenChange(true, requestedOpenSource);
                    requestedOpenSource = DropdownOpenSource.MENU;
                }
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent event) {
                hoverCloseTimer.stop();
                if (open) {
                    open = false;
                    fireOpenChange(false, requestedOpenSource);
                }
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent event) {
                requestedOpenSource = DropdownOpenSource.MENU;
            }
        });
    }

    public Component getTrigger() {
        return trigger;
    }

    public void setTrigger(Component trigger) {
        if (this.trigger == trigger) {
            return;
        }
        hidePopup(DropdownOpenSource.PROGRAMMATIC);
        if (this.trigger != null) {
            this.trigger.removeMouseListener(triggerMouseListener);
            remove(this.trigger);
        }
        this.trigger = trigger;
        if (trigger != null) {
            triggerWasEnabled = trigger.isEnabled();
            trigger.addMouseListener(triggerMouseListener);
            trigger.setEnabled(isEnabled() && !disabled && triggerWasEnabled);
            add(trigger, java.awt.BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    /** 返回默认菜单使用的 Swing 弹出菜单，可继续通过 Swing 原生 API 定制。 */
    public JPopupMenu getPopupMenu() {
        return popupMenu;
    }

    public List<DropdownItem> getItems() {
        return items;
    }

    public void setItems(Collection<DropdownItem> items) {
        Objects.requireNonNull(items, "items");
        List<DropdownItem> copy = new ArrayList<>(items.size());
        for (DropdownItem item : items) {
            copy.add(Objects.requireNonNull(item, "item"));
        }
        this.items = List.copyOf(copy);
        rebuildPopupItems();
    }

    public void addItem(DropdownItem item) {
        List<DropdownItem> updated = new ArrayList<>(items);
        updated.add(Objects.requireNonNull(item, "item"));
        setItems(updated);
    }

    /** 用自定义内容替换菜单项列表。 */
    public void setPopupContent(Component content) {
        Objects.requireNonNull(content, "content");
        popupMenu.removeAll();
        popupMenu.add(content);
        installHoverListeners(content);
    }

    public DropdownPlacement getPlacement() {
        return placement;
    }

    public void setPlacement(DropdownPlacement placement) {
        this.placement = Objects.requireNonNull(placement, "placement");
    }

    public Set<DropdownTrigger> getTriggerModes() {
        return Set.copyOf(triggerModes);
    }

    public void setTriggerMode(DropdownTrigger trigger) {
        setTriggerModes(Set.of(Objects.requireNonNull(trigger, "trigger")));
    }

    public void setTriggerModes(Set<DropdownTrigger> triggerModes) {
        Objects.requireNonNull(triggerModes, "triggerModes");
        if (triggerModes.isEmpty()) {
            throw new IllegalArgumentException("At least one trigger mode is required");
        }
        this.triggerModes = EnumSet.copyOf(triggerModes);
        hoverCloseTimer.stop();
    }

    public boolean isAutoAdjustOverflow() {
        return autoAdjustOverflow;
    }

    public void setAutoAdjustOverflow(boolean autoAdjustOverflow) {
        this.autoAdjustOverflow = autoAdjustOverflow;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public void setDisabled(boolean disabled) {
        if (this.disabled == disabled) {
            return;
        }
        this.disabled = disabled;
        if (trigger != null) {
            trigger.setEnabled(isEnabled() && !disabled && triggerWasEnabled);
        }
        if (disabled) {
            hidePopup(DropdownOpenSource.PROGRAMMATIC);
        }
    }

    public boolean isCloseOnItemClick() {
        return closeOnItemClick;
    }

    public void setCloseOnItemClick(boolean closeOnItemClick) {
        this.closeOnItemClick = closeOnItemClick;
    }

    public boolean isOpen() {
        return popupMenu.isVisible();
    }

    public void setOpen(boolean open) {
        if (open) {
            showPopup(DropdownOpenSource.PROGRAMMATIC, null);
        } else {
            hidePopup(DropdownOpenSource.PROGRAMMATIC);
        }
    }

    public void showPopup() {
        showPopup(DropdownOpenSource.PROGRAMMATIC, null);
    }

    public void hidePopup() {
        hidePopup(DropdownOpenSource.PROGRAMMATIC);
    }

    public void setOnSelect(Consumer<DropdownItem> onSelect) {
        this.onSelect = onSelect;
    }

    public void setOnOpenChange(BiConsumer<Boolean, DropdownOpenSource> onOpenChange) {
        this.onOpenChange = onOpenChange;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (trigger != null) {
            trigger.setEnabled(enabled && !disabled && triggerWasEnabled);
        }
        if (!enabled && popupMenu != null) {
            hidePopup(DropdownOpenSource.PROGRAMMATIC);
        }
    }

    private boolean canOpen() {
        return isEnabled() && !disabled && trigger != null && trigger.isShowing();
    }

    private void showPopup(DropdownOpenSource source, Point triggerPoint) {
        if (!canOpen() || popupMenu.isVisible()) {
            return;
        }
        requestedOpenSource = source;
        popupMenu.applyComponentOrientation(getComponentOrientation());
        if (triggerPoint == null) {
            Point location = calculatePopupLocation();
            popupMenu.show(trigger, location.x, location.y);
        } else {
            popupMenu.show(trigger, triggerPoint.x, triggerPoint.y);
        }
    }

    private void hidePopup(DropdownOpenSource source) {
        hoverCloseTimer.stop();
        requestedOpenSource = source;
        if (popupMenu.isVisible()) {
            popupMenu.setVisible(false);
        }
    }

    private void rebuildPopupItems() {
        popupMenu.removeAll();
        appendItems(popupMenu, items);
        popupMenu.revalidate();
        popupMenu.repaint();
    }

    private void appendItems(JComponent parent, List<DropdownItem> entries) {
        for (DropdownItem entry : entries) {
            if (entry.isDivider()) {
                if (parent instanceof JPopupMenu menu) {
                    menu.addSeparator();
                } else if (parent instanceof JMenu menu) {
                    menu.addSeparator();
                }
                continue;
            }

            JMenuItem menuItem;
            if (entry.hasChildren()) {
                JMenu submenu = new JMenu(entry.getLabel());
                submenu.setIcon(entry.getIcon());
                submenu.setEnabled(!entry.isDisabled());
                applyDanger(submenu, entry.isDanger());
                appendItems(submenu.getPopupMenu(), entry.getChildren());
                menuItem = submenu;
            } else {
                JMenuItem item = new JMenuItem(entry.getLabel(), entry.getIcon());
                item.setEnabled(!entry.isDisabled());
                item.putClientProperty("swinglet.dropdown.key", entry.getKey());
                applyDanger(item, entry.isDanger());
                item.addActionListener(event -> selectItem(entry));
                menuItem = item;
            }
            parent.add(menuItem);
            installHoverListeners(menuItem);
        }
    }

    private void applyDanger(JMenuItem item, boolean danger) {
        if (danger) {
            item.setForeground(UIManager.getColor("Actions.Red") != null
                    ? UIManager.getColor("Actions.Red") : new java.awt.Color(0xDC2626));
        }
    }

    private void selectItem(DropdownItem item) {
        try {
            if (onSelect != null) {
                onSelect.accept(item);
            }
            if (item.getOnClick() != null) {
                item.getOnClick().run();
            }
        } finally {
            if (closeOnItemClick) {
                hidePopup(DropdownOpenSource.MENU);
            }
        }
    }

    private void installHoverListeners(Component component) {
        component.addMouseListener(popupHoverListener);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                installHoverListeners(child);
            }
        }
    }

    private void scheduleHoverClose() {
        if (popupMenu.isVisible()) {
            hoverCloseTimer.restart();
        }
    }

    private void closeIfPointerOutside() {
        if (isPointerInsideTriggerOrPopup()) {
            return;
        }
        hidePopup(DropdownOpenSource.TRIGGER);
    }

    private boolean isPointerInsideTriggerOrPopup() {
        PointerInfo pointerInfo = MouseInfo.getPointerInfo();
        if (pointerInfo == null) {
            return false;
        }
        Point point = pointerInfo.getLocation();
        if (trigger != null && trigger.isShowing()
                && screenBounds(trigger).contains(point)) {
            return true;
        }
        if (popupMenu.isShowing() && screenBounds(popupMenu).contains(point)) {
            return true;
        }
        for (javax.swing.MenuElement element : javax.swing.MenuSelectionManager
                .defaultManager().getSelectedPath()) {
            Component component = element.getComponent();
            if (component instanceof JPopupMenu menu && menu.isShowing()
                    && screenBounds(menu).contains(point)) {
                return true;
            }
        }
        return false;
    }

    private Rectangle screenBounds(Component component) {
        Point location = component.getLocationOnScreen();
        return new Rectangle(location.x, location.y, component.getWidth(), component.getHeight());
    }

    private Point calculatePopupLocation() {
        popupMenu.setPopupSize(popupMenu.getPreferredSize());
        Point triggerOrigin = trigger.getLocationOnScreen();
        Rectangle triggerBounds = new Rectangle(triggerOrigin.x, triggerOrigin.y,
                trigger.getWidth(), trigger.getHeight());
        Rectangle usableScreen = usableScreenBounds(trigger);
        DropdownPlacement selected = placement;
        Rectangle popupBounds = boundsFor(selected, triggerBounds, popupMenu.getSize());
        if (autoAdjustOverflow && !usableScreen.contains(popupBounds)) {
            DropdownPlacement opposite = selected.opposite();
            Rectangle oppositeBounds = boundsFor(opposite, triggerBounds, popupMenu.getSize());
            if (usableScreen.contains(oppositeBounds)) {
                selected = opposite;
                popupBounds = oppositeBounds;
            }
        }
        if (autoAdjustOverflow) {
            popupBounds.x = clamp(popupBounds.x, usableScreen.x,
                    usableScreen.x + usableScreen.width - popupBounds.width);
            popupBounds.y = clamp(popupBounds.y, usableScreen.y,
                    usableScreen.y + usableScreen.height - popupBounds.height);
        }
        return new Point(popupBounds.x - triggerOrigin.x, popupBounds.y - triggerOrigin.y);
    }

    private Rectangle boundsFor(DropdownPlacement placement, Rectangle anchor, java.awt.Dimension size) {
        int x;
        int y;
        switch (placement.getSide()) {
            case BOTTOM, TOP -> {
                x = switch (placement.getAlignment()) {
                    case START -> anchor.x;
                    case CENTER -> anchor.x + (anchor.width - size.width) / 2;
                    case END -> anchor.x + anchor.width - size.width;
                };
                y = placement.getSide() == DropdownPlacement.Side.BOTTOM
                        ? anchor.y + anchor.height : anchor.y - size.height;
            }
            case LEFT, RIGHT -> {
                y = switch (placement.getAlignment()) {
                    case START -> anchor.y;
                    case CENTER -> anchor.y + (anchor.height - size.height) / 2;
                    case END -> anchor.y + anchor.height - size.height;
                };
                x = placement.getSide() == DropdownPlacement.Side.RIGHT
                        ? anchor.x + anchor.width : anchor.x - size.width;
            }
            default -> throw new IllegalStateException("Unsupported placement: " + placement);
        }
        return new Rectangle(x, y, size.width, size.height);
    }

    private Rectangle usableScreenBounds(Component component) {
        java.awt.GraphicsConfiguration configuration = component.getGraphicsConfiguration();
        Rectangle bounds = configuration == null
                ? new Rectangle(Toolkit.getDefaultToolkit().getScreenSize())
                : new Rectangle(configuration.getBounds());
        Insets insets = configuration == null ? new Insets(0, 0, 0, 0)
                : Toolkit.getDefaultToolkit().getScreenInsets(configuration);
        bounds.x += insets.left;
        bounds.y += insets.top;
        bounds.width -= insets.left + insets.right;
        bounds.height -= insets.top + insets.bottom;
        return bounds;
    }

    private int clamp(int value, int minimum, int maximum) {
        if (maximum < minimum) {
            return minimum;
        }
        return Math.max(minimum, Math.min(value, maximum));
    }

    private void fireOpenChange(boolean open, DropdownOpenSource source) {
        if (onOpenChange != null) {
            onOpenChange.accept(open, source);
        }
    }
}
