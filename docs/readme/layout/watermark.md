# 水印

`WatermarkBuilder` 构建 `JWatermark`：把一段文字平铺绘制在面板（或任意容器）上。
**文字、方向、稠密、不透明度都可以配置，并且在运行时可以随时调整。**

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.WatermarkDensity;
import buddha.swinglet.component.WatermarkDirection;

JPanel panel = Swinglet.panel("fill, insets 24")
        .add(Swinglet.label("报表").title())
        .watermark(Swinglet.watermark("内部资料 · 请勿外传")
                .direction(WatermarkDirection.DIAGONAL)
                .density(WatermarkDensity.DENSE)
                .opacity(0.12f)
                .build())
        .build();
```

![面板水印](../../images/watermark.png)

## 加到面板上

`PanelBuilder` 提供三个重载：

| 方法 | 说明 |
| :--- | :--- |
| `.watermark(String text)` | 便捷入口，内部新建一个水印 Builder |
| `.watermark(WatermarkBuilder builder)` | 构建期配置，Builder 在面板构建时才 `build()` |
| `.watermark(JWatermark watermark)` | 复用已构建的实例，可运行时调节 |

- 水印绘制在**内容之上**，滚动面板里的不透明内容不会把水印盖住。
- 水印固定在面板区域上，**不随内容滚动**。
- 水印不参与布局，也不接收鼠标事件。
- 没有加水印的面板与之前完全一致。

## 水印参数

| 方法 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `.text(String)` | `""` | 水印文字，支持换行符分行 |
| `.rotate(int)` | `-22` | 旋转角度（度），**正角度为顺时针** |
| `.direction(WatermarkDirection)` | — | 方向快捷入口，见下表 |
| `.density(WatermarkDensity)` | `NORMAL` | 稠密快捷入口，见下表 |
| `.gap(int x, int y)` | `120 / 60` | 相邻水印之间的额外间距（像素） |
| `.gapX(int)` / `.gapY(int)` | — | 单独设置水平 / 垂直间距 |
| `.color(Color)` | 跟随主题 | 亮色主题默认黑色，暗色主题默认白色 |
| `.opacity(float)` | `0.15` | 不透明度 `0 ~ 1` |
| `.fontSize(int)` | `14` | 字号，保留当前字族与字形 |
| `.offset(int x, int y)` | `0 / 0` | 平铺起点偏移，用于错位排布 |

同一个属性多次设置时**后一次生效**；`.font(...)` 与 `.fontSize(...)` 可以同时使用。

### 方向

| 枚举 | 角度 | 效果 |
| :--- | :--- | :--- |
| `WatermarkDirection.HORIZONTAL` | `0` | 水平 |
| `WatermarkDirection.DIAGONAL` | `-45` | 左上倾斜 |
| `WatermarkDirection.COUNTER_DIAGONAL` | `45` | 右上倾斜 |
| `WatermarkDirection.VERTICAL` | `-90` | 竖排 |

### 稠密

密度本质上就是相邻水印之间的**额外间距**：间距越小，水印越稠密。

| 枚举 | 间距 |
| :--- | :--- |
| `WatermarkDensity.SPARSE` | `200 × 100` |
| `WatermarkDensity.NORMAL` | `120 × 60` |
| `WatermarkDensity.DENSE` | `60 × 30` |

## 运行时调节

`JWatermark` 是普通的 `JComponent`，所有配置项都有 setter，改完立即重绘：

```java
JWatermark mark = Swinglet.watermark("内部资料").build();
JPanel panel = Swinglet.panel("fill").watermark(mark).build();

mark.setText("张三 · 2026-12-27");   // 换文字
mark.setDirection(WatermarkDirection.HORIZONTAL);
mark.setDensity(WatermarkDensity.SPARSE);
mark.setOpacity(0.2f);
```

方法应在 EDT 上调用。

## 单独使用

`JWatermark` 也可以脱离面板，放进任意容器；放进 `JLayeredPane` 的覆盖层即可铺满整个窗口：

```java
JLayeredPane layered = new JLayeredPane();
layered.add(content, JLayeredPane.DEFAULT_LAYER);
layered.add(Swinglet.watermark("内部资料").build(), JLayeredPane.DRAG_LAYER);
```

水印不参与命中测试，覆盖层不会吃掉鼠标事件。

## 演示

```bash
# 运行交互 demo（可实时改文字 / 方向 / 密度 / 不透明度）
./gradlew :swinglet-demo:watermarkDemo

# 无头生成截图
./gradlew :swinglet-demo:watermarkSnapshot
```

---

[← 返回组件索引](../README.md)
