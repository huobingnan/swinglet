# 骨架面板规划与实现

> 状态：**P0 已落地（2026-12-27）**。
>
> 目标：给面板加一个**骨架屏**选项 —— 面板内容需要刷新、或等待某个事件时，展示默认的
> 骨架框；数据到达后恢复原内容。

---

## 1. 场景

- 列表 / 详情卡片刷新时，先展示骨架框占位，而不是空白或整块 Loading 遮罩。
- 等待某个事件返回数据时，面板保持"有内容在动"的状态。
- 内容不销毁：数据回来后滚动位置、选中状态、输入内容都原样恢复。

---

## 2. API

### 2.1 面板选项

骨架屏是**面板的一个选项**，由 `PanelBuilder` 构建：

```java
JSkeleton skeleton = Swinglet.skeleton().rows(3).build();

JEventPanel panel = Swinglet.panel("fill", "[grow,fill]")
        .add(Swinglet.label("名称"))
        .skeleton(skeleton)
        .build();

skeleton.showSkeleton();   // 展示骨架框
skeleton.hideSkeleton();   // 恢复内容
```

| 方法 | 说明 |
| :--- | :--- |
| `skeleton(SkeletonBuilder builder)` | 构建期配置；Builder 在面板构建时才 `build()` |
| `skeleton(JSkeleton skeleton)` | 复用已构建实例，可运行时调节、可直接控制显隐 |
| `loading(boolean)` | 面板初始是否展示骨架框，默认 `false` |

`build()` 的返回类型仍是 `JEventPanel`（`JSkeletonPanel` 是它的子类），既有代码不受影响。

### 2.2 运行时显隐

骨架实例就是控制手柄，不必把面板强制转换成 `JSkeletonPanel`：

| 方法 | 说明 |
| :--- | :--- |
| `skeleton.showSkeleton()` | 让骨架所在的面板展示骨架框 |
| `skeleton.hideSkeleton()` | 让骨架所在的面板恢复内容 |
| `skeleton.isSkeletonVisible()` | 面板当前是否处于骨架态 |

直接把面板声明成 `JSkeletonPanel` 时，也提供同名的 `showSkeleton()` / `hideSkeleton()` /
`isSkeletonVisible()`，语义一致。

### 2.3 骨架参数

`Swinglet.skeleton()` / `Swinglet.skeleton().rows(3).build()` 返回 `SkeletonBuilder`：

| 方法 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `.rows(int)` | `3` | 文本占位行数，`0` 表示不画文本行 |
| `.avatar(boolean)` | `true` | 是否画头像块 |
| `.avatarShape(SkeletonAvatarShape)` | `CIRCLE` | `CIRCLE` / `SQUARE` |
| `.avatarSize(int)` | `32` | 头像边长（逻辑像素） |
| `.title(boolean)` | `true` | 是否画标题条 |
| `.titleWidth(int)` | `-1` | 标题条宽度；`-1` 表示按容器宽度比例 |
| `.titleWidthRatio(float)` | `0.4` | 标题条宽度比例（`0 ~ 1`） |
| `.lastRowRatio(float)` | `0.6` | 末行宽度比例（`0 ~ 1`），模拟文字断行 |
| `.titleHeight(int)` | `16` | 标题条高度 |
| `.rowHeight(int)` | `14` | 文本行高 |
| `.lineGap(int)` | `10` | 头像 / 标题 / 行之间的间距 |
| `.radius(int)` | `4` | 圆角半径 |
| `.animated(boolean)` | `true` | 是否播放微光扫过动画 |
| `.animationPeriod(long)` | `1200` | 扫光周期（毫秒，最小 50） |
| `.blockColor(Color)` | 跟随主题 | 占位块底色 |
| `.highlightColor(Color)` | 跟随主题 | 微光高光色 |

`JSkeleton` 同时提供全部同名 setter，改完立即重绘，便于运行时调整。

---

## 3. 内部结构

```text
JSkeletonPanel extends JWatermarkPanel（CardLayout）
├── contentCard : JPanel(BorderLayout, opaque=false)  ← 面板内容（CENTER）
└── skeletonCard: JPanel(BorderLayout, opaque=false)  ← 骨架（JSkeleton）
```

- 面板由 `PanelBuilder#create()` 构建：`PanelBuilder` 把子组件放进**内容卡**，
  MigLayout 约束作用在内容卡上；骨架卡独立占位。
