package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 音频进度条：点击跳转、拖动预览、释放时一次性 seek。
 */
final class AudioSeekSlider extends JSlider {

    private static final long STEP_MILLIS = 1_000;
    private static final long PAGE_MILLIS = 15_000;

    private final Consumer<Duration> seekHandler;
    private Duration duration = Duration.ZERO;
    private boolean updating;

    AudioSeekSlider(Consumer<Duration> seekHandler) {
        super(0, 0, 0);
        this.seekHandler = Objects.requireNonNull(seekHandler, "seekHandler");
        setOpaque(false);
        setFocusable(true);
        putClientProperty(FlatClientProperties.STYLE, "trackWidth: 4; trackArc: 999");
        getAccessibleContext().setAccessibleName("播放进度");

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (!isEnabled()) {
                    return;
                }
                requestFocusInWindow();
                setValueFromX(event.getX());
            }
        });

        addChangeListener(event -> {
            if (updating) {
                return;
            }
            if (getValueIsAdjusting()) {
                updatePreview();
            } else {
                commit();
            }
        });

        installKeyBindings();
        setEnabled(false);
    }

    void setDuration(Duration duration) {
        this.duration = duration == null || duration.isNegative() ? Duration.ZERO : duration;
        updating = true;
        try {
            int maximum = (int) Math.min(Integer.MAX_VALUE, this.duration.toMillis());
            setMaximum(maximum);
            setValue(Math.min(getValue(), maximum));
        } finally {
            updating = false;
        }
        setEnabled(this.duration.toMillis() > 0);
        updateAccessibleDescription();
    }

    void setPosition(Duration position) {
        updating = true;
        try {
            Duration clamped = AudioTime.clamp(position, duration);
            setValue((int) Math.min(Integer.MAX_VALUE, clamped.toMillis()));
        } finally {
            updating = false;
        }
        updateAccessibleDescription();
    }

    Duration getPosition() {
        return Duration.ofMillis(getValue());
    }

    private void setValueFromX(int x) {
        int available = getWidth() - getInsets().left - getInsets().right;
        if (available <= 0 || getMaximum() <= getMinimum()) {
            return;
        }
        double ratio = Math.max(0, Math.min(1, (x - getInsets().left) / (double) available));
        int value = getMinimum() + (int) Math.round((getMaximum() - getMinimum()) * ratio);
        setValue(value);
    }

    private void commit() {
        Duration position = getPosition();
        updatePreview();
        seekHandler.accept(position);
    }

    private void updatePreview() {
        String text = AudioTime.format(getPosition()) + " / " + AudioTime.format(duration);
        setToolTipText(text);
        updateAccessibleDescription();
    }

    private void updateAccessibleDescription() {
        getAccessibleContext().setAccessibleDescription(
                "已播放 " + AudioTime.format(getPosition())
                        + "，共 " + AudioTime.format(duration));
    }

    private void installKeyBindings() {
        bind(KeyEvent.VK_LEFT, 0, "seekBack", -STEP_MILLIS);
        bind(KeyEvent.VK_RIGHT, 0, "seekForward", STEP_MILLIS);
        bind(KeyEvent.VK_UP, 0, "seekBack", -STEP_MILLIS);
        bind(KeyEvent.VK_DOWN, 0, "seekForward", STEP_MILLIS);
        bind(KeyEvent.VK_PAGE_UP, 0, "seekPageBack", -PAGE_MILLIS);
        bind(KeyEvent.VK_PAGE_DOWN, 0, "seekPageForward", PAGE_MILLIS);
        bind(KeyEvent.VK_HOME, 0, "seekHome", 0);
        bind(KeyEvent.VK_END, 0, "seekEnd", 0);

        InputMap inputMap = getInputMap(WHEN_FOCUSED);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, InputEvent.SHIFT_DOWN_MASK),
                "seekPageBack");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, InputEvent.SHIFT_DOWN_MASK),
                "seekPageForward");
        actionMap.put("seekPageBack", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                seekBy(-PAGE_MILLIS);
            }
        });
        actionMap.put("seekPageForward", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                seekBy(PAGE_MILLIS);
            }
        });
    }

    private void bind(int keyCode, int modifiers, String name, long deltaMillis) {
        InputMap inputMap = getInputMap(WHEN_FOCUSED);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(keyCode, modifiers), name);
        actionMap.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (name.equals("seekHome")) {
                    setValue(getMinimum());
                } else if (name.equals("seekEnd")) {
                    setValue(getMaximum());
                } else {
                    seekBy(deltaMillis);
                }
            }
        });
    }

    private void seekBy(long deltaMillis) {
        if (!isEnabled()) {
            return;
        }
        long target = getValue() + deltaMillis;
        target = Math.max(getMinimum(), Math.min(getMaximum(), target));
        setValue((int) target);
    }
}
