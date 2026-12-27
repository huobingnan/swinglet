# 文本域

`TextAreaBuilder` 构建 `JTextAreaPane`：带滚动的多行文本区，内部仍然是原生 `JTextArea`。

**滚动是内置的** —— 内容超出可视高度时出现纵向滚动条，不必自己套一层 `JScrollPane`。

![文本域](../../images/textarea.png)

## 基本用法

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JTextAreaPane;

JTextAreaPane area = Swinglet.textArea("在这里记录会议纪要…")
        .rows(6)
        .maxLength(200)
        .onChange(text -> counter.setText(text.length() + " 字"))
        .build();

area.getText();        // 文本读写便捷方法
area.getTextArea();   // 原生 JTextArea，需要原生能力时直接用
```

## 选项

| 方法 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `.text(String)` | `""` | 初始文本 |
| `.rows(int)` | `4` | 可视行数；autoSize 时同时是最大行数 |
| `.columns(int)` | `0` | 列数；`0` 表示不限制 |
| `.lineWrap(boolean)` | `true` | 自动换行（**原生默认是关闭**，这里默认开启） |
| `.wrapStyleWord(boolean)` | `true` | 按单词换行 |
| `.tabSize(int)` | `8` | 制表符宽度（字符数） |
| `.editable(boolean)` | `true` | 是否可编辑 |
| `.readOnly(boolean)` | `false` | 只读：不可编辑，但可选中复制；优先于 `editable` |
| `.maxLength(int)` | `0` | 最大字符数，超出的编辑被拒绝；`0` 表示不限 |
| `.monospace(boolean)` | `false` | 等宽字体（保留字号与字形） |
| `.autoSize(boolean)` | `false` | 随内容增高，超过 `rows` 后出现滚动条 |
| `.tabInsertsTab(boolean)` | `true` | Tab 插入制表符而不是切换焦点 |
| `.onChange(Consumer<String>)` | — | 文本变化回调 |
| `.regex(String[, String])` / `.onValidation(...)` | — | 正则校验 |

通用属性（字体、前景色、背景、提示、启用状态等）会**同时**作用到内部文本区，
所以 `.font(...)` 改的是真正显示文字的那一层。

## 自动高度

```java
JTextAreaPane area = Swinglet.textArea()
        .rows(4)
        .autoSize(true)
        .build();
```

- 内容变多时文本区跟着长高，最多到 `rows` 行；
- 超过 `rows` 后不再增长，纵向滚动条出现；
- 折行后的视觉行数按字体度量估算，与实际渲染可能相差一行。

## 只读模式

```java
JTextAreaPane area = Swinglet.textArea("只读内容")
        .rows(3)
        .readOnly(true)
        .build();
```

- 不可编辑，但内容仍然可以被选中、复制；
- 外观与 `enabled(false)` 的禁用态区分：只读态保留输入框底色；
- 只读模式下 Tab 键继续切换焦点。

## 等宽字体

```java
JTextAreaPane code = Swinglet.textArea("public class Demo { ... }")
        .rows(6)
        .monospace(true)
        .build();
```

只改字体族，保留当前字号与字形。

## Tab 插入制表符

默认开启：Tab 键在文本区里插入制表符，而不是把焦点移走；关闭后恢复默认的焦点切换。

```java
JTextAreaPane area = Swinglet.textArea()
        .tabInsertsTab(false)
        .build();
```

## 长度限制

```java
JTextAreaPane area = Swinglet.textArea()
        .maxLength(200)
        .build();
```

超出上限的插入 / 替换会被整次拒绝（删除不受限），配合 `onChange` 可以做实时计数。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:textAreaDemo

# 无头生成截图
./gradlew :swinglet-demo:textAreaSnapshot
```

---

[← 返回组件索引](../README.md)
