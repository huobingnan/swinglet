# JNotification 通知规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：在当前窗口右上角显示非阻塞通知卡片，支持类型、标题、正文、操作按钮、
> 自动关闭、进度提示和手动关闭。

---

## 1. API

```java
JNotification notification = SwingNext.notification("保存成功")
        .message("用户资料已更新")
        .success()
        .timeout(Duration.ofSeconds(4))
        .action("查看", () -> openDetails())
        .show(frame);

notification.close();
```

类型快捷方法：

```java
SwingNext.notification("提示").info().show(frame);
SwingNext.notification("成功").success().show(frame);
SwingNext.notification("警告").warning().show(frame);
SwingNext.notification("失败").error().show(frame);
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `title(String)` / `message(String)` | 标题与正文 |
| `info()` / `success()` / `warning()` / `error()` | 类型 |
| `width(int)` | 卡片宽度，默认 360 |
| `timeout(Duration)` / `timeoutMillis(long)` | 自动关闭时间，0 为不关闭 |
| `action(String, Runnable)` | 操作按钮 |
| `closeOnAction(boolean)` | 操作后是否关闭，默认 true |
| `onClose(Runnable)` | 关闭回调 |
| `show()` / `show(Component)` / `show(Window)` | 显示位置 |

---

## 2. 视觉

- 卡片宽 360，右上角 16px 边距，卡片之间 10px 间距。
- 类型图标：info / success / warning / error，颜色区分。
- 标题加粗；正文弱化色、自动换行。
- 右上角关闭按钮；可选操作按钮。
- 自动关闭时底部显示类型色进度线。
- 卡片圆角、1px 边框、轻阴影，跟随亮暗主题。
- 卡片只占自身区域，不阻塞窗口其他组件。

---

## 3. 堆叠与窗口

- 每个 `JLayeredPane` 有独立通知栈；不同窗口互不影响。
- 新通知插入栈顶，旧通知向下移动。
- 卡片直接叠加在 `JLayeredPane` 上，不使用全屏遮挡层，因此通知之外仍可点击。
- 窗口 resize 时重新布局卡片。
- 通知关闭后主动重绘旧区域并清理空栈监听器。

---

## 4. 自动关闭

- 使用 50ms Swing Timer 更新剩余时间和进度线。
- `timeout=0` 时不创建计时器。
- 关闭后停止计时器，`onClose` 只执行一次。
- 进度线宽度按剩余时间比例绘制。
- 暂不支持鼠标悬停暂停。

---

## 5. 操作与关闭

```java
SwingNext.notification("同步失败")
        .message("请检查网络后重试")
        .error()
        .action("重试", this::retry)
        .closeOnAction(true)
        .onClose(() -> log.info("notification closed"))
        .show(frame);
```

- 操作按钮使用类型色；点击后执行回调。
- `closeOnAction` 决定是否自动关闭。
- 关闭按钮、超时、操作关闭都会触发 `onClose`。
- `JNotification.close()` 可手动关闭。

---

## 6. 测试与截图

- `JNotificationTest`：配置、关闭回调只执行一次、类型颜色。
- `NotificationBuilderTest`：类型/消息/宽度/超时、非法宽度。
- 截图：

```bash
./gradlew :swingnext-demo:notificationSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:notificationDemo
```

当前全量测试 **214 个全部通过**；`clean build` 通过。

---

## 7. 已知限制

- 只支持右上角，未提供位置配置。
- 没有进入/退出动画，也没有悬停暂停。
- 只支持一个操作按钮。
- 没有最大数量限制；大量通知可能超出窗口高度。
- 通知栈按窗口管理，不跨窗口合并。
