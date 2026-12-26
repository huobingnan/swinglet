# 文本输入增强

`TextFieldBuilder` 提供 FlatLaf 的前置/后置能力、数字输入和正则校验，底层仍是原生 `JTextField`。

```java
import buddha.swinglet.Swinglet;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JTextField;

JTextField search = Swinglet.textField()
        .placeholder("搜索组件、文档…")
        .leadingIcon(new FlatSVGIcon("icons/search.svg", 16, 16))
        .trailingComponent(Swinglet.button("搜索").ghost())
        .clearButton(true)
        .padding(6, 4, 6, 4)
        .selectAllOnFocus(true)
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.text(String)` | 初始文本 |
| `.placeholder(String)` | 占位文字 |
| `.clearButton(boolean)` | 是否显示清除按钮 |
| `.leadingIcon(Icon)` / `.trailingIcon(Icon)` | 输入框内左右图标 |
| `.leadingComponent(...)` / `.trailingComponent(...)` | 输入框内左右组件，可直接传 Builder |
| `.padding(Insets)` | 内容内边距 |
| `.selectAllOnFocus(boolean)` | 聚焦时是否全选 |
| `.editable(boolean)` | 是否可编辑 |
| `.columns(int)` | 列数（多行文本） |
| `.horizontalAlignment(int)` | 文本水平对齐 |
| `.onChange(...)` | 文本变化回调 |
| `.onEnter(...)` | 回车键回调 |

- 同一侧的图标与组件互斥，后调用的生效；清除按钮可与后置组件共存。

## 数字输入

```java
JTextField quantity = Swinglet.textField()
        .number(false)          // 整数，不允许负号
        .trailingComponent(Swinglet.label("个").muted())
        .build();

JTextField price = Swinglet.textField()
        .number(2)              // 最多两位小数，允许负号
        .leadingComponent(Swinglet.label("￥").muted())
        .build();
```

- `number()`：整数，允许负号；`number(maxFractionDigits)`：小数。
- `number(maxFractionDigits, allowNegative)`：完整控制小数位和负号。
- 编辑时通过 `DocumentFilter` 过滤，只接受数字、负号和小数点；不支持千分位，
  被拒绝的编辑保留原内容。

## 正则校验

```java
JTextField phone = Swinglet.textField()
        .placeholder("11 位手机号")
        .regex("1\\d{10}", "请输入 11 位手机号")
        .onValidation(valid -> submit.setEnabled(valid))  // submit 为表单提交按钮
        .build();
```

- 完整匹配；文本变化时立即校验，空文本视为通过。
- 不匹配时切换为 1px 错误色边框，不叠加 FlatLaf 的粗 outline 环；聚焦时焦点环同色，
  总粗细与普通聚焦一致。
- tooltip 与可访问描述同步为错误提示；恢复匹配后还原原样式和提示。
- `onValidation` 只在文本变化时回调，构建时不回调。

## 截图

![文本输入增强](../../images/textfield.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:textField

# 无头生成截图
./gradlew :swinglet-demo:textFieldSnapshot
```

---

[← 返回组件索引](../README.md)
