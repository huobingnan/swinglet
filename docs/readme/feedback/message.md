# 轻量消息

```java
JMessage message = Swinglet.message("This is a success message")
        .success()
        .duration(Duration.ofSeconds(3))
        .show(frame);

message.close();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.type(...)` / `.info()` / `.success()` / `.warning()` / `.error()` / `.loading()` | 类型与图标 |
| `.duration(Duration)` / `.durationMillis(long)` | 自动消失时间，`0` 表示常驻 |
| `.onClose(...)` | 关闭回调 |

- 顶部居中堆叠，不阻塞其他操作。
- `info` / `success` / `warning` / `error` / `loading` 五种类型。
- 默认 3 秒自动消失；`duration(0)` 常驻，可手动 `close()`。
- 文字自动换行；加载态图标持续旋转。
- 不抢焦点，不包含标题和操作按钮；复杂通知请用 `JNotification`。

## 截图

![轻量消息](../../images/message.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:messageDemo

# 无头生成截图
./gradlew :swinglet-demo:messageSnapshot
```

---

[← 返回组件索引](../README.md)
