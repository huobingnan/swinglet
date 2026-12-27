# 面板水印规划与实现

> 状态：**P0 已落地（2026-12-27）**。
>
> 目标：给面板加一层可调水印 —— 文字、方向（旋转角度）、稠密（间距）、颜色与不透明度
> 都可配置，并且在**运行时**可以随时调整，改完立即重绘。

---

## 1. 场景

- 内部报表、合同预览页需要一层“内部资料 · 请勿外传”的水印，防止截图外传。
- 水印文字随登录人变化（张三 / 李四），需要运行时替换而不是重建页面。
- 密级不同的地方疏密不同：首页稀疏，导出预览页稠密。
- 深浅色主题都要能用，浅色主题不应该是一块黑糊。

---

## 2. API

### 2.1 面板集成

```java
JPanel panel = Swinglet.panel("fill, insets 24")
        .add(Swinglet.label("报表").title())
        .watermark(Swinglet.watermark("内部资料")
                .direction(WatermarkDirection.DIAGONAL)
                .density(WatermarkDensity.DENSE)
                .opacity(0.12f)
                .build())
        .build();
```

`PanelBuilder` 提供三个重载：

| 方法 | 说明 |
| :--- | :--- |
| `watermark(String text)` | 便捷入口，内部新建一个水印 Builder |
| `watermark(WatermarkBuilder builder)` | 构建期配置；Builder 在面板构建时才 `build()` |
| `watermark(JWatermark watermark)` | 复用已构建的实例，可运行时调节 |

### 2.2 水印 Builder

`Swinglet.watermark()` / `Swinglet.watermark(text)` 返回 `WatermarkBuilder`：

| 方法 | 说明 |
| :--- | :--- |
| `text(String)` | 水印文字，支持换行符分行 |
| `rotate(int)` | 旋转角度（度），正角度为顺时针 |
| `direction(WatermarkDirection)` | 方向快捷入口：水平 / 左上倾斜 / 右上倾斜 / 竖排 |
| `density(WatermarkDensity)` | 密度快捷入口：稀疏 / 默认 / 稠密 |
| `gap(int x, int y)` / `gapX(int)` / `gapY(int)` | 相邻水印之间的额外间距 |
| `color(Color)` | 水印颜色，`null` 跟随亮暗主题 |
| `opacity(float)` | 不透明度 `0 ~ 1`，默认 `0.15` |
| `fontSize(int)` | 字号，保留当前字族与字形 |
| `offset(int x, int y)` | 平铺起点偏移，用于错位排布 |

同一属性多次设置时**后一次生效**；`.font(...)` 与 `.fontSize(...)` 可以同时使用。

### 2.3 运行时调节

`JWatermark` 是一个普通的 `JComponent`，所有配置项都有 setter，改完立刻广播属性变更
事件，宿主面板据此重绘：

```java
JWatermark mark = Swinglet.watermark("内部资料").build();
JPanel panel = Swinglet.panel("fill").watermark(mark).build();

mark.setText("张三 · 2026-12-27");
mark.setDirection(WatermarkDirection.HORIZONTAL);
mark.setDensity(WatermarkDensity.SPARSE);
mark.setOpacity(0.2f);
```

方法应在 EDT 上调用。

---

## 3. 绘制位置

- 水印绘制在**所有子组件之上**（Ant Design 风格），因此滚动面板里的不透明内容不会把
  水印盖住。
- 水印固定在面板区域上，**不随内容滚动**；滚动面板里水印始终铺满面板可视区域。
- 水印不参与布局（不影响 MigLayout 约束），也不接收鼠标事件
  （`JWatermark.contains(...)` 恒为 `false`），覆盖层不会吃掉点击。
- 未加水印的面板与改造前完全一致：`PanelBuilder#create()` 仍然返回普通 `JEventPanel`，
  组件结构、滚动行为、事件总线生命周期都不变。

---

## 4. 渲染算法

1. 文字为空或区域尺寸为 0 时直接返回，不画任何像素。
2. 文字按换行符拆行，取最宽的一行作为文本块宽度，行数 × 行高作为文本块高度。
3. 单元格尺寸 = 文本块尺寸 + 间距（`gapX` / `gapY`），并强制不小于 1px，避免死循环。
4. 先把画布绕区域中心旋转 `rotate` 度（Java2D 正角 = 屏幕上顺时针，与 CSS 一致），
   再在对角线覆盖的范围内平铺单元格，因此旋转后四角也不会留白。
5. 单元格内文字水平、垂直居中绘制。
6. 颜色：显式 `color` 优先，否则亮色主题用黑色、暗色主题用白色；最终 alpha =
   `color.getAlpha() * opacity`。
7. 字号与间距经 `UIScale.scale` 缩放，适配 HiDPI。

---

## 5. 类型归属

| 类型 | 位置 | 职责 |
| :--- | :--- | :--- |
| `JWatermark` | `component` | 水印本体：配置 + 渲染算法 + 属性变更广播 |
| `JWatermarkPanel` | `component` | 承载水印的面板，继承 `JEventPanel` |
| `WatermarkDirection` | `component` | 方向枚举（角度） |
| `WatermarkDensity` | `component` | 密度枚举（间距） |
| `WatermarkBuilder` | `builder` | 构建期配置，产出 `JWatermark` |
| `Swinglet.watermark(...)` | `swinglet-all` | 统一工厂 |

`JWatermarkPanel` 监听水印的属性变更并重绘；监听器只持有面板的**弱引用**，避免水印
长期存活时阻止面板回收。

---

## 6. 测试与截图

- `JWatermarkTest`：默认值、方向与密度的映射、间距与不透明度截断、属性变更广播、
  空白文字不绘制、稠密档像素多于稀疏档、不同角度渲染结果不同、零尺寸区域不绘制、
  不参与命中测试。
- `WatermarkBuilderTest`：配置生效、后设置覆盖先设置、`font` 与 `fontSize` 组合。
- `PanelBuilderTest`：水印面板仍是 `JEventPanel`、水印像素确实被绘制、运行时改文字后
  重绘、滚动面板结构不变。
- `SwingletFacadeTest`：`Swinglet.watermark(...)` 工厂与面板集成。
- 截图：

```bash
./gradlew :swinglet-demo:watermarkSnapshot
```

- demo：

```bash
./gradlew :swinglet-demo:watermarkDemo
```

---

## 7. 已知限制

- 同一个 `WatermarkBuilder` 只能用于一个面板（Builder 一次性语义）；需要在多个面板复用
  同一份配置时，先构建出 `JWatermark` 实例再分别传入。
- 暂未接入 `JCollapsePanel`、`JModal`、`JDrawer` 与窗口级（Frame）水印。
- 水印只支持文字，不支持图片与多条目数组。
- 不提供水印配置的持久化，配置只存在于内存中的组件实例上。
- 水印绘制在内容之上，若内容本身很密集，建议调低 `opacity` 或改用 `density(SPARSE)`。
