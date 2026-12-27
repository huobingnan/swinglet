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

## 可选中复制

开启 `.selectable(true)` 后，标签文本可以划选并复制 —— 组件仍然是原生 `JLabel`，
图标、语义变体、tooltip 都不受影响。

```java
JLabel orderNo = Swinglet.label("订单号 12345")
        .selectable(true)
        .onCopy(text -> toast.show("已复制"))
        .build();
```

![可选中标签](../../images/selectable-label.png)

| 交互 | 行为 |
| :--- | :--- |
| 鼠标拖动 | 划选文字，选区有半透明高亮 |
| 双击 | 选中一个词（CJK 单字成词） |
| 三击 | 全选 |
| `Ctrl/Cmd+C` | 复制选区；没有选区时复制全文 |
| `Ctrl/Cmd+A` | 全选 |

- 文字位置用 `SwingUtilities.layoutCompoundLabel` 计算，与 LAF 实际绘制文字的位置一致，
  因此选区高亮和鼠标命中的位置始终对齐（图标、居中对齐同样准确）。
- 复制成功会触发 `.onCopy(...)` 回调，便于提示「已复制」。
- **限制**：HTML 文本（`<html>…`）不支持划选（字符定位不适用），仍可复制全文。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:selectableLabelDemo

# 无头生成截图
./gradlew :swinglet-demo:selectableLabelSnapshot
```

---

[← 返回组件索引](../README.md)
