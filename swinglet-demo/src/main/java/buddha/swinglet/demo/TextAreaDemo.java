package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JTextAreaPane;

import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * 文本域示例：自带滚动、固定行数、自动高度、只读模式、等宽字体与长度限制。
 */
public final class TextAreaDemo {

    private TextAreaDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> Swinglet.frame("swinglet · TextArea")
                .size(760, 700)
                .center()
                .content(createContent())
                .show());
    }

    /**
     * 创建示例内容，供窗口和无头截图复用。
     *
     * @return 内容面板
     */
    public static JPanel createContent() {
        JLabel counter = Swinglet.label("0 / 200").caption().build();

        JTextAreaPane notes = Swinglet.textArea("在这里记录会议纪要…")
                .rows(4)
                .maxLength(200)
                .onChange(text -> counter.setText(text.length() + " / 200"))
                .build();
        counter.setText(notes.getText().length() + " / 200");

        JTextAreaPane auto = Swinglet.textArea(
                "自动高度：内容会撑高文本区，超过 4 行后出现纵向滚动条。\n第二行\n第三行")
                .rows(4)
                .autoSize(true)
                .build();

        JTextAreaPane code = Swinglet.textArea(
                "public class Demo {\n"
                        + "    public static void main(String[] args) {\n"
                        + "        System.out.println(\"hello swinglet\");\n"
                        + "    }\n"
                        + "}")
                .rows(6)
                .monospace(true)
                .build();

        JTextAreaPane readonly = Swinglet.textArea("只读模式：内容可以被选中复制，但不能编辑。")
                .rows(2)
                .readOnly(true)
                .build();

        return Swinglet.panel("fill, insets 24", "[grow,fill]", "[]10[]10[]10[]10[]")
                .add(Swinglet.label("文本域").title().build(), "growx, wrap")
                .add(Swinglet.label("多行文本自带滚动：内容超出可视高度时出现纵向滚动条。")
                        .caption().build(), "growx, wrap")
                .add(block("备注（最多 200 字）", notes, counter), "growx, wrap")
                .add(block("自动高度", auto, null), "growx, wrap")
                .add(block("等宽字体（代码）", code, null), "growx, wrap")
                .add(block("只读", readonly, null), "growx, wrap")
                .build();
    }

    private static JPanel block(String title, JTextAreaPane area, JLabel counter) {
        JPanel header = counter == null
                ? Swinglet.panel("insets 0", "[grow,fill]", "[]")
                        .add(Swinglet.label(title).subtitle().build(), "growx")
                        .build()
                : Swinglet.panel("insets 0", "[grow,fill]", "[]")
                        .add(Swinglet.label(title).subtitle().build(), "growx")
                        .add(counter, "right")
                        .build();

        return Swinglet.panel("fillx, wrap 1", "[grow,fill]", "[]4[]")
                .add(header, "growx, wrap")
                .add(area, "growx")
                .build();
    }
}
