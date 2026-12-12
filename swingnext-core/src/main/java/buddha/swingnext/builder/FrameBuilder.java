package buddha.swingnext.builder;

import buddha.swingnext.util.Edt;

import javax.swing.JFrame;
import javax.swing.JMenuBar;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JFrame} 的链式 Builder。
 *
 * <pre>{@code
 * SwingNext.frame("SwingNext Demo")
 *         .size(1000, 700)
 *         .center()
 *         .content(root)
 *         .show();
 * }</pre>
 */
public final class FrameBuilder extends AbstractBuilder<JFrame, FrameBuilder> {

    private final String title;
    private Dimension size;
    private Dimension minimumSize;
    private boolean pack;
    private boolean center;
    private Container content;
    private JMenuBar menuBar;
    private Image iconImage;
    private Boolean resizable;
    private int defaultCloseOperation = JFrame.EXIT_ON_CLOSE;
    private final List<Consumer<WindowEvent>> closeHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.frame(...)} 创建。
     *
     * @param title 窗口标题
     */
    public FrameBuilder(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    public FrameBuilder size(int width, int height) {
        this.size = new Dimension(width, height);
        return this;
    }

    public FrameBuilder minimumSize(int width, int height) {
        this.minimumSize = new Dimension(width, height);
        return this;
    }

    /**
     * 按内容首选尺寸调整窗口大小，与 {@link #size(int, int)} 二选一。
     *
     * @return {@code this}
     */
    public FrameBuilder pack() {
        this.pack = true;
        return this;
    }

    public FrameBuilder center() {
        this.center = true;
        return this;
    }

    /**
     * 设置窗口内容。必须是 {@link Container}（如 JPanel、JScrollPane）。
     *
     * @param content 内容容器
     * @return {@code this}
     */
    public FrameBuilder content(Container content) {
        this.content = content;
        return this;
    }

    public FrameBuilder menuBar(JMenuBar menuBar) {
        this.menuBar = menuBar;
        return this;
    }

    public FrameBuilder icon(Image iconImage) {
        this.iconImage = iconImage;
        return this;
    }

    public FrameBuilder resizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    public FrameBuilder defaultCloseOperation(int operation) {
        this.defaultCloseOperation = operation;
        return this;
    }

    /**
     * 添加窗口关闭时的处理逻辑。
     *
     * @param handler 处理逻辑
     * @return {@code this}
     */
    public FrameBuilder onClose(Consumer<WindowEvent> handler) {
        closeHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JFrame create() {
        return new JFrame(title);
    }

    @Override
    protected void apply(JFrame frame) {
        if (content != null) {
            frame.setContentPane(content);
        }
        if (menuBar != null) {
            frame.setJMenuBar(menuBar);
        }
        if (minimumSize != null) {
            frame.setMinimumSize(minimumSize);
        }
        if (resizable != null) {
            frame.setResizable(resizable);
        }
        if (iconImage != null) {
            frame.setIconImage(iconImage);
        }
        frame.setDefaultCloseOperation(defaultCloseOperation);

        if (pack) {
            frame.pack();
        } else if (size != null) {
            frame.setSize(size);
        }

        if (!closeHandlers.isEmpty()) {
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                    for (Consumer<WindowEvent> handler : closeHandlers) {
                        handler.accept(event);
                    }
                }
            });
        }

        if (center) {
            frame.setLocationRelativeTo(null);
        }
    }

    /**
     * 构建窗口并在 EDT 上显示。
     *
     * @return 已经显示的窗口
     */
    public JFrame show() {
        return Edt.call(() -> {
            JFrame frame = build();
            frame.setVisible(true);
            return frame;
        });
    }
}
