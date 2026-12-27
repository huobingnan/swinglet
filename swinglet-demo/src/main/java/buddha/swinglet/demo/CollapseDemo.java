package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.CollapseSize;
import buddha.swinglet.component.JCollapse;

import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * 折叠面板示例：三个尺寸等级、手风琴分组，以及与滚动面板的融合。
 *
 * <p>参考 Ant Design Collapse：点击头部展开/折叠，手风琴模式下同一时刻只有一个面板展开。
 * 滚动部分验证折叠面板放进可滚动区域后的表现。</p>
 */
public final class CollapseDemo {

    private CollapseDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JPanel content = createContent();
            int height = (int) Math.ceil(content.getPreferredSize().height) + 48;
            JFrame frame = Swinglet.frame("swinglet · Collapse")
                    .size(720, height)
                    .center()
                    .content(content)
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
        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]16[]16[]16[]")
                .add(Swinglet.label("尺寸等级").subtitle().build(), "growx, wrap")
                .add(sizeSamples(), "growx, wrap")
                .add(Swinglet.label("折叠面板 + 滚动面板").subtitle().build(), "growx, wrap")
                .add(scrollableCollapseGroup(), "growx, h 200!, wrap")
                .add(Swinglet.label("内容超出容器高度时出现滚动条，展开折叠项不影响滚动区域。")
                        .caption().build(), "growx")
                .build();
    }

    private static JPanel sizeSamples() {
        return Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]6[]6[]6[]")
                .add(Swinglet.collapsePanel("小号（small）")
                        .size(CollapseSize.SMALL)
                        .content(Swinglet.label("紧凑的头部内边距与较小的标题字号。").build())
                        .build(), "growx, wrap")
                .add(Swinglet.collapsePanel("中号（medium，默认）")
                        .size(CollapseSize.MEDIUM)
                        .content(Swinglet.label("默认尺寸。").build())
                        .build(), "growx, wrap")
                .add(Swinglet.collapsePanel("大号（large）")
                        .size(CollapseSize.LARGE)
                        .content(Swinglet.label("宽松的头部内边距，标题更大。").build())
                        .build(), "growx")
                .build();
    }

    /**
     * 折叠面板放进可滚动面板：内容超出容器高度时出现滚动条。
     *
     * @return 可滚动面板
     */
    private static JPanel scrollableCollapseGroup() {
        JCollapse group = Swinglet.collapse()
                .panel(Swinglet.collapsePanel("第 1 项")
                        .content(text("展开任意一项，其余项会自动折叠。")))
                .panel(Swinglet.collapsePanel("第 2 项")
                        .content(text("内容区在滚动区域内随面板一起滚动。")))
                .panel(Swinglet.collapsePanel("第 3 项")
                        .content(text("滚动条由面板的 scrollable(true) 提供。")))
                .panel(Swinglet.collapsePanel("第 4 项")
                        .content(text("第 4 项内容。")))
                .panel(Swinglet.collapsePanel("第 5 项")
                        .content(text("第 5 项内容。")))
                .panel(Swinglet.collapsePanel("第 6 项")
                        .content(text("第 6 项内容，容器高度固定，因此出现滚动条。")))
                .accordion(true)
                .build();

        return Swinglet.panel("fill", "[grow,fill]", "[]")
                .add(group, "grow")
                .scrollable(true)
                .build();
    }

    private static JPanel text(String content) {
        return Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]8[]8[]")
                .add(Swinglet.label(content).build(), "growx, wrap")
                .build();
    }
}
