package buddha.swinglet.icon;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;

/**
 * 只向调用方暴露 {@link Icon} 契约的绘制适配器。
 */
final class SvgIconAdapter implements Icon {

    private final FlatSVGIcon delegate;

    SvgIconAdapter(FlatSVGIcon delegate) {
        this.delegate = delegate;
    }

    @Override
    public int getIconWidth() {
        return delegate.getIconWidth();
    }

    @Override
    public int getIconHeight() {
        return delegate.getIconHeight();
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        if (!isAvailable()) {
            return;
        }
        delegate.paintIcon(c, g, x, y);
    }

    private boolean isAvailable() {
        try {
            return delegate.hasFound();
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
