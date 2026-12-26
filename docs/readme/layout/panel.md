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

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:run
```

---

[← 返回组件索引](../README.md)
