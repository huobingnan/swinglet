package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JWatermark;
import buddha.swinglet.component.RadioOption;
import buddha.swinglet.component.WatermarkDensity;
import buddha.swinglet.component.WatermarkDirection;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSlider;
import java.util.List;

/**
 * 面板水印示例：文字、方向、密度、不透明度都可以实时调整。
 *
 * <p>水印绘制在内容之上，因此滚动区域里的内容不会把水印盖住；水印固定在面板区域上，
 * 不随内容滚动。</p>
 */
public final class WatermarkDemo {

    private WatermarkDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JPanel content = createContent();
            JFrame frame = Swinglet.frame("swinglet · Watermark")
                    .size(880, 640)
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
        JWatermark watermark = Swinglet.watermark("内部资料 · 请勿外传")
                .direction(WatermarkDirection.DIAGONAL)
                .density(WatermarkDensity.NORMAL)
                .opacity(0.14f)
                .build();

        return Swinglet.panel("fill, insets 24", "[grow,fill]", "[]14[]14[]14[]")
                .add(Swinglet.label("面板水印").title().build(), "growx, wrap")
                .add(Swinglet.label("水印覆盖在内容之上，滚动区域里的内容不会把水印盖住。")
                        .caption().build(), "growx, wrap")
                .add(watermarkedArea(watermark), "growx, h 260!, wrap")
                .add(controls(watermark), "growx")
                .build();
    }

    private static JPanel watermarkedArea(JWatermark watermark) {
        JPanel rows = Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]6[]6[]6[]6[]6[]")
                .add(Swinglet.label("客户").subtitle().build(), "growx, wrap")
                .add(Swinglet.label("杭州云栖科技有限公司").build(), "growx, wrap")
                .add(Swinglet.label("合同编号").subtitle().build(), "growx, wrap")
                .add(Swinglet.label("HT-2026-00128").build(), "growx, wrap")
                .add(Swinglet.label("金额").subtitle().build(), "growx, wrap")
                .add(Swinglet.label("￥ 128,000.00").build(), "growx, wrap")
                .add(Swinglet.label("状态").subtitle().build(), "growx, wrap")
                .add(Swinglet.label("已归档").build(), "growx, wrap")
                .build();

        return Swinglet.panel("fill, insets 16", "[grow,fill]", "[]")
                .add(rows, "growx")
                .scrollable(true)
                .watermark(watermark)
                .build();
    }

    private static JPanel controls(JWatermark watermark) {
        JSlider opacity = new JSlider(0, 50, 14);
        opacity.setToolTipText("不透明度");
        opacity.addChangeListener(event -> watermark.setOpacity(opacity.getValue() / 100f));

        return Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]10[]10[]10[]10[]10[]")
                .add(Swinglet.label("文字").subtitle().build(), "growx, wrap")
                .add(Swinglet.textField("内部资料 · 请勿外传")
                        .onChange(watermark::setText)
                        .build(), "growx, wrap")
                .add(Swinglet.label("方向").subtitle().build(), "growx, wrap")
                .add(Swinglet.radioGroup()
                        .options(List.of(
                                RadioOption.of(WatermarkDirection.HORIZONTAL, "水平"),
                                RadioOption.of(WatermarkDirection.DIAGONAL, "左上倾斜"),
                                RadioOption.of(WatermarkDirection.COUNTER_DIAGONAL, "右上倾斜"),
                                RadioOption.of(WatermarkDirection.VERTICAL, "竖排")))
                        .value(WatermarkDirection.DIAGONAL)
                        .onChange(value -> watermark.setDirection((WatermarkDirection) value))
                        .build(), "growx, wrap")
                .add(Swinglet.label("密度").subtitle().build(), "growx, wrap")
                .add(Swinglet.radioGroup()
                        .options(List.of(
                                RadioOption.of(WatermarkDensity.SPARSE, "稀疏"),
                                RadioOption.of(WatermarkDensity.NORMAL, "默认"),
                                RadioOption.of(WatermarkDensity.DENSE, "稠密")))
                        .value(WatermarkDensity.NORMAL)
                        .onChange(value -> watermark.setDensity((WatermarkDensity) value))
                        .build(), "growx, wrap")
                .add(Swinglet.label("不透明度").subtitle().build(), "growx, wrap")
                .add(opacity, "growx")
                .build();
    }
}
