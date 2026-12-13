# 全局 Loading 遮罩规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：一个可作用于目标组件或整个窗口的 loading 遮罩；显示期间目标不响应鼠标、
> 滚轮、键盘和焦点操作；支持超时自动关闭。

---

## 1. 场景

- 提交表单时只遮住表单区域，页面其他按钮仍可操作。
- 全局刷新/登录时遮住当前窗口，阻止重复点击和快捷键。
- 异步请求超过指定时间自动关闭，避免遮罩永久不消失。

---

## 2. API

通过 `SwingNext.loading()` 获取全局单例：

```java
SwingNext.loading()
        .text("Loading")
        .timeout(Duration.ofSeconds(10))
        .onTimeout(() -> status.setText("加载超时"))
        .show(cardPanel);
```

全局模式：

```java
SwingNext.loading()
        .text("Loading")
        .timeout(Duration.ofSeconds(10))
        .showGlobal();          // 当前活动窗口
```

指定窗口：

```java
SwingNext.loading().showGlobal(frame);
```

关闭：

```java
SwingNext.loading().close();
```

配置方法：

| 方法 | 说明 |
| :--- | :--- |
| `text(String)` | Loading 文字，默认 `Loading` |
| `accent(Color)` | 圆点和文字颜色 |
| `scrimColor(Color)` | 遮罩颜色；null 跟随亮暗主题 |
| `timeout(Duration)` / `timeoutMillis(long)` | 自动关闭时间，0 表示不超时 |
| `onTimeout(Runnable)` | 超时且已自动关闭后的回调 |
| `show(Component)` | 作用于目标组件 |
| `showGlobal()` / `showGlobal(Window)` | 作用于活动窗口/指定窗口 |
| `close()` | 手动关闭 |
| `isLoading()` / `isGlobal()` / `getTarget()` | 状态查询 |

方法应在 EDT 上调用。

---

## 3. 显示位置

### 目标组件

- 叠加到目标所在根窗口的 `JLayeredPane`，层级 `DRAG_LAYER`。
- 只覆盖目标组件的 **可见区域**，目标外的组件不受影响。
- 每 40ms 更新一次 bounds，跟随滚动、布局变化和窗口移动。
- 目标隐藏、移出可视区域或窗口关闭时自动关闭。

### 全局

- 覆盖当前活动窗口的整个 `JLayeredPane`。
- 没有活动窗口时回退到第一个可见 `Frame`/`Dialog`。
- 也可显式传入 `Window`。

---

## 4. 事件拦截

### 鼠标

- 遮罩自身位于最上层，命中区域内所有鼠标事件都落在遮罩上。
- 遮罩无子组件、无交互监听，点击不会穿透。
- 鼠标滚轮事件在遮罩上被消费。

### 键盘与焦点

- 遮罩 `setFocusable(true)`，显示后请求焦点。
- 安装 `KeyEventDispatcher`：
  - 目标模式：焦点在目标或目标子组件、或遮罩本身时，消费按键。
  - 全局模式：焦点在同一窗口内时，消费所有按键。
- 监听 `KeyboardFocusManager` 的 `focusOwner`：
  - 如果焦点进入被阻止区域，异步拉回遮罩。
- 因此 Tab 切换、Space/Enter、窗口级快捷键都不会传递到被遮挡内容。
- 关闭后如果原焦点组件仍显示，恢复焦点。

### 焦点恢复

- 显示前记录 `focusOwner`。
- 关闭（手动/超时）后恢复。
- 关闭时先移除 key dispatcher/focus listener，再恢复焦点，避免被自己的拦截器拦截。

---

## 5. 超时

- 使用一次性 Swing `Timer`。
- 超时后先关闭遮罩，再调用 `onTimeout`。
- 手动 `close()` 会取消超时计时器，不触发 `onTimeout`。
- 重复 `show(...)` 会先关闭旧遮罩。
- 超时回调在 EDT 上执行。
- 关闭时主动把旧遮罩区域标脏并 `paintImmediately`，避免某些 LAF/层级组合下
  圆点和文字残影要等窗口重绘才消失。

---

## 6. 视觉

- 无子组件，遮罩自身绘制：
  - 半透明 scrim。
  - 2×2 四点 loading 动画。
  - 中央 `Loading` 文本。
- 亮色主题默认白色半透明遮罩；暗色主题默认黑色半透明遮罩。
- 目标区域较小时自动隐藏文字，只保留圆点。
- 圆点使用正弦相位错开明暗和缩放，Timer 40ms 更新。
- 无超时/网络状态信息，只负责“正在加载”的视觉语义。

---

## 7. 测试与截图

- `JLoadingTest`：文字/主色/遮罩/超时配置、零超时、隐藏目标 no-op、无窗口全局 no-op、可访问性角色。
- 真实窗口手工/探针验证：
  - 目标 loading 显示期间点击目标无响应。
  - 键盘 Space 不触发目标按钮。
  - 超时后遮罩自动移除，目标恢复点击。
- 截图：

```bash
./gradlew :swingnext-demo:loadingSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:loadingDemo
```

当前全量测试 **183 个全部通过**；`clean build` 通过。

---

## 8. 已知限制

- 全局模式只覆盖**当前活动窗口**，不覆盖应用其他窗口；需要多窗口遮罩时可分别调用 `showGlobal(window)`。
- 原生弹出层（如系统菜单、Tooltip 窗口）位于 Swing 层级之上，无法被该遮罩覆盖。
- 遮挡不适用于 AWT  heavyweight 组件（如部分 Canvas/JOGL 组件）。
- 不提供加载进度百分比；需要进度时建议配合进度条组件。
- 方法要求 EDT 调用。
