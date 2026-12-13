# JMessage 轻量消息规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：窗口顶部居中的轻量操作反馈消息，支持类型图标、自动消失、加载态和手动关闭。

---

## 1. API

```java
JMessage message = SwingNext.message("This is a success message")
        .success()
        .duration(Duration.ofSeconds(3))
        .show(frame);

message.close();
```

类型快捷方法：

```java
SwingNext.message("提示").info().show(frame);
SwingNext.message("成功").success().show(frame);
SwingNext.message("警告").warning().show(frame);
SwingNext.message("失败").error().show(frame);
SwingNext.message("Loading...").loading().show(frame);
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `info()` / `success()` / `warning()` / `error()` / `loading()` | 类型 |
| `duration(Duration)` / `durationMillis(long)` | 展示时长，默认 3000ms；0 常驻 |
| `onClose(Runnable)` | 关闭回调 |
| `show()` / `show(Component)` / `show(Window)` | 显示位置 |

---

## 2. 视觉

- 顶部居中，距顶部 16px，消息之间 8px。
- 卡片宽度由文本决定，最大文本宽度 420px；长文本自动换行。
- 左侧类型图标 + 右侧文字。
- 圆角、1px 边框、轻阴影，跟随亮暗主题。
- 没有标题、操作按钮和进度条，保持轻量。
- 卡片只占自身区域，不阻塞其他操作。

---

## 3. 堆叠与生命周期

- 每个窗口独立消息栈，新消息追加在底部。
- 窗口 resize 时重新居中布局。
- 关闭后主动重绘旧区域，避免残影。
- 默认 3 秒后自动关闭；`duration(0)` 不自动关闭。
- `JMessage.close()` 可手动关闭，`onClose` 只执行一次。
- 消息不抢焦点，不改变当前焦点。

---

## 4. 类型图标

- `INFO`：蓝色感叹号
- `SUCCESS`：绿色对勾
- `WARNING`：橙色感叹号
- `ERROR`：红色叉
- `LOADING`：蓝色旋转弧，50ms 更新一次

---

## 5. 测试与截图

- `JMessageTest`：配置、关闭回调只执行一次、类型颜色。
- `MessageBuilderTest`：类型/文本/时长、零时长。
- 截图：

```bash
./gradlew :swingnext-demo:messageSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:messageDemo
```

当前全量测试 **203 个全部通过**；`clean build` 通过。

---

## 6. 已知限制

- 只支持顶部居中，未提供位置配置。
- 没有进入/退出动画，也没有悬停暂停。
- 不支持操作按钮和标题（复杂通知请用 JNotification）。
- 没有最大数量限制。
- 消息栈按窗口独立管理。
