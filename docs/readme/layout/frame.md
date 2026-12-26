# 窗口

`FrameBuilder` 构建原生 `JFrame`。

```java
import buddha.swinglet.Swinglet;

import javax.swing.JFrame;

JFrame frame = Swinglet.frame("swinglet")
        .size(640, 360)
        .minimumSize(480, 240)
        .center()
        .content(Swinglet.panel("fill, insets 24")
                .add(Swinglet.label("Hello, swinglet").title())
                .build())
        .build();
frame.setVisible(true);
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.size(w, h)` | 窗口初始尺寸 |
| `.minimumSize(w, h)` | 最小尺寸 |
| `.pack()` | 按内容自适应尺寸 |
| `.center()` | 在屏幕中居中 |
| `.content(Container)` | 设置内容面板 |
| `.menuBar(JMenuBar)` | 设置菜单栏 |
| `.icon(Image)` | 设置窗口图标 |
| `.resizable(boolean)` | 是否可缩放 |
| `.defaultCloseOperation(int)` | 关闭行为（对应 `JFrame` 常量） |
| `.onClose(Consumer<WindowEvent>)` | 关闭事件回调 |

`build()` 返回 `JFrame`；也可以直接用 `.show()` 一步构建并显示。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:run
```

---

[← 返回组件索引](../README.md)
