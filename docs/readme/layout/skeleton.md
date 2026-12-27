# 骨架面板

面板内容需要刷新、或者等待某个事件时，展示**默认骨架框**占位；数据到达后恢复原内容。

骨架屏是**面板的一个选项**：`PanelBuilder#skeleton(...)`。

![骨架面板](../../images/skeleton.png)

## 基本用法

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSkeleton;

JSkeleton skeleton = Swinglet.skeleton().rows(3).build();

JEventPanel panel = Swinglet.panel("fill", "[grow,fill]")
        .add(Swinglet.label("名称"))
        .add(Swinglet.label("杭州云栖科技有限公司"))
        .skeleton(skeleton)
        .build();

skeleton.showSkeleton();   // 展示骨架框
skeleton.hideSkeleton();   // 恢复内容
```

- 展示骨架时**内容不会被销毁**：滚动位置、选中状态、输入内容都原样保留。
- 骨架态下内容不可见，因此也不响应点击。
- `build()` 的返回类型仍是 `JEventPanel`，既有代码不受影响。

## 面板选项

| 方法 | 说明 |
| :--- | :--- |
| `.skeleton(SkeletonBuilder builder)` | 构建期配置；Builder 在面板构建时才 `build()` |
| `.skeleton(JSkeleton skeleton)` | 复用已构建实例，可运行时调节、可直接控制显隐 |
| `.loading(boolean)` | 面板初始是否展示骨架框，默认 `false` |

初始就是加载态：

```java
JEventPanel panel = Swinglet.panel("fill")
        .add(...)
        .skeleton(Swinglet.skeleton().rows(3).build())
        .loading(true)
        .build();
```

## 运行时显隐

骨架实例就是控制手柄，**不必把面板强制转换成 `JSkeletonPanel`**：

| 方法 | 说明 |
| :--- | :--- |
| `skeleton.showSkeleton()` | 让骨架所在的面板展示骨架框 |
| `skeleton.hideSkeleton()` | 让骨架所在的面板恢复内容 |
| `skeleton.isSkeletonVisible()` | 面板当前是否处于骨架态 |

把面板声明成 `JSkeletonPanel` 时，也提供同名的 `showSkeleton()` / `hideSkeleton()` /
`isSkeletonVisible()`。

## 与事件配合

面板继承 `JEventPanel`，`on(...)` 的 handler 保证在 EDT 上执行，可以直接驱动显隐：

```java
panel.on(RefreshRequested.class, event -> skeleton.showSkeleton());
panel.on(RefreshCompleted.class, event -> {
    updateTableModel(event.rows());
    skeleton.hideSkeleton();
});
```

## 骨架参数

| 方法 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `.rows(int)` | `3` | 文本占位行数，`0` 表示不画文本行 |
| `.avatar(boolean)` | `true` | 是否画头像块 |
| `.avatarShape(SkeletonAvatarShape)` | `CIRCLE` | `CIRCLE` / `SQUARE` |
| `.avatarSize(int)` | `32` | 头像边长（逻辑像素） |
| `.title(boolean)` | `true` | 是否画标题条 |
| `.titleWidth(int)` | `-1` | 标题条宽度；`-1` 表示按容器宽度比例 |
| `.titleWidthRatio(float)` | `0.4` | 标题条宽度比例（`0 ~ 1`） |
| `.lastRowRatio(float)` | `0.6` | 末行宽度比例（`0 ~ 1`） |
| `.titleHeight(int)` | `16` | 标题条高度 |
| `.rowHeight(int)` | `14` | 文本行高 |
| `.lineGap(int)` | `10` | 头像 / 标题 / 行之间的间距 |
| `.radius(int)` | `4` | 圆角半径 |
| `.animated(boolean)` | `true` | 是否播放微光扫过动画 |
| `.animationPeriod(long)` | `1200` | 扫光周期（毫秒，最小 50） |
| `.blockColor(Color)` | 跟随主题 | 占位块底色 |
| `.highlightColor(Color)` | 跟随主题 | 微光高光色 |

同一属性多次设置时**后一次生效**；越界的数值会被截断。

## 运行时调节

`JSkeleton` 是普通的 `JComponent`，所有配置项都有 setter，改完立即重绘：

```java
skeleton.setRows(5);
skeleton.setAvatarShape(SkeletonAvatarShape.SQUARE);
skeleton.setAnimated(false);   // 关闭动画，零重绘开销
```

颜色默认跟随亮暗主题：亮色底色 `0xF0F0F0`、暗色底色 `0x333333`。

## 单独使用

`JSkeleton` 也可以脱离面板，放进任意容器：

```java
JPanel placeholder = Swinglet.panel("fill")
        .add(Swinglet.skeleton().rows(3).build(), "growx")
        .build();
```

## 演示

```bash
# 运行交互 demo（点击"刷新数据"查看骨架 → 内容切换）
./gradlew :swinglet-demo:skeletonDemo

# 无头生成截图
./gradlew :swinglet-demo:skeletonSnapshot
```

---

[← 返回组件索引](../README.md)
