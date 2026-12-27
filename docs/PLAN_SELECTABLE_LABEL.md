# 可选中标签规划与实现

> 状态：**P0 已落地（2026-12-27）**。
>
> 目标：让标签的文本可以**用鼠标划选**并**复制**（Ctrl/Cmd+C），同时保留 `JLabel` 类型、
> 图标、语义变体、tooltip 等既有能力；描述列表的值同样支持。

---

## 1. 场景

- 订单号、合同号、金额、链接这类「看一眼要抄走」的内容。
- 描述列表里的字段值（最常需要复制的场景）。
- 只读展示：内容不能改，但要能选中复制。

---

## 2. API

### 2.1 标签选项

```java
JLabel label = Swinglet.label("订单号 12345")
        .selectable(true)
        .onCopy(text -> toast.show("已复制"))
        .build();
```

| 方法 | 默认 | 说明 |
| :--- | :--- | :--- |
| `.selectable(boolean)` | `false` | 文本可选中复制；开启时构建 `JSelectableLabel` |
| `.onCopy(Consumer<String>)` | — | 复制成功回调，参数为被复制的文本 |

`build()` 的返回类型仍是 `JLabel`（`JSelectableLabel` 是其子类），**不破坏既有代码**。

### 2.2 组件：`component/JSelectableLabel.java`

```java
public class JSelectableLabel extends JLabel {

    public int getSelectionStart();     // 无选区时 -1
    public int getSelectionEnd();
    public String getSelectedText();    // 无选区时 ""
    public boolean hasSelection();
    public void selectAll();
    public void clearSelection();

    public boolean copySelection();     // 复制选区；无选区时复制全文；失败返回 false
    public void setClipboard(Clipboard clipboard);   // 可注入（测试 / 自定义）
    public void addCopyListener(Consumer<String> listener);

    public static final String COPY_ACTION = "swinglet.copySelection";
    public static final String SELECT_ALL_ACTION = "swinglet.selectAll";
}
```

交互：

- 鼠标按下 → 定位字符、请求焦点、开始拖选；拖动 → 实时更新选区；抬起 → 结束。
- 双击 → 选词（字母 / 数字 / 下划线为一个词，CJK 单字成词）；三击 → 全选。
- `Ctrl/Cmd+C` → 复制选区（没有选区时复制全文）；`Ctrl/Cmd+A` → 全选。
- 光标是文本光标（I-beam）；组件 `focusable`，可以获得键盘焦点。
- 剪贴板不可用或被占用时 `copySelection()` 返回 `false`，不抛异常。

### 2.3 描述列表

```java
JDescription description = Swinglet.description()
        .item("订单号", "HT-2026-00128")
        .selectable(true)   // 默认就是 true
        .build();
```

- 字符串值使用 `JSelectableLabel`；图标值与自定义 `Component` 值不受影响。
- 字段名（label 列）保持普通标签。
- **副作用**：默认可选中意味着值会进入 Tab 焦点顺序，需要保持原焦点顺序时用
  `.selectable(false)`。

---

## 3. 关键实现

### 3.1 文字区域精确定位（核心技术点）

JDK 17 的 `SwingUtilities.layoutCompoundLabel(...)` 是 **public static**，与 LAF 绘制文字
用的是同一套算法（`BasicLabelUI` → `SwingUtilities.layoutCompoundLabel`，
`FlatLabelUI` 继承 `BasicLabelUI`）：

```java
Rectangle viewR = new Rectangle(insets.left, insets.top,
        getWidth() - insets.left - insets.right,
        getHeight() - insets.top - insets.bottom);
Rectangle iconR = new Rectangle();
Rectangle textR = new Rectangle();
SwingUtilities.layoutCompoundLabel(this, fm, text, icon,
        getVerticalAlignment(), getHorizontalAlignment(),
        getVerticalTextPosition(), getHorizontalTextPosition(),
        viewR, iconR, textR, getIconTextGap());
```

得到的 `textR` 就是 LAF 实际绘制文字的位置（基线 = `textR.y + fm.getAscent()`），因此
**选区高亮与鼠标命中始终和真实渲染对齐**，不需要复刻 `BasicLabelUI` 的对齐算法，也不会
随图标、对齐方式、字体变化而漂移。

### 3.2 选区绘制

`JLabel` 默认是 opaque 的，LAF 会先画自己的背景，所以选区底色会盖住文字。绘制顺序：

1. `super.paintComponent(g)` —— LAF 画背景、图标、文字；
2. 画选区底色：半透明 LAF 选区色（`TextField.selectionBackground` → `Table.selectionBackground`
   → 兜底 `0x3399FF`，alpha = 120）；
3. 用标签自身的字体与前景色**重绘选中文字**（`drawString(substring, textR.x + x1, textR.y + ascent)`），
   保证文字清晰可读；禁用态用 `Label.disabledForeground`。

### 3.3 命中检测

- 用 `FontMetrics.stringWidth(prefix)` 逐字符累加，取字符中点判定 —— 与绘制宽度口径一致。
- 选区矩形：`x1 = stringWidth(text[0,start))`、`x2 = stringWidth(text[0,end))`。

### 3.4 剪贴板

- 默认使用系统剪贴板，仅在真正复制时获取；headless 下捕获 `HeadlessException`。
- `setClipboard(Clipboard)` 可注入任意剪贴板（测试用 `new Clipboard("test")`，headless 可用）。

---

## 4. 类型归属

| 类型 | 位置 | 职责 |
| :--- | :--- | :--- |
| `JSelectableLabel` | `component` | 可选中标签：选区状态、命中检测、选区绘制、复制 |
| `LabelBuilder#selectable/onCopy` | `builder` | 构建期配置 |
| `DescriptionBuilder#selectable` | `builder` | 描述列表值的可选中开关 |
| `JDescription` | `component` | 按开关创建可选中的值标签 |

依赖方向不变：`component` 不 import `builder`。

---

## 5. 测试与截图

- `JSelectableLabelTest`：拖动划选、双击选词、三击全选、全选/清除、复制到剪贴板、
  无选区时复制全文、剪贴板失败返回 false、复制回调、快捷键绑定、选区高亮像素、
  HTML 文本不支持划选、文本变化清除选区、可聚焦与文本光标。
- `LabelBuilderTest`：`selectable(true)` 仍是 `JLabel`；普通标签不受影响；`onCopy` 已挂载。
- `DescriptionBuilderTest`：值默认可选中；`.selectable(false)` 恢复普通标签。
- 截图：

```bash
./gradlew :swinglet-demo:selectableLabelSnapshot
```

- demo：

```bash
./gradlew :swinglet-demo:selectableLabelDemo
```

---

## 6. 已知限制

- HTML 文本（`<html>…`）的字符定位不适用，不支持划选（仍可复制全文）。
- 只支持单行文本；标签本身不会换行，和 `JLabel` 的行为一致。
- 不提供右键菜单，不做富文本选区，也不做跨组件选区。
- 没有自定义焦点指示（FlatLaf 不给 `JLabel` 画焦点环），选中高亮即焦点反馈。
- 描述列表的值默认可选中 → 进入 Tab 焦点顺序，可用 `.selectable(false)` 关闭。

---

## 7. 已确认决策

| 决策 | 结果 |
| :--- | :--- |
| 交互形态 | **鼠标划选 + Ctrl/Cmd+C**（选区高亮、Ctrl+A 全选、双击选词） |
| 实现载体 | **`JSelectableLabel extends JLabel`**：保留 JLabel 类型与图标/变体，自绘选区 |
| 覆盖范围 | `LabelBuilder` 增加选项 + **描述列表的值也支持** |
