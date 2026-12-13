# JDrawer 抽屉规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：从窗口上/右/下/左滑入的抽屉，支持遮罩、Esc、遮罩点击关闭、任意内容和底部操作区。

---

## 1. API

```java
JDrawer drawer = SwingNext.drawer(content)
        .title("订单详情")
        .description("右侧抽屉")
        .placement(DrawerPlacement.RIGHT)
        .size(380)
        .footer(actions)
        .closeOnMaskClick(true)
        .closeOnEscape(true)
        .onClose(() -> status.setText("已关闭"))
        .build();

drawer.open(frame);
drawer.close();
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `title(String)` / `description(String)` | 标题与描述 |
| `placement(DrawerPlacement)` | TOP / RIGHT / BOTTOM / LEFT |
| `size(int)` | 左右是宽度，上下是高度；默认 380，最小 200 |
| `content(JComponent)` | 抽屉内容 |
| `footer(JComponent)` | 底部操作区 |
| `closeOnMaskClick(boolean)` | 点击遮罩关闭，默认 true |
| `closeOnEscape(boolean)` | Esc 关闭，默认 true |
| `animated(boolean)` | 滑入/滑出动画，默认 true |
| `onOpen(Runnable)` / `onClose(Runnable)` | 生命周期回调 |

运行时：

```java
drawer.open();          // 当前活动窗口
drawer.open(frame);
drawer.open(panel);
drawer.close();
drawer.isOpen();
drawer.setContent(...);
drawer.setFooter(...);
```

---

## 2. 布局

```text
JDrawer (JPanel, BorderLayout)
├── header      标题 / 描述 / 关闭按钮
├── body        JScrollPane + 内容，内边距 16
└── footer      可选操作区，顶部边框
```

- `TOP` / `BOTTOM`：占满窗口宽度，高度为 `size`。
- `LEFT` / `RIGHT`：占满窗口高度，宽度为 `size`。
- 内边缘绘制 1px 主题边框。
- 标题加粗，描述使用弱化色。
- 内容自动滚动。

---

## 3. 遮罩与动画

- 遮罩覆盖整个 `JLayeredPane`，绘制 80 alpha 黑色。
- 遮罩层 `POPUP_LAYER+50`，抽屉层 `+1`，位于普通内容和 Popover 之上、通知/Loading 之下。
- 抽屉从对应边缘滑入，180ms 缓出；关闭时滑出。
- 点击遮罩（可配置）关闭。
- 窗口 resize 时重新计算遮罩和抽屉 bounds，并 `revalidate` 抽屉内容，
  保证窗口变高/变宽后 body 跟随膨胀。
- 关闭后主动重绘旧区域，避免残影。

---

## 4. 键盘与焦点

- Esc 关闭（可配置），绑定在 root pane。
- 打开后焦点进入内容第一个可聚焦组件或关闭按钮。
- 焦点监听：焦点离开抽屉时拉回，避免 Tab 到遮罩后的内容。
- 关闭后恢复打开前的焦点组件。
- 遮罩拦截鼠标点击。

---

## 5. 测试与截图

- `JDrawerTest`：配置、尺寸下限、未打开关闭 no-op、组件结构。
- `DrawerBuilderTest`：属性、footer、非法尺寸。
- 真实窗口手工/探针验证：滑入、滑出、遮罩遮挡、关闭恢复。
- 截图：

```bash
./gradlew :swingnext-demo:drawerSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:drawerDemo
```

当前全量测试 **203 个全部通过**；`clean build` 通过。

---

## 6. 已知限制

- 不支持拖拽调整抽屉尺寸。
- 内容为 `JScrollPane` 时会嵌套一层滚动容器。
- 标题/描述不自动换行，超长文字可能被裁剪。
- 动画通过位置插值实现，没有透明度/阴影动画。
- 遮罩不跨窗口；每个窗口独立抽屉。
