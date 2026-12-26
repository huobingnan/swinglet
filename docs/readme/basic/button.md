# 按钮

`ButtonBuilder` 构建原生 `JButton`，提供统一的语义变体（主操作、次操作、弱操作、危险操作、链接）
和图标支持。

```java
import buddha.swinglet.Swinglet;

import javax.swing.JButton;

JButton save = Swinglet.button("保存")
        .primary()
        .icon(saveIcon)
        .onClick(event -> saveRecord())
        .build();
```

## 语义变体

| 方法 | 用途 |
| :--- | :--- |
| `.primary()` | 主操作，强调色背景 |
| `.secondary()` | 次操作，默认描边样式 |
| `.ghost()` | 弱操作，无边框，悬停才显示背景 |
| `.danger()` | 危险操作，红色背景 |
| `.link()` | 链接样式，无边框、强调色文字 |

也可以用 `.variant(ButtonVariant)` 显式指定 `DEFAULT` / `PRIMARY` / `SECONDARY` / `GHOST` /
`DANGER` / `LINK`。

## 其他选项

- `.icon(Icon)` 设置按钮图标。
- `.onClick(Consumer<ActionEvent>)` 注册点击回调。
- 通用属性（`tooltip` / `enabled` / `font` / `foreground` / `background` / `style` 等）见
  [Builder 通用属性](../README.md#builder-通用属性)。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:run
```

---

[← 返回组件索引](../README.md)
