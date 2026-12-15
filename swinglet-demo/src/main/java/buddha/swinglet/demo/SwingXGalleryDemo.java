package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;

/**
 * SwingX 画廊示例。
 */
public final class SwingXGalleryDemo {

    private SwingXGalleryDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> Swinglet.frame("SwingX Gallery · swinglet")
                .size(1000, 720)
                .center()
                .content(SwingXGallery.createContent())
                .show());
    }
}
