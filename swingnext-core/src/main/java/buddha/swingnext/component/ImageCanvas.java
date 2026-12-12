package buddha.swingnext.component;

import javax.swing.JComponent;
import javax.swing.TransferHandler;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;

/**
 * 自绘图片画布：只负责绘制和鼠标交互，不处理文件、工具栏、状态栏。
 */
final class ImageCanvas extends JComponent {

    private static final Color DEFAULT_BACKGROUND = new Color(0x1F2937);
    private static final Color CHECKER_DARK = new Color(0x27303D);
    private static final Color CHECKER_LIGHT = new Color(0x323B49);
    private static final int CHECKER_SIZE = 16;

    private ImageTransform transform = new ImageTransform(0, 0);
    private BufferedImage image;
    private Color canvasBackground = DEFAULT_BACKGROUND;
    private boolean checkerboard = true;
    private String emptyText = "拖入图片，或点击「打开」";
    private String message;
    private Consumer<File> fileDropHandler;
    private Point dragStart;
    private int lastViewWidth = -1;
    private int lastViewHeight = -1;

    ImageCanvas() {
        setOpaque(true);
        setFocusable(true);
        setBackground(DEFAULT_BACKGROUND);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                dragStart = event.getPoint();
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                dragStart = null;
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && image != null) {
                    fitToWindow();
                }
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent event) {
                if (dragStart == null || image == null) {
                    return;
                }
                double dx = event.getX() - dragStart.x;
                double dy = event.getY() - dragStart.y;
                transform.panBy(dx, dy);
                dragStart = event.getPoint();
                fireViewChanged();
                repaint();
            }
        });
        addMouseWheelListener(this::handleWheel);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                transform.setViewSize(getWidth(), getHeight());
                fireViewChanged();
                repaint();
            }
        });
        setTransferHandler(new FileTransferHandler());
    }

    void setImage(BufferedImage image) {
        BufferedImage old = this.image;
        this.image = image;
        this.message = null;
        if (image == null) {
            transform = new ImageTransform(0, 0);
        } else {
            transform = new ImageTransform(image.getWidth(), image.getHeight());
            transform.setViewSize(getWidth(), getHeight());
            transform.fit();
        }
        firePropertyChange("image", old, image);
        fireViewChanged();
        repaint();
    }

    BufferedImage getImage() {
        return image;
    }

    void fitToWindow() {
        syncViewSize();
        transform.fit();
        fireViewChanged();
        repaint();
    }

    void actualSize() {
        syncViewSize();
        transform.actualSize();
        fireViewChanged();
        repaint();
    }

    void zoomIn() {
        syncViewSize();
        transform.zoomIn();
        fireViewChanged();
        repaint();
    }

    void zoomOut() {
        syncViewSize();
        transform.zoomOut();
        fireViewChanged();
        repaint();
    }

    void setZoom(double zoom) {
        syncViewSize();
        transform.setZoom(zoom);
        fireViewChanged();
        repaint();
    }

    double getZoom() {
        return transform.getZoom();
    }

    int getRotation() {
        return transform.getRotation();
    }

    boolean isFitMode() {
        return transform.isFitMode();
    }

    void rotateLeft() {
        syncViewSize();
        transform.rotate(-90);
        fireViewChanged();
        repaint();
    }

    void rotateRight() {
        syncViewSize();
        transform.rotate(90);
        fireViewChanged();
        repaint();
    }

    void resetView() {
        syncViewSize();
        transform.reset();
        fireViewChanged();
        repaint();
    }

    void setCanvasBackground(Color color) {
        this.canvasBackground = color == null ? DEFAULT_BACKGROUND : color;
        setBackground(this.canvasBackground);
        repaint();
    }

    void setCheckerboard(boolean checkerboard) {
        this.checkerboard = checkerboard;
        repaint();
    }

    void setEmptyText(String emptyText) {
        this.emptyText = emptyText;
        repaint();
    }

    void showMessage(String message) {
        this.message = message;
        repaint();
    }

    void clearMessage() {
        this.message = null;
        repaint();
    }

    void setFileDropHandler(Consumer<File> handler) {
        this.fileDropHandler = handler;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setColor(canvasBackground);
            g.fillRect(0, 0, getWidth(), getHeight());

            if (syncViewSize()) {
                fireViewChanged();
            }

            if (image == null) {
                paintEmptyState(g);
                if (message != null) {
                    paintMessage(g);
                }
                return;
            }

            AffineTransform transform = this.transform.createTransform();
            if (checkerboard && image.getColorModel().hasAlpha()) {
                Shape shape = transform.createTransformedShape(
                        new Rectangle2D.Double(0, 0, image.getWidth(), image.getHeight()));
                Shape oldClip = g.getClip();
                g.clip(shape);
                paintCheckerboard(g);
                g.setClip(oldClip);
            }

            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    this.transform.getZoom() < 1
                            ? RenderingHints.VALUE_INTERPOLATION_BICUBIC
                            : RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(image, transform, null);

            if (message != null) {
                paintMessage(g);
            }
        } finally {
            g.dispose();
        }
    }

    private void handleWheel(MouseWheelEvent event) {
        if (image == null) {
            return;
        }
        double factor = Math.pow(1.15, -event.getPreciseWheelRotation());
        transform.zoomAt(factor, event.getX(), event.getY());
        fireViewChanged();
        repaint();
        event.consume();
    }

    private boolean syncViewSize() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return false;
        }
        if (getWidth() == lastViewWidth && getHeight() == lastViewHeight) {
            return false;
        }
        lastViewWidth = getWidth();
        lastViewHeight = getHeight();
        transform.setViewSize(lastViewWidth, lastViewHeight);
        return true;
    }

    private void fireViewChanged() {
        firePropertyChange("view", null, transform.getZoom());
    }

    private void paintEmptyState(Graphics2D g) {
        g.setColor(new Color(0x9CA3AF));
        g.setFont(getFont());
        String text = emptyText == null ? "" : emptyText;
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, Math.max(0, (getWidth() - textWidth) / 2),
                Math.max(g.getFontMetrics().getAscent(), getHeight() / 2));
    }

    private void paintCheckerboard(Graphics2D g) {
        for (int y = 0; y < getHeight(); y += CHECKER_SIZE) {
            for (int x = 0; x < getWidth(); x += CHECKER_SIZE) {
                boolean light = ((x / CHECKER_SIZE) + (y / CHECKER_SIZE)) % 2 == 0;
                g.setColor(light ? CHECKER_LIGHT : CHECKER_DARK);
                g.fillRect(x, y, CHECKER_SIZE, CHECKER_SIZE);
            }
        }
    }

    private void paintMessage(Graphics2D g) {
        int width = getWidth();
        int height = getHeight();
        g.setFont(getFont());
        int textWidth = g.getFontMetrics().stringWidth(message);
        int x = Math.max(8, (width - textWidth) / 2);
        int y = height - 24;
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(x - 8, y - 16, textWidth + 16, 24, 8, 8);
        g.setColor(Color.WHITE);
        g.drawString(message, x, y);
    }

    private final class FileTransferHandler extends TransferHandler {
        @Override
        public boolean canImport(TransferSupport support) {
            return fileDropHandler != null
                    && support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }
            try {
                List<File> files = (List<File>) support.getTransferable()
                        .getTransferData(DataFlavor.javaFileListFlavor);
                if (!files.isEmpty()) {
                    fileDropHandler.accept(files.get(0));
                    return true;
                }
            } catch (Exception ignored) {
                // 交给调用方的错误提示
            }
            return false;
        }
    }
}
