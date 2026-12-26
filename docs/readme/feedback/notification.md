# 通知

```java
JNotification notification = Swinglet.notification("保存成功")
        .message("用户资料已更新")
        .success()
        .timeout(Duration.ofSeconds(4))
        .action("查看", () -> openDetails())
        .show(frame);

notification.close();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.title(String)` | 标题 |
| `.message(String)` | 正文 |
| `.type(...)` / `.info()` / `.success()` / `.warning()` / `.error()` | 类型与图标配色 |
| `.width(int)` | 卡片宽度 |
| `.timeout(Duration)` / `.timeoutMillis(long)` | 自动关闭时间，`0` 表示不自动关闭 |
| `.closeOnAction(boolean)` | 点击操作按钮后是否关闭 |
| `.action(String, Runnable)` | 操作按钮 |
| `.onClose(...)` | 关闭回调 |

- 右上角堆叠显示，不阻塞通知之外的交互。
- 支持 `info` / `success` / `warning` / `error` 四种类型图标和颜色。
- 可配置宽度、超时时间、操作按钮和 `onClose` 回调。
- 自动关闭时卡片底部显示类型色进度线。
- 关闭按钮、超时、操作关闭都会触发 `onClose`；`timeout(0)` 不自动关闭。
- 通知按窗口独立堆叠，窗口 resize 自动重新布局。

## 截图

![通知](../../images/notification.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:notificationDemo

# 无头生成截图
./gradlew :swinglet-demo:notificationSnapshot
```

---

[← 返回组件索引](../README.md)
