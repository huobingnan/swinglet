package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JCollapse;

import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * 折叠面板示例：手风琴模式的分组，以及单独使用的折叠面板。
 *
 * <p>参考 Ant Design Collapse：点击头部展开/折叠，手风琴模式下同一时刻只有一个面板展开。</p>
 */
public final class CollapseDemo {

    private CollapseDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JFrame frame = Swinglet.frame("swinglet · Collapse")
                    .size(720, 520)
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
        return Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]16[]16[]16[]")
                .add(Swinglet.label("折叠面板分组（手风琴模式）").subtitle().build(), "growx, wrap")
                .add(collapseGroup(), "growx, wrap")
                .add(Swinglet.label("单个折叠面板（默认折叠）").subtitle().build(), "growx, wrap")
                .add(Swinglet.collapsePanel("折叠面板标题")
                        .content(Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]8[]8[]")
                                .add(Swinglet.label("折叠面板可以脱离分组单独使用。").build(), "growx, wrap")
                                .build())
                        .expanded(false)
                        .build(), "growx")
                .build();
    }

    private static JCollapse collapseGroup() {
        return Swinglet.collapse()
                .panel(Swinglet.collapsePanel("需求评审")
                        .content(text("整理评审结论，确认下一迭代范围。")))
                .panel(Swinglet.collapsePanel("接口联调")
                        .content(text("与后端约定接口字段与错误码。")))
                .panel(Swinglet.collapsePanel("发布上线")
                        .content(text("灰度发布，观察核心指标。")))
                .accordion(false)
                .build();
    }

    private static JPanel text(String content) {
        return Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]8[]8[]")
                .add(Swinglet.label(content).build(), "growx, wrap")
                .build();
    }
}
