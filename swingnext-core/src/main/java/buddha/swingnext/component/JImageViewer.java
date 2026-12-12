package buddha.swingnext.component;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 自研图片查看器。
 *
 * <p>支持打开/缩放/适应窗口/拖动/旋转/目录导航/缩略图/全屏/幻灯片/拖放。</p>
 *
 * <p>通常通过 {@code SwingNext.imageViewer()} 创建。</p>
 */
public final class JImageViewer extends JEventPanel {

    private final ImageCanvas canvas;
    private final JToolBar toolbar;
    private final JPanel statusBar;
    private final JPanel southPanel;
    private JLabel fileLabel;
    private JLabel infoLabel;
    private JLabel zoomLabel;
    private JButton previousButton;
    private JButton nextButton;
    private JButton slideshowButton;
    private JButton fullscreenButton;
    private JButton thumbnailsButton;
    private final ThumbnailStrip thumbnailStrip;

    private JFileChooser chooser;
    private SwingWorker<BufferedImage, Void> loader;
    private File currentFile;
    private List<File> directoryFiles = List.of();
    private int currentIndex = -1;
    private boolean fitOnOpen = true;
    private boolean thumbnailsVisible;
    private boolean slideshow;
    private Timer slideshowTimer;
    private int slideshowInterval = 3000;
    private boolean fullScreen;

