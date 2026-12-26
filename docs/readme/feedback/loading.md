# 全局 Loading

```java
import buddha.swinglet.Swinglet;

import java.time.Duration;

Swinglet.loading()
        .text("Loading")
        .timeout(Duration.ofSeconds(10))
        .onTimeout(() -> status.setText("加载超时"))
        .show(cardPanel);          // 只遮住目标组件

Swinglet.loading()
        .text("Loading")
        .timeout(Duration.ofSeconds(10))
        .showGlobal();             // 遮住当前活动窗口

Swinglet.loading().close();
```

- 作用于目标组件或当前活动窗口；也可 `showGlobal(window)` 指定窗口。
- 显示期间拦截鼠标、滚轮、键盘和焦点，被遮挡区域不能点击或响应快捷键。
- 支持 `.timeout(Duration)` 超时自动关闭和 `.onTimeout(...)` 回调。
- 亮暗主题自适应遮罩；2×2 圆点 + `Loading` 文本动画。
- 遮罩只覆盖目标可见区域，并跟随滚动/布局变化。

## 截图

![全局 Loading](../../images/loading.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:loadingDemo

# 无头生成截图
./gradlew :swinglet-demo:loadingSnapshot
```

---

[← 返回组件索引](../README.md)
