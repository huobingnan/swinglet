# 文本域规划与实现

> 状态：**P0 已落地（2026-12-27）**。
>
> 目标：把原生 `JTextArea` 纳入 swinglet 的 Builder 体系 —— 统一的 `Swinglet.textArea()`
> 入口、通用组件属性，以及多行文本特有的能力（行数、换行、只读、最大长度、等宽字体、
> 自动高度、Tab 插入制表符）。

---

## 1. 场景

- 表单里的备注、留言、评论等多行输入。
- 日志 / 片段 / 代码片段的只读展示。
- 刷新或加载中时需要一块固定高度的多行区域。

---

## 2. API

### 2.1 统一工厂

```java
public static TextAreaBuilder textArea();
public static TextAreaBuilder textArea(String text);
```

### 2.2 构建产物

**滚动内置**：文本超出可视高度时出现纵向滚动条，使用方不必自己套 `JScrollPane`。

产物是 `JTextAreaPane extends JScrollPane`，内部仍然是**原生 `JTextArea`**：

```java
JTextAreaPane area = Swinglet.textArea("初始文本")
        .rows(6)
        .maxLength(200)
        .onChange(text -> counter.setText(text.length() + " 字"))
        .build();

area.getText();        // 文本读写便捷方法
area.getTextArea();   // 原生 JTextArea
```

| 方法 | 说明 |
| :--- | :--- |
| `getTextArea()` | 内部原生 `JTextArea`（视口视图） |
| `getText()` / `setText(String)` | 文本读写；`setText(null)` 按空串处理 |
| `getRows()` / `setRows(int)` | 可视行数（autoSize 时同时是上限） |
| `getMaxRows()` | autoSize 下的最大行数 |
| `isAutoSize()` / `setAutoSize(boolean)` | 自动高度 |
| `isReadOnly()` / `setReadOnly(boolean)` | 只读模式 |
| `isMonospace()` / `setMonospace(boolean)` | 等宽字体 |
| `isTabInsertsTab()` / `setTabInsertsTab(boolean)` | Tab 插入制表符 |
| `getMaxLength()` / `setMaxLength(int)` | 最大长度限制 |

### 2.3 Builder 选项

`TextAreaBuilder extends ComponentBuilder<JTextAreaPane, TextAreaBuilder>`：

| 方法 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `.text(String)` | `""` | 初始文本 |
| `.rows(int)` | `4` | 可视行数；autoSize 时是最大行数；必须 > 0 |
| `.columns(int)` | `0` | 列数；`0` 表示不限制 |
| `.lineWrap(boolean)` | `true` | 自动换行（**原生默认是关闭**，这里默认开启） |
| `.wrapStyleWord(boolean)` | `true` | 按单词换行 |
| `.tabSize(int)` | `8` | 制表符宽度（字符数），必须 >= 1 |
| `.editable(boolean)` | `true` | 是否可编辑 |
| `.readOnly(boolean)` | `false` | 只读：不可编辑，但可选中复制；优先于 `editable` |
| `.maxLength(int)` | `0` | 最大字符数，超出的编辑被拒绝；`0` 表示不限 |
| `.monospace(boolean)` | `false` | 等宽字体（保留字号与字形） |
| `.autoSize(boolean)` | `false` | 随内容增高，超过 `rows` 后出现滚动条 |
| `.tabInsertsTab(boolean)` | `true` | Tab 插入制表符而不是切换焦点 |
| `.onChange(Consumer<String>)` | — | 文本变化回调 |
| `.regex(String[, String])` / `.onValidation(Consumer<Boolean>)` | — | 正则校验（与文本框同款 UX） |

通用属性（`ComponentBuilder`）全部可用：`font` / `foreground` / `background` / `tooltip` /
`enabled` / `border` / `preferredSize` / `style` / `clientProperty` 等。

> **属性转发**：`JTextAreaPane` 覆写了 `setFont` / `setForeground` / `setBackground` /
> `setToolTipText` / `setEnabled`，这些通用属性会**同时**作用到内部文本区，
> 因此 `.font(...)` 改的是真正显示文字的那一层，而不是外层滚动容器。

---

## 3. 关键实现

### 3.1 自动高度（autoSize）

