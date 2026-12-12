package buddha.swingnext.component;

import java.awt.geom.AffineTransform;
import java.awt.geom.NoninvertibleTransformException;
import java.awt.geom.Point2D;

/**
 * 图片查看器的视图变换：缩放、旋转、平移、适应窗口。
 *
 * <p>刻意做成不依赖 Swing 的纯计算类，方便单测。</p>
 */
final class ImageTransform {

    static final double MIN_ZOOM = 0.05;
    static final double MAX_ZOOM = 8.0;
    private static final double FIT_PADDING = 24.0;

    private int imageWidth;
    private int imageHeight;
    private int viewWidth;
    private int viewHeight;
    private double zoom = 1.0;
    private int rotation;
    private double panX;
    private double panY;
    private boolean fitMode = true;
    private boolean allowUpscale;

    ImageTransform(int imageWidth, int imageHeight) {
        this.imageWidth = Math.max(0, imageWidth);
        this.imageHeight = Math.max(0, imageHeight);
    }

    void setImageSize(int width, int height) {
        imageWidth = Math.max(0, width);
        imageHeight = Math.max(0, height);
        rotation = 0;
        zoom = 1.0;
        panX = 0;
        panY = 0;
        fitMode = true;
        fit();
    }

    void setViewSize(int width, int height) {
        viewWidth = Math.max(0, width);
        viewHeight = Math.max(0, height);
        if (fitMode) {
            fit();
        } else {
            clampPan();
        }
    }

    void setAllowUpscale(boolean allowUpscale) {
        this.allowUpscale = allowUpscale;
        if (fitMode) {
            fit();
        }
    }

    void fit() {
        fitMode = true;
        if (imageWidth <= 0 || imageHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) {
            zoom = 1.0;
            panX = 0;
            panY = 0;
            return;
        }
        double availableWidth = Math.max(1.0, viewWidth - 2 * FIT_PADDING);
        double availableHeight = Math.max(1.0, viewHeight - 2 * FIT_PADDING);
        double rotatedWidth = rotatedWidth();
        double rotatedHeight = rotatedHeight();
        double target = Math.min(availableWidth / rotatedWidth, availableHeight / rotatedHeight);
        if (!allowUpscale) {
            target = Math.min(target, 1.0);
        }
        zoom = clampZoom(target);
        panX = 0;
        panY = 0;
    }

    void actualSize() {
        if (imageWidth <= 0) {
            return;
        }
        zoom = 1.0;
        fitMode = false;
        panX = 0;
        panY = 0;
        clampPan();
    }

    void zoomIn() {
        zoomAt(1.25, viewWidth / 2.0, viewHeight / 2.0);
    }

    void zoomOut() {
        zoomAt(1 / 1.25, viewWidth / 2.0, viewHeight / 2.0);
    }

    void setZoom(double value) {
        if (imageWidth <= 0) {
            return;
        }
        double target = clampZoom(value);
        if (Math.abs(target - zoom) < 1e-9) {
            return;
        }
        zoom = target;
        fitMode = false;
        clampPan();
    }

    void zoomAt(double factor, double viewX, double viewY) {
        if (imageWidth <= 0) {
            return;
        }
        double target = clampZoom(zoom * factor);
        if (Math.abs(target - zoom) < 1e-9) {
            return;
        }
        Point2D imagePoint = viewToImage(viewX, viewY);
        zoom = target;
        fitMode = false;
        Point2D newViewPoint = imageToView(imagePoint.getX(), imagePoint.getY());
        panX += viewX - newViewPoint.getX();
        panY += viewY - newViewPoint.getY();
        clampPan();
    }

    void panBy(double dx, double dy) {
        if (imageWidth <= 0) {
            return;
        }
        panX += dx;
        panY += dy;
        fitMode = false;
        clampPan();
    }

    void rotate(int degrees) {
        if (imageWidth <= 0) {
            return;
        }
        rotation = ((rotation + degrees) % 360 + 360) % 360;
        if (fitMode) {
            fit();
        } else {
            clampPan();
        }
    }

    void reset() {
        rotation = 0;
        fit();
    }

    AffineTransform createTransform() {
        AffineTransform transform = new AffineTransform();
        transform.translate(viewWidth / 2.0 + panX, viewHeight / 2.0 + panY);
        transform.rotate(Math.toRadians(rotation));
        transform.scale(zoom, zoom);
        transform.translate(-imageWidth / 2.0, -imageHeight / 2.0);
        return transform;
    }

    Point2D viewToImage(double viewX, double viewY) {
        try {
            return createTransform().inverseTransform(new Point2D.Double(viewX, viewY), null);
        } catch (NoninvertibleTransformException ex) {
            return new Point2D.Double(0, 0);
        }
    }

    Point2D imageToView(double imageX, double imageY) {
        return createTransform().transform(new Point2D.Double(imageX, imageY), null);
    }

    double getZoom() {
        return zoom;
    }

    int getRotation() {
        return rotation;
    }

    boolean isFitMode() {
        return fitMode;
    }

    double getPanX() {
        return panX;
    }

    double getPanY() {
        return panY;
    }

    int getImageWidth() {
        return imageWidth;
    }

    int getImageHeight() {
        return imageHeight;
    }

    double getRotatedWidth() {
        return rotation % 180 == 0 ? imageWidth : imageHeight;
    }

    double getRotatedHeight() {
        return rotation % 180 == 0 ? imageHeight : imageWidth;
    }

    private double rotatedWidth() {
        return rotation % 180 == 0 ? imageWidth : imageHeight;
    }

    private double rotatedHeight() {
        return rotation % 180 == 0 ? imageHeight : imageWidth;
    }

    private void clampPan() {
        if (viewWidth <= 0 || viewHeight <= 0) {
            return;
        }
        double scaledWidth = rotatedWidth() * zoom;
        double scaledHeight = rotatedHeight() * zoom;
        double maxX = Math.max(0, (scaledWidth - viewWidth) / 2.0);
        double maxY = Math.max(0, (scaledHeight - viewHeight) / 2.0);
        panX = Math.max(-maxX, Math.min(maxX, panX));
        panY = Math.max(-maxY, Math.min(maxY, panY));
    }

    private static double clampZoom(double value) {
        return Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, value));
    }
}
