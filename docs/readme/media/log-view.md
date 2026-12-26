# 日志视图

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JLogView;
import buddha.swinglet.component.LogLevel;
import buddha.swinglet.component.ProcessLogPump;

import java.util.concurrent.CompletableFuture;

JLogView log = Swinglet.logView()
        .maxLines(5000)
        .wrap(true)
        .build();
log.appendLine("服务启动", LogLevel.INFO);
log.append("\u001B[1;33m警告内容\u001B[0m\n", LogLevel.WARN);

Process process = new ProcessBuilder("git", "status").start();
ProcessLogPump pump = ProcessLogPump.attach(process, log);
CompletableFuture.allOf(pump.completion(), process.onExit())
        .thenRun(() -> Swinglet.onEdt(() ->
                log.appendLine("进程已退出，退出码 " + process.exitValue(), LogLevel.INFO)));
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.text(String)` | 初始文本 |
| `.maxLines(int)` | 最多保留行数 |
| `.wrap(boolean)` | 是否自动换行 |
| `.following(boolean)` | 是否自动跟随最新日志 |
| `.appendLine(String, LogLevel)` | 追加一行 |
| `.append(String, LogLevel)` | 追加文本 |

- 只读但可选择复制，支持从任意线程追加文本、ANSI SGR 颜色、等级着色、回车进度覆写和换行开关。
- 只保留最近 `maxLines` 行；默认跟随最新日志，向上滚动后暂停并显示“回到底部”。
- `JLogView` 不依赖进程或日志框架；`ProcessLogPump` 是独立的 `ProcessBuilder` 适配器，
  标准输出以 INFO、错误输出以 ERROR 转发，不负责启动或销毁进程。
- 可用 `ProcessLogPump.attach(process, log, charset)` 指定字符集；需要严格合并流顺序时，
  可使用 `ProcessBuilder.redirectErrorStream(true)`。

## 截图

![日志视图](../../images/logview.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:logViewDemo

# 无头生成截图
./gradlew :swinglet-demo:logViewSnapshot
```

---

[← 返回组件索引](../README.md)