文本变化时重新计算需要的行数，并写回 `JTextArea#setRows`：

1. 按换行符把文本拆成**逻辑行**；
2. 开启自动换行且已知可用宽度（视口宽度）时，按字体度量估算每行折行后的**视觉行数**；
   可用宽度未知（尚未布局）时只按逻辑行计数；
3. 行数钳制在 `[1, rows]`，写入文本区并 `revalidate()`；
4. 内容超过 `rows` 后行数停在上限，纵向滚动条出现。

> 早期实现尝试过用 `JTextArea` 的视图测量（`getRootView(...).getPreferredSpan(Y_AXIS)`），
> 但视图在文档变化后并不会立即更新，测到的行数是陈旧值，因此改为上面的确定性算法。

### 3.2 只读模式

`readOnly(true)` → 文本区 `setEditable(false)`：不可编辑，但内容仍可被选中复制，
外观与 `enabled(false)` 的禁用态区分。

FlatLaf 会把**不可编辑**文本区的背景换成面板底色，因此这里在切换时保留原底色，
让只读态看起来仍然是一个文本区。

只读模式下不劫持 Tab 键，Tab 继续切换焦点。

### 3.3 Tab 插入制表符

`tabInsertsTab(true)`（默认）时：文本区禁用焦点遍历键，并把 `VK_TAB` 绑定到
"插入 `\t`" 动作；关闭该选项或进入只读态时恢复焦点遍历。

### 3.4 等宽字体

`monospace(true)` 只改字体族为 `Font.MONOSPACED`，保留当前字号与字形；关闭时还原原字体族。

### 3.5 最大长度

`maxLength(n)` 通过 `DocumentFilter` 限制：会让文档长度超过上限的插入 / 替换**整次拒绝**，
删除不受限。过滤器是 `JTextAreaPane` 的私有实现（组件的私有运行时依赖，
`component` 不能反向依赖 `builder`）。

### 3.6 正则校验

`RegexValidation` 的字段类型由 `JTextField` 放宽为 `JTextComponent`，
`TextFieldBuilder` / `PasswordFieldBuilder` / `TextAreaBuilder` 共用同一套错误样式与回调约定。

---

## 4. 类型归属

| 类型 | 位置 | 职责 |
| :--- | :--- | :--- |
| `JTextAreaPane` | `component` | 带滚动的文本区：内部原生 `JTextArea` + 属性转发 + autoSize / 只读 / 等宽 / Tab / 长度 |
| `TextAreaBuilder` | `builder` | 构建期配置，产出 `JTextAreaPane` |
| `Swinglet.textArea(...)` | `swinglet-all` | 统一工厂 |

---

## 5. 测试与截图

- `JTextAreaPaneTest`：视口视图、文本读写、autoSize 行数变化与上限、只读、等宽、
  Tab 行为、长度上限、通用属性转发。
- `TextAreaBuilderTest`：默认值、非法参数、行数列数、换行与制表符、只读、等宽、
  长度上限、autoSize、`onChange`、`regex` 校验、通用属性转发、Builder 一次性语义。
- `SwingletFacadeTest`：`Swinglet.textArea(...)` 工厂。
- 截图：

```bash
./gradlew :swinglet-demo:textAreaSnapshot
```

- demo：

```bash
./gradlew :swinglet-demo:textAreaDemo
```

---

## 6. 已知限制

- 不做占位文字：FlatLaf 3.8 的 `FlatTextAreaUI` 不支持 `PLACEHOLDER_TEXT`（只有
  `JTextField` / `JPasswordField` 支持），因此没有自绘占位。
- 不做字符计数（`showCount`）与计数 UI。
- autoSize 的折行估算按字体度量近似，与实际渲染可能相差一行。
- 不做富文本、语法高亮、撤销重做增强。
- 滚动是内置行为，产物恒为滚动容器，没有"不滚动"的开关。

---

## 7. 已确认决策

| 决策 | 结果 |
| :--- | :--- |
| 构建产物与滚动 | **Builder 内置滚动**：产物是滚动容器（内含原生 `JTextArea`） |
| 占位文字 | **不做** |
| 长度与计数 | **只做 maxLength** |
| 额外增强 | Tab 插入制表符、等宽字体、只读模式、自动高度 autoSize |
