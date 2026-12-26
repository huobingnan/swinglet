# 标签

`LabelBuilder` 构建原生 `JLabel`，提供统一的语义变体：页面标题、区块标题、正文、辅助说明、弱化文字。

```java
import buddha.swinglet.Swinglet;

import javax.swing.JLabel;

JLabel title = Swinglet.label("订单详情")
        .title()
        .build();

JLabel hint = Swinglet.label("共 43 条记录")
        .muted()
        .build();
```

## 语义变体

| 方法 | 用途 |
| :--- | :--- |
| `.title()` | 页面标题 |
| `.subtitle()` | 区块标题 |
| `.body()` | 正文 |
| `.caption()` | 辅助说明 |
| `.muted()` | 弱化文字 |

也可以用 `.variant(LabelVariant)` 显式指定 `TITLE` / `SUBTITLE` / `BODY` / `CAPTION` / `MUTED`。

## 其他选项

- `.icon(Icon)` 设置图标。
- `.iconTextGap(int)` 设置图标与文字的间距。
- 通用属性（`tooltip` / `font` / `foreground` / `alignmentX` 等）见
  [Builder 通用属性](../README.md#builder-通用属性)。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:run
```

---

[← 返回组件索引](../README.md)