    public JImageViewer() {
        super(new BorderLayout());
        setFocusable(true);

        canvas = new ImageCanvas();
        canvas.addPropertyChangeListener(event -> {
            if ("view".equals(event.getPropertyName())
                    || "image".equals(event.getPropertyName())) {
                updateStatus();
            }
        });
        canvas.setFileDropHandler(this::open);

        toolbar = createToolbar();
        statusBar = createStatusBar();
        thumbnailStrip = new ThumbnailStrip(this::open);
        thumbnailStrip.setVisible(false);

        southPanel = new JPanel(new BorderLayout());
        southPanel.add(thumbnailStrip, BorderLayout.NORTH);
        southPanel.add(statusBar, BorderLayout.SOUTH);

        add(toolbar, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        installKeyboardActions();
        updateStatus();
        updateNavigationState();
        setPreferredSize(new Dimension(800, 600));
    }

    // ------------------------------------------------------------------
    // 打开 / 关闭
    // ------------------------------------------------------------------

    /**
     * 打开图片文件。加载是异步的，不会阻塞 EDT。
     *
     * @param file 图片文件
     */
    public void open(File file) {
        if (file == null) {
            return;
        }
        file = file.getAbsoluteFile();
        if (!file.isFile()) {
            showError("文件不存在：" + file);
            return;
        }
        if (!ImageFileFilter.isImage(file)) {
            showError("不支持的图片格式：" + file.getName());
            return;
        }

        currentFile = file;
        refreshDirectory(file);
        if (thumbnailsVisible) {
            thumbnailStrip.setFiles(directoryFiles, file);
        }
        updateNavigationState();
        loadFile(file);
    }

    /**
     * 直接打开内存中的图片。
     *
     * @param image 图片
     */
    public void open(Image image) {
        if (image == null) {
            close();
            return;
        }
        BufferedImage buffered = toBufferedImage(image);
        currentFile = null;
        directoryFiles = List.of();
        currentIndex = -1;
        thumbnailStrip.setFiles(List.of(), null);
        canvas.setImage(buffered);
        if (fitOnOpen) {
            canvas.fitToWindow();
        } else {
            canvas.actualSize();
        }
        canvas.clearMessage();
        updateStatus();
        updateNavigationState();
    }

    /**
     * 关闭当前图片。
     */
    public void close() {
        if (loader != null) {
            loader.cancel(true);
            loader = null;
        }
        stopSlideshow();
        canvas.setImage(null);
        currentFile = null;
        directoryFiles = List.of();
        currentIndex = -1;
        thumbnailStrip.setFiles(List.of(), null);
        updateStatus();
        updateNavigationState();
    }

    // ------------------------------------------------------------------
    // 视图操作
    // ------------------------------------------------------------------

    public void zoomIn() {
        canvas.zoomIn();
    }

    public void zoomOut() {
        canvas.zoomOut();
    }

    public void setZoom(double zoom) {
        canvas.setZoom(zoom);
    }

    public void fitToWindow() {
        canvas.fitToWindow();
    }

    public void actualSize() {
        canvas.actualSize();
    }

    public void rotateLeft() {
        canvas.rotateLeft();
    }

    public void rotateRight() {
        canvas.rotateRight();
    }

    public void resetView() {
        canvas.resetView();
    }

    public void previous() {
        if (directoryFiles.size() < 2 || currentIndex < 0) {
            return;
        }
        int index = (currentIndex - 1 + directoryFiles.size()) % directoryFiles.size();
        open(directoryFiles.get(index));
    }

    public void next() {
        if (directoryFiles.size() < 2 || currentIndex < 0) {
            return;
        }
        int index = (currentIndex + 1) % directoryFiles.size();
        open(directoryFiles.get(index));
    }

    public BufferedImage getImage() {
        return canvas.getImage();
    }

    public File getFile() {
        return currentFile;
    }

    public double getZoom() {
        return canvas.getZoom();
    }

    public int getRotation() {
        return canvas.getRotation();
    }

    public boolean isFitMode() {
        return canvas.isFitMode();
    }

    public void setCanvasBackground(Color color) {
        canvas.setCanvasBackground(color);
    }

    public void setCheckerboard(boolean checkerboard) {
        canvas.setCheckerboard(checkerboard);
    }

    public void setFitOnOpen(boolean fitOnOpen) {
        this.fitOnOpen = fitOnOpen;
    }

    public void setSlideshowInterval(int millis) {
        if (millis <= 0) {
            throw new IllegalArgumentException("slideshowInterval must be positive");
        }
        this.slideshowInterval = millis;
    }

    public void setDragAndDropEnabled(boolean enabled) {
        canvas.setFileDropHandler(enabled ? this::open : null);
    }

    public void setToolbarVisible(boolean visible) {
        toolbar.setVisible(visible);
        revalidate();
        repaint();
    }

    public void setStatusBarVisible(boolean visible) {
        statusBar.setVisible(visible);
        southPanel.revalidate();
        revalidate();
        repaint();
    }

    public void setThumbnailsVisible(boolean visible) {
        thumbnailsVisible = visible;
        thumbnailStrip.setVisible(visible);
        if (visible) {
            thumbnailStrip.setFiles(directoryFiles, currentFile);
        }
        thumbnailsButton.setText(visible ? "隐藏缩略图" : "缩略图");
        southPanel.revalidate();
        revalidate();
        repaint();
    }

    public boolean isSlideshowRunning() {
        return slideshow;
    }

    public boolean isFullScreen() {
        return fullScreen;
    }

    // ------------------------------------------------------------------
    // 工具栏 / 状态栏
    // ------------------------------------------------------------------

    private JToolBar createToolbar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setBorder(new EmptyBorder(4, 4, 4, 4));

        bar.add(toolbarButton("打开", "打开图片 (Ctrl+O)", event -> showOpenDialog()));
        previousButton = toolbarButton("‹", "上一张 (←)", event -> previous());
        nextButton = toolbarButton("›", "下一张 (→)", event -> next());
        bar.add(previousButton);
        bar.add(nextButton);
        bar.addSeparator();
        bar.add(toolbarButton("−", "缩小 (-)", event -> zoomOut()));
        bar.add(toolbarButton("+", "放大 (+)", event -> zoomIn()));
        bar.add(toolbarButton("适应", "适应窗口 (F)", event -> fitToWindow()));
        bar.add(toolbarButton("1:1", "实际大小 (0)", event -> actualSize()));
        bar.addSeparator();
        bar.add(toolbarButton("↺", "左旋 90°", event -> rotateLeft()));
        bar.add(toolbarButton("↻", "右旋 90°", event -> rotateRight()));
        bar.addSeparator();

        fullscreenButton = toolbarButton("全屏", "全屏 (F11)", event -> toggleFullScreen());
        slideshowButton = toolbarButton("幻灯片", "播放/暂停幻灯片 (F5)", event -> toggleSlideshow());
        thumbnailsButton = toolbarButton("缩略图", "显示/隐藏缩略图", event -> setThumbnailsVisible(!thumbnailsVisible));
        bar.add(fullscreenButton);
        bar.add(slideshowButton);
        bar.add(thumbnailsButton);
        return bar;
    }

    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBorder(new EmptyBorder(4, 8, 4, 8));
        fileLabel = new JLabel("未打开图片");
        infoLabel = new JLabel("");
        zoomLabel = new JLabel("");
        panel.add(fileLabel, BorderLayout.WEST);
        panel.add(infoLabel, BorderLayout.CENTER);
        panel.add(zoomLabel, BorderLayout.EAST);
        return panel;
    }

    private JButton toolbarButton(String text, String tooltip, Consumer<ActionEvent> handler) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setFocusable(false);
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        button.addActionListener(handler::accept);
        return button;
    }

    // ------------------------------------------------------------------
    // 文件 / 目录
    // ------------------------------------------------------------------

    private void loadFile(File file) {
        if (loader != null) {
            loader.cancel(true);
        }
        canvas.showMessage("正在加载…");
        loader = ImageLoader.load(file,
                image -> {
                    if (!file.equals(currentFile)) {
                        return;
                    }
                    canvas.setImage(image);
                    if (fitOnOpen) {
                        canvas.fitToWindow();
                    } else {
                        canvas.actualSize();
                    }
                    canvas.clearMessage();
                    updateStatus();
                },
                error -> {
                    if (!file.equals(currentFile)) {
                        return;
                    }
                    canvas.showMessage("无法打开图片：" + error.getMessage());
                    updateStatus();
                });
    }

    private void refreshDirectory(File file) {
        File parent = file.getAbsoluteFile().getParentFile();
        List<File> files = new ArrayList<>();
        if (parent != null) {
            File[] children = parent.listFiles(ImageFileFilter::isImage);
            if (children != null) {
                Collections.addAll(files, children);
            }
        }
        files.sort(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        if (!files.contains(file)) {
            files.add(file);
            files.sort(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        }
        directoryFiles = List.copyOf(files);
        currentIndex = files.indexOf(file);
    }

    /**
     * 弹出文件选择器打开图片。
     */
    public void showOpenDialog() {
        if (chooser == null) {
            chooser = new JFileChooser();
            chooser.setDialogTitle("打开图片");
            chooser.setFileFilter(ImageFileFilter.create());
            chooser.setAcceptAllFileFilterUsed(true);
        }
        if (currentFile != null) {
            chooser.setCurrentDirectory(currentFile.getAbsoluteFile().getParentFile());
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            open(chooser.getSelectedFile());
        }
    }

    private void showError(String message) {
        canvas.showMessage(message);
        updateStatus();
    }

    private static BufferedImage toBufferedImage(Image image) {
        if (image instanceof BufferedImage buffered) {
            return buffered;
        }
        int width = image.getWidth(null);
        int height = image.getHeight(null);
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("图片尺寸无效");
        }
        BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = buffered.createGraphics();
        try {
            graphics.drawImage(image, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return buffered;
    }

    // ------------------------------------------------------------------
    // 状态 / 快捷键 / 全屏 / 幻灯片
    // ------------------------------------------------------------------

    private void updateStatus() {
        BufferedImage image = canvas.getImage();
        if (image == null) {
            fileLabel.setText(currentFile == null ? "未打开图片" : currentFile.getName());
            fileLabel.setToolTipText(currentFile == null ? null : currentFile.getAbsolutePath());
            infoLabel.setText("");
            zoomLabel.setText("");
            updateNavigationState();
            return;
        }
        fileLabel.setText(currentFile == null ? "内存图片" : currentFile.getName());
        fileLabel.setToolTipText(currentFile == null ? null : currentFile.getAbsolutePath());
        int rotation = canvas.getRotation();
        infoLabel.setText(image.getWidth() + " × " + image.getHeight()
                + (rotation == 0 ? "" : "   旋转 " + rotation + "°"));
        zoomLabel.setText(Math.round(canvas.getZoom() * 100) + "%"
                + (canvas.isFitMode() ? " · 适应" : ""));
        updateNavigationState();
    }

    private void updateNavigationState() {
        boolean canNavigate = directoryFiles.size() > 1;
        previousButton.setEnabled(canNavigate);
        nextButton.setEnabled(canNavigate);
        slideshowButton.setEnabled(canNavigate || slideshow);
    }

    private void installKeyboardActions() {
        InputMap inputMap = getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap actionMap = getActionMap();

        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK),
                "open", event -> showOpenDialog());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, 0),
                "zoomIn", event -> zoomIn());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0),
                "zoomInNumpad", event -> zoomIn());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, 0),
                "zoomOut", event -> zoomOut());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0),
                "zoomOutNumpad", event -> zoomOut());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_0, 0),
                "actualSize", event -> actualSize());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_F, 0),
                "fit", event -> fitToWindow());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_R, 0),
                "rotateRight", event -> rotateRight());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.SHIFT_DOWN_MASK),
                "rotateLeft", event -> rotateLeft());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0),
                "previous", event -> previous());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0),
                "next", event -> next());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0),
                "fullscreen", event -> toggleFullScreen());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
                "slideshow", event -> toggleSlideshow());
        bind(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                "escape", event -> {
                    if (fullScreen) {
                        toggleFullScreen();
                    } else if (slideshow) {
                        stopSlideshow();
                    }
                });
    }

    private static void bind(InputMap inputMap, ActionMap actionMap, KeyStroke keyStroke,
                             String name, Consumer<ActionEvent> handler) {
        inputMap.put(keyStroke, name);
        actionMap.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                handler.accept(event);
            }
        });
    }

    /**
     * 切换全屏。需要在 {@link Frame} 中使用。
     */
    public void toggleFullScreen() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (!(window instanceof Frame frame)) {
            showError("当前不在可全屏的窗口中");
            return;
        }
        GraphicsDevice device = frame.getGraphicsConfiguration().getDevice();
        if (!device.isFullScreenSupported()) {
            showError("当前显示设备不支持全屏");
            return;
        }
        if (device.getFullScreenWindow() == frame) {
            device.setFullScreenWindow(null);
            fullScreen = false;
            fullscreenButton.setText("全屏");
        } else {
            device.setFullScreenWindow(frame);
            fullScreen = true;
            fullscreenButton.setText("退出全屏");
        }
        canvas.requestFocusInWindow();
    }

    /**
     * 切换幻灯片播放状态。
     */
    public void toggleSlideshow() {
        if (slideshow) {
            stopSlideshow();
        } else {
            startSlideshow();
        }
    }

    /**
     * 开始幻灯片播放。当前目录至少需要两张图片。
     */
    public void startSlideshow() {
        if (directoryFiles.size() < 2) {
            showError("当前目录没有可切换的图片");
            return;
        }
        slideshow = true;
        slideshowTimer = new Timer(slideshowInterval, event -> next());
        slideshowTimer.setRepeats(true);
        slideshowTimer.start();
        slideshowButton.setText("暂停");
        updateNavigationState();
    }

    /**
     * 停止幻灯片播放。
     */
    public void stopSlideshow() {
        slideshow = false;
        if (slideshowTimer != null) {
            slideshowTimer.stop();
            slideshowTimer = null;
        }
        if (slideshowButton != null) {
            slideshowButton.setText("幻灯片");
        }
        updateNavigationState();
    }

    @Override
    protected void onDispose() {
        stopSlideshow();
        if (loader != null) {
            loader.cancel(true);
            loader = null;
        }
        thumbnailStrip.dispose();
        super.onDispose();
    }
}
