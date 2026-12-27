# 面板

`PanelBuilder` 基于 MigLayout 构建面板，是最常用的容器。**默认返回 `JEventPanel`**——
挂载时自动注册 EventBus，卸载时反注册。

```java
import buddha.swinglet.Swinglet;

import javax.swing.JPanel;

JPanel content = Swinglet.panel("fill, insets 24", "[grow,fill]", "[]6[]18[]18[]")
        .add(Swinglet.label("Hello, swinglet").title())
        .add(Swinglet.button("确定").primary())
        .build();
```

## 三个重载

| 工厂方法 | 布局约束 | 列约束 | 行约束 |
| :--- | :--- | :--- | :--- |
| `panel(layout)` | 自定义 | 默认 | 默认 |
| `panel(layout, column)` | 自定义 | 自定义 | 默认 |
| `panel(layout, column, row)` | 自定义 | 自定义 | 自定义 |

另有两个快捷入口：

- `Swinglet.vBox(gap)` —— 纵向排列，间距 `gap`。
- `Swinglet.hBox(gap)` —— 横向排列，间距 `gap`。
- `Swinglet.page()` —— 填满父容器，默认 24px 内边距。

## 添加内容

`add` 同时接受 `Component` 和 `Builder<? extends Component>`，Builder 会自动 `build()`：

```java
Swinglet.panel("fill, insets 16")
        .add(Swinglet.label("标题").subtitle())   // Builder，直接传
        .add(new JTextField(), "growx")           // Component + 约束
        .build();
```

- `.opaque(boolean)` 控制面板是否绘制背景。
- 约束字符串沿用 MigLayout 语法（`growx` / `h 180!` / `gapright 16` / `wrap` 等）。

## 滚动内容

面板默认不会滚动：内容超出面板高度时，超出部分直接被裁掉。加上 `.scrollable(true)`
即可在内容超出可用高度时出现纵向滚动条：

```java
Swinglet.panel("fillx, wrap 1, insets 8", "[grow,fill]", "[]6[]6[]6[]")
        .add(Swinglet.label("第 1 行"))
        .add(Swinglet.label("第 2 行"))
        // ...
        .scrollable(true)
        .build();
```

![可滚动面板](../../images/panel.png)

- **开启后内部结构**：`外层面板 → 滚动面板 → 内容面板`。你写的 MigLayout 约束作用在
  内容面板上，外层用 `BorderLayout` 让滚动面板填满。
- **内容宽度始终跟随视口**，与普通面板一致，不会因为加了滚动而变窄；高度按内容撑开。
- **是否出现滚动条取决于父容器分配的高度**：父容器给了有限高度（固定高度、`h 200!`
  约束等）且内容更高时才会滚动；父容器按内容高度撑开时不滚动。
- 滚动条沿用框架既有样式：无边框、纵向按需出现、每次滚动 16px。
- 未开启时行为与普通面板完全一致，不会有任何行为差异。

## 水印

面板可以直接加水印，文字、方向和稠密都可配置：

```java
Swinglet.panel("fill, insets 24")
        .add(Swinglet.label("报表").title())
        .watermark(Swinglet.watermark("内部资料")
                .direction(WatermarkDirection.DIAGONAL)
                .density(WatermarkDensity.DENSE)
                .build())
        .build();
```

- 水印绘制在**内容之上**，滚动面板里的内容不会把水印盖住；水印固定在面板区域上，不随内容滚动。
- 水印不参与布局，也不接收鼠标事件；没有加水印的面板行为与之前完全一致。
- 想在运行时换文字或调方向，先构建出 `JWatermark` 实例再传入面板，调用 `setText(...)`、
  `setDirection(...)` 等方法即可立即重绘。

完整参数见[水印](watermark.md)。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:panelDemo

# 无头生成截图
./gradlew :swinglet-demo:panelSnapshot
```

---

[← 返回组件索引](../README.md)
