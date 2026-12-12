package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JImageViewer;

import java.io.File;
import java.util.List;

/**
 * JImageViewer 示例。
 */
public final class JImageViewerDemo {

    private JImageViewerDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> {
            try {
                List<File> files = DemoImages.createSamples();
                JImageViewer viewer = SwingNext.imageViewer()
                        .thumbnails(true)
                        .build();
                viewer.open(files.get(0));

                SwingNext.frame("JImageViewer · swingnext")
                        .size(1100, 760)
                        .center()
                        .content(viewer)
                        .onClose(event -> viewer.dispose())
                        .show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
