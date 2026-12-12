package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;

/**
 * SwingX 画廊示例。
 */
public final class SwingXGalleryDemo {

    private SwingXGalleryDemo() {
    }

    public static void main(String[] args) {
        SwingNext.install();
        SwingNext.onEdt(() -> SwingNext.frame("SwingX Gallery · swingnext")
                .size(1000, 720)
                .center()
                .content(SwingXGallery.createContent())
                .show());
    }
}
