package buddha.swingnext.builder;

import org.jdesktop.swingx.JXBusyLabel;

import java.awt.Dimension;

/**
 * SwingX {@link JXBusyLabel} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xBusyLabel()} 创建。</p>
 */
public final class JXBusyLabelBuilder extends ComponentBuilder<JXBusyLabel, JXBusyLabelBuilder> {

    private boolean busy = true;
    private int delay = -1;
    private Integer size;

    public JXBusyLabelBuilder() {
    }

    public JXBusyLabelBuilder busy(boolean busy) {
        this.busy = busy;
        return this;
    }

    public JXBusyLabelBuilder delay(int delay) {
        this.delay = delay;
        return this;
    }

    public JXBusyLabelBuilder size(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("size must be positive");
        }
        this.size = size;
        return this;
    }

    @Override
    protected JXBusyLabel create() {
        return size == null ? new JXBusyLabel() : new JXBusyLabel(new Dimension(size, size));
    }

    @Override
    protected void apply(JXBusyLabel label) {
        super.apply(label);
        if (delay >= 0) {
            label.setDelay(delay);
        }
        label.setBusy(busy);
    }
}
