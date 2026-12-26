# 密码框增强

```java
import buddha.swinglet.Swinglet;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JPasswordField;

JPasswordField password = Swinglet.passwordField()
        .placeholder("请输入密码")
        .leadingIcon(new FlatSVGIcon("icons/lock.svg", 16, 16))
        .showRevealButton(true)     // 眼睛按钮，临时显示明文
        .showCapsLock(true)         // Caps Lock 提示；FlatLaf 默认开启
        .clearButton(true)
        .echoChar('●')
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.text(String)` | 初始文本 |
| `.placeholder(String)` | 占位文字 |
| `.showRevealButton(boolean)` | 是否显示明文切换按钮 |
| `.showCapsLock(boolean)` | 是否显示 Caps Lock 提示 |
| `.echoChar(char)` | 自定义回显字符 |
| `.clearButton(boolean)` | 是否显示清除按钮 |
| `.leadingIcon(Icon)` / `.trailingIcon(Icon)` | 左右图标 |
| `.leadingComponent(...)` / `.trailingComponent(...)` | 左右组件 |
| `.padding(Insets)` | 内容内边距 |
| `.selectAllOnFocus(boolean)` | 聚焦时是否全选 |
| `.editable(boolean)` | 是否可编辑 |
| `.columns(int)` / `.horizontalAlignment(int)` | 列数与文本对齐 |
| `.regex(String, String)` / `.onValidation(...)` | 正则校验 |
| `.onChange(...)` | 文本变化回调（回传 `char[]`） |
| `.onEnter(...)` | 回车键回调 |

## 说明

- 复用文本输入的全部 FlatLaf 能力：placeholder、清除按钮、前置/后置图标与组件、内边距、
  聚焦全选。
- `showRevealButton` 开启密码 reveal 按钮；`showCapsLock` 控制 Caps Lock 提示。
- `echoChar` 自定义回显字符。
- `regex` / `onValidation` 同样可用；`onChange` 回调 `char[]`，不直接暴露 String。

## 截图

![密码框增强](../../images/passwordfield.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:passwordField

# 无头生成截图
./gradlew :swinglet-demo:passwordFieldSnapshot
```

---

[← 返回组件索引](../README.md)
