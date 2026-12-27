package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.builder.PanelBuilder;

import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * 面板示例：{@code .scrollable(true)} 让超出高度的内容可以滚动。
 *
 * <p>上半部分是可滚动面板，内容超出容器高度时出现纵向滚动条；下半部分是同样内容的
 * 普通面板，超出部分被裁剪。</p>
 */
public final class PanelDemo {

    private static final int ROWS = 24;

    private PanelDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · Panel")
                    .size(720, 620)
                    .center()
                    .content(createContent())
                    .build();
            frame.setVisible(true);
            return null;
        });
    }

    /**
     * 创建示例内容，供窗口和无头截图复用。
     *
     * @return 内容面板
     */
    public static JPanel createContent() {
        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]12[]12[]12[]")
                .add(Swinglet.label("可滚动面板（.scrollable(true)）").subtitle().build(), "growx, wrap")
                .add(scrollableRows(), "growx, h 200!, wrap")
                .add(Swinglet.label("普通面板（超出部分被裁剪）").subtitle().build(), "growx, wrap")
                .add(clippedRows(), "growx, h 200!, wrap")
                .add(Swinglet.label("父容器分配的高度小于内容高度时，才会触发滚动。")
                        .caption().build(), "growx")
                .build();
    }

    private static JPanel scrollableRows() {
        PanelBuilder builder = rowPanel();
        return builder.scrollable(true).build();
    }

    private static JPanel clippedRows() {
        return rowPanel().build();
    }

    private static PanelBuilder rowPanel() {
        PanelBuilder builder = Swinglet.panel("fillx, wrap 1, insets 8", "[grow,fill]", "[]6[]6[]6[]");
        for (int index = 1; index <= ROWS; index++) {
            builder.add(Swinglet.label("第 " + index + " 行内容").build(), "growx, wrap");
        }
        return builder;
    }
}