- 显隐通过 `CardLayout.show(...)` 切换两张卡，内容组件实例不变，状态不丢。
- 骨架态下内容卡不可见，因此内容不接收任何鼠标 / 键盘事件。
- 骨架继承 `JWatermarkPanel`：面板同时带水印时，水印覆盖内容与骨架两张卡。
- `JSkeletonPanel` 继承 `JEventPanel`：拥有事件总线生命周期（`addNotify` 注册 /
  `removeNotify` 反注册 / `dispose` 清理）。
- `JSkeleton` 用弱引用记录宿主面板，宿主回收后不会泄漏。

---

## 4. 渲染算法

1. 宽度或高度为 0 时直接返回，不画任何像素。
2. 尺寸按 `UIScale.scale(...)` 缩放，适配 HiDPI。
3. 自上而下计算占位块（全部左对齐）：
   - 头像：圆形（`Ellipse2D`）或圆角方形，边长 `avatarSize`；
   - 标题条：宽 = `titleWidth >= 0 ? min(titleWidth, width) : width * titleWidthRatio`；
   - 文本行：末行宽 = `width * lastRowRatio`，其余行占满宽度。
4. 底色：显式 `blockColor` 优先，否则跟随 FlatLaf 亮暗主题 ——
   亮色 `0xF0F0F0`，暗色 `0x333333`。
5. 微光扫过：周期 `animationPeriod`，相位 `p = (elapsed % period) / period`；
   高光带宽 = `max(60, width * 0.35)`，水平偏移 `offset = p * (width + band) - band`；
   绘制前 `clip` 到占位块形状，用 `LinearGradientPaint`（透明 → 高光 → 透明）填充，
   因此高光只在块内可见，形成"逐块扫过"的效果。
6. 高光色：显式 `highlightColor` 优先，否则亮色 `0xE2E2E2`、暗色 `0x4A4A4A`。
7. 动画由 40ms 的 `Timer` 驱动；组件隐藏或卸载时定时器停止；未播放动画时相位固定为 0，
   渲染结果确定（无头截图同样如此）。

---

## 5. 类型归属

| 类型 | 位置 | 职责 |
| :--- | :--- | :--- |
| `JSkeleton` | `component` | 骨架本体：配置 + 布局计算 + 绘制 + 微光动画 + 显隐控制 |
| `JSkeletonPanel` | `component` | 承载骨架的面板，内容卡 / 骨架卡切换 |
| `SkeletonAvatarShape` | `component` | 头像形状枚举 |
| `SkeletonBuilder` | `builder` | 构建期配置，产出 `JSkeleton` |
| `PanelBuilder#skeleton(...)` | `builder` | 面板选项，构建 `JSkeletonPanel` |
| `Swinglet.skeleton()` | `swinglet-all` | 统一工厂 |

---

## 6. 测试与截图

- `JSkeletonTest`：默认值、占位块几何、越界截断、绘制像素、微光扫过、动画启停。
- `JSkeletonPanelTest`：默认展示内容、显隐切换、内容实例保留、初始加载态、
  替换骨架 / 内容保持显隐状态、非 EDT 调用异步派发、销毁后忽略调用。
- `SkeletonBuilderTest`：配置生效、后设置覆盖先设置、Builder 一次性语义。
- `PanelBuilderTest`：骨架面板结构、Builder 形态、骨架实例控制显隐、滚动面板结构不变。
- `SwingletFacadeTest`：`Swinglet.skeleton()` 工厂与面板集成。
- 截图：

```bash
./gradlew :swinglet-demo:skeletonSnapshot
```

- demo：

```bash
./gradlew :swinglet-demo:skeletonDemo
```

---

## 7. 已知限制

- 骨架形状是固定组合（头像 / 标题 / 文本行），不会与真实内容自动对齐。
- 不提供加载进度百分比，也不区分失败态 / 空态。
- 与全局 `JLoading` 遮罩语义不同：遮罩拦截输入，骨架只占位；两者互不联动。
- `skeleton(SkeletonBuilder)` 形态下外部拿不到骨架实例，运行时控制请改用
  `skeleton(JSkeleton)` 形态。
- 显隐方法在 EDT 上立即生效；非 EDT 调用会切到 EDT 异步执行（不会立即改变状态）。
- 骨架只在暗色 / 亮色主题下有两套默认颜色，不提供更多档位。

---

## 8. 已确认决策

| 决策 | 结果 |
| :--- | :--- |
| 接入方式 | **面板构建器的选项**：`PanelBuilder#skeleton(...)` |
| 呈现方式 | **内容替换**：CardLayout 切换，内容保留不销毁 |
| 触发方式 | **手动 API**：骨架实例 `showSkeleton()` / `hideSkeleton()` |
| 默认形态 | 头像 + 标题条 + 文本行 |
| 视觉效果 | 微光扫过（shimmer） |
