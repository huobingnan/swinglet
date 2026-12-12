package buddha.swingnext.builder;

import buddha.swingnext.component.JImageViewer;


import java.awt.Color;
import java.io.File;
import java.util.Objects;

/**
 * {@link JImageViewer} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.imageViewer()} 创建。</p>
 */
public final class JImageViewerBuilder extends ComponentBuilder<JImageViewer, JImageViewerBuilder> {

    private boolean toolbar = true;
    private boolean statusBar = true;
    private boolean thumbnails;
    private boolean dragAndDrop = true;
    private boolean checkerboard = true;
    private boolean fitOnOpen = true;
    private int slideshowInterval = 3000;
    private Color canvasBackground;
    private File initialFile;

    public JImageViewerBuilder() {
    }

    public JImageViewerBuilder toolbar(boolean visible) {
        this.toolbar = visible;
        return this;
    }

    public JImageViewerBuilder statusBar(boolean visible) {
        this.statusBar = visible;
        return this;
    }

    /**
     * 是否显示底部缩略图胶片条。
     *
     * @param visible 是否显示
     * @return {@code this}
     */
    public JImageViewerBuilder thumbnails(boolean visible) {
        this.thumbnails = visible;
        return this;
    }

    public JImageViewerBuilder dragAndDrop(boolean enabled) {
        this.dragAndDrop = enabled;
        return this;
    }

    public JImageViewerBuilder checkerboard(boolean enabled) {
        this.checkerboard = enabled;
        return this;
    }

    public JImageViewerBuilder fitOnOpen(boolean fitOnOpen) {
        this.fitOnOpen = fitOnOpen;
        return this;
    }

    public JImageViewerBuilder slideshowInterval(int millis) {
        if (millis <= 0) {
            throw new IllegalArgumentException("slideshowInterval must be positive");
        }
        this.slideshowInterval = millis;
        return this;
    }

    public JImageViewerBuilder imageBackground(Color color) {
        this.canvasBackground = color;
        return this;
    }

    public JImageViewerBuilder file(File file) {
        this.initialFile = file;
        return this;
    }

    public JImageViewerBuilder open(File file) {
        return file(file);
    }

    @Override
    protected JImageViewer create() {
        return new JImageViewer();
    }

    @Override
    protected void apply(JImageViewer viewer) {
        super.apply(viewer);
        viewer.setToolbarVisible(toolbar);
        viewer.setStatusBarVisible(statusBar);
        viewer.setDragAndDropEnabled(dragAndDrop);
        viewer.setCheckerboard(checkerboard);
        viewer.setFitOnOpen(fitOnOpen);
        viewer.setSlideshowInterval(slideshowInterval);
        if (canvasBackground != null) {
            viewer.setCanvasBackground(canvasBackground);
        }
        viewer.setThumbnailsVisible(thumbnails);
        if (initialFile != null) {
            viewer.open(Objects.requireNonNull(initialFile, "initialFile"));
        }
    }
}
