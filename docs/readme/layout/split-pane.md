# 分割面板

`SplitPaneBuilder` 构建原生 `javax.swing.JSplitPane`，用于左右 / 上下两块可拖动分界的
内容。外观完全跟随 FlatLaf（分隔条默认 5px、抓手样式、拖动时实时重绘）。

![分割面板](../../images/split-pane.png)

```java
import buddha.swinglet.Swinglet;

import javax.swing.JSplitPane;

JSplitPane split = Swinglet.splitPane(
                Swinglet.panel("fill").add(Swinglet.label("左侧列表")).build(),
                Swinglet.panel("fill").add(Swinglet.label("右侧详情")).build())
        .horizontal()
        .dividerLocation(240)
        .resizeWeight(0.3)
        .oneTouchExpandable(true)
        .onDividerMoved(location -> status.setText("分隔位置: " + location))
        .build();
```

## 工厂方法

| 工厂方法 | 说明 |
| :--- | :--- |
| `splitPane()` | 空分割面板，之后用 `first` / `second` 填内容 |
| `splitPane(Component, Component)` | 直接给两块原生组件 |
| `splitPane(Builder, Builder)` | 直接给两个组件 Builder，内部自动 `build()` |

> 两块内容类型不一致（一块原生组件、一块 Builder）时，用无参入口：
> `Swinglet.splitPane().first(component).second(builder)`。

## 内容槽位

内容只有两块，槽位与原生 `setTopComponent` / `setBottomComponent` 对应：

| 方法 | 含义 |
| :--- | :--- |
| `.first(Component \| Builder)` | 第一块（水平分割 = 左侧，垂直分割 = 上侧） |
| `.second(Component \| Builder)` | 第二块（水平分割 = 右侧，垂直分割 = 下侧） |
| `.left(...)` / `.right(...)` | 方向别名，等价于 `first` / `second` |
| `.top(...)` / `.bottom(...)` | 方向别名，等价于 `first` / `second` |

别名只是书写习惯，写入的是同一对槽位，请与分割方向保持一致。任意一侧都可以留空。

## 分割方向

| 方法 | 说明 |
| :--- | :--- |
| `.horizontal()` | 左右分割（默认） |
| `.vertical()` | 上下分割 |
| `.orientation(int)` | 直接传 `JSplitPane.HORIZONTAL_SPLIT` / `JSplitPane.VERTICAL_SPLIT` |

方向只能在面板构造时确定，因此 Builder 会在 `build()` 时把它交给 `JSplitPane` 构造器。

## 分隔条

| 方法 | 说明 |
| :--- | :--- |
| `.dividerLocation(int)` | 绝对位置（像素），从面板起点算起 |
| `.dividerRatio(double)` | 相对位置，取值 0..1 |
| `.resizeWeight(double)` | resize 权重，取值 0..1：额外空间分给上/左组件的比例 |
| `.dividerSize(int)` | 分隔条宽度（像素），FlatLaf 默认 5 |
| `.oneTouchExpandable(boolean)` | 是否显示折叠箭头 |
| `.continuousLayout(boolean)` | 拖动时是否实时重绘，FlatLaf 默认开启 |

- `dividerLocation` 与 `dividerRatio` **互斥**，后设者生效。
- 原生的 `setDividerLocation(double)` 在面板还没有尺寸时会把位置算成 `-1`，
  因此 `.dividerRatio(...)` 会在面板首次拿到可用尺寸后自动套用。

## 回调

```java
.onDividerMoved(location -> status.setText("分隔位置: " + location))
```

用户拖动分隔条、以及面板尺寸变化导致分隔条移动时都会触发；构建期的程序化设置不会触发。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:splitPaneDemo

# 无头生成截图
./gradlew :swinglet-demo:splitPaneSnapshot
```

---

[← 返回组件索引](../README.md)
