package buddha.swingnext.builder;

import buddha.swingnext.component.DrawerPlacement;
import buddha.swingnext.component.JDrawer;

import javax.swing.JComponent;
import java.awt.Component;
import java.awt.Window;
import java.util.Objects;

/**
 * {@link JDrawer} 的链式 Builder。
 *
 * <pre>{@code
 * JDrawer drawer = SwingNext.drawer()
 *         .title("订单详情")
 *         .placement(DrawerPlacement.RIGHT)
 *         .size(380)
 *         .content(detailPanel)
 *         .footer(actions)
 *         .build();
 *
 * drawer.open(frame);
 * }</pre>
 */
public final class DrawerBuilder {

    private final JComponent content;
    private String title;
    private String description;
    private DrawerPlacement placement = DrawerPlacement.RIGHT;
    private int size = 380;
    private JComponent footer;
    private boolean closeOnMaskClick = true;
    private boolean closeOnEscape = true;
    private boolean animated = true;
    private Runnable onOpen;
    private Runnable onClose;

    /**
     * 通常通过 {@code SwingNext.drawer()} 创建。
     *
     * @param content 抽屉内容
     */
    public DrawerBuilder(JComponent content) {
        this.content = Objects.requireNonNull(content, "content");
    }

    public DrawerBuilder title(String title) {
        this.title = title;
        return this;
    }

    public DrawerBuilder description(String description) {
        this.description = description;
        return this;
    }

    public DrawerBuilder placement(DrawerPlacement placement) {
        this.placement = Objects.requireNonNull(placement, "placement");
        return this;
    }

    public DrawerBuilder size(int size) {
        if (size < 200) {
            throw new IllegalArgumentException("size must be at least 200");
        }
        this.size = size;
        return this;
    }

    public DrawerBuilder footer(JComponent footer) {
        this.footer = footer;
        return this;
    }

    public DrawerBuilder closeOnMaskClick(boolean closeOnMaskClick) {
        this.closeOnMaskClick = closeOnMaskClick;
        return this;
    }

    public DrawerBuilder closeOnEscape(boolean closeOnEscape) {
        this.closeOnEscape = closeOnEscape;
        return this;
    }

    public DrawerBuilder animated(boolean animated) {
        this.animated = animated;
        return this;
    }

    public DrawerBuilder onOpen(Runnable onOpen) {
        this.onOpen = onOpen;
        return this;
    }

    public DrawerBuilder onClose(Runnable onClose) {
        this.onClose = onClose;
        return this;
    }

    public JDrawer build() {
        JDrawer drawer = new JDrawer();
        drawer.setTitle(title);
        drawer.setDescription(description);
        drawer.setPlacement(placement);
        drawer.setDrawerSize(size);
        drawer.setContent(content);
        drawer.setFooter(footer);
        drawer.setCloseOnMaskClick(closeOnMaskClick);
        drawer.setCloseOnEscape(closeOnEscape);
        drawer.setAnimated(animated);
        drawer.setOnOpen(onOpen);
        drawer.setOnClose(onClose);
        return drawer;
    }

    public JDrawer open(Window owner) {
        return build().open(owner);
    }

    public JDrawer open(Component owner) {
        return build().open(owner);
    }
}
