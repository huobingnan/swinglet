# 多选 ComboBox 规划与实现

> 状态：已实现 · 2026-12-12
>
> 已确认：`JMultiSelectComboBox`、摘要文本、勾选立即生效、`JPanel` 叶子控件、搜索/全选/清空/禁用项、几百条规模。

---

## 1. 目标

1. 提供一个可多选的下拉选择组件，支持勾选、搜索、全选/清空。
2. 风格与现有 FlatLaf 界面一致，支持暗色主题和禁用态。
3. 通过 `SwingNext` 单一工厂 + Builder 创建，遵守现有 `ComponentBuilder` / `build()` 约定。
4. 提供键盘操作、选中项监听和可测试的模型逻辑。
5. 组件本身是 `JPanel`，可嵌入 `JEventPanel` 视图。

---

## 2. 现状与约束

### 2.1 为什么不能直接改 `JComboBox`

- `JComboBox` 的内部模型是**单选**的（`selectedItem` / `selectedIndex`）。
- 下拉列表由 `ComboBoxUI` 控制，改成“点击不关闭 + 多选状态”需要侵入 UI 委托，跨 LAF 很脆弱。
- SwingX 的 `JXComboBox` 增强了渲染、高亮和字符串匹配，但**仍然是单选**，不适合作为多选基类。
- 把 `JList` 直接放进 ComboBox popup 也会和 `ComboBoxUI` 的选中/关闭逻辑冲突。

结论：**自研一个轻量组合组件，不复用 `JComboBox` 的 popup/selection 机制。**

### 2.2 项目现有能力

| 现有能力 | 复用方式 |
| :--- | :--- |
| `ComponentBuilder` | Builder 继承它，复用 name/tooltip/font/背景/边框/customize |
| `SwingNext` 单一工厂 | 新增 `SwingNext.multiSelectComboBox(...)` |
| FlatLaf | 弹层、列表、复选框、边框、焦点色统一使用 UI 默认值 |
| `JEventPanel` | 组件放在视图中；视图可以监听选择变化后 `post` 事件 |
| SwingX | 可选使用 `JXList` 做过滤/排序；首版用普通 `JList` 即可 |

---

## 3. 方案对比

| 方案 | 优点 | 缺点 | 结论 |
| :--- | :--- | :--- | :--- |
| A. 继承 `JComboBox` 改多选 | 可赋值给 `JComboBox` | 要重写 UI/模型/popup，跨 LAF 脆弱 | 不推荐 |
| B. 包装 `JXComboBox` | 复用 SwingX | SwingX 本身单选，仍要重写 popup | 不推荐 |
| C. `JList` 内嵌在面板里 | 简单 | 不是下拉交互，占空间 | 不推荐 |
| D. 自研 `JPanel` + `JPopupMenu` + checkbox `JList` | 可控、FlatLaf 友好、易测试 | popup 焦点/定位需要处理 | **推荐** |
| E. 自研 `JPanel` + `JWindow`/`PopupFactory` | 焦点和内容完全可控 | 定位/焦点/生命周期代码更多 | 备选 |

首版推荐 **D**；如果搜索框在 `JPopupMenu` 里无法稳定获得焦点，再切换到 E。

---

## 4. 推荐设计

### 4.1 类结构

```
buddha.swingnext.component
├── JMultiSelectComboBox<E>           // 公开组件，extends JPanel
├── MultiSelectPopup<E>               // 包内可见：搜索 + 列表 + 底部操作
├── MultiSelectModel<E>               // 包内可见：items/selected/filter 纯逻辑
└── CheckListRenderer<E>              // 包内可见：复选框行渲染

buddha.swingnext.builder
└── MultiSelectComboBoxBuilder<E>     // Builder
```

- `JMultiSelectComboBox` 负责字段展示、打开/关闭 popup、对外 API。
- `MultiSelectPopup` 负责搜索、列表、全选/清空、键盘。
- `MultiSelectModel` 不依赖 Swing，方便单测。
- 渲染器只负责画复选框行，不持有交互状态。

### 4.2 对外 API 草案

```java
JMultiSelectComboBox<User> combo = SwingNext.multiSelectComboBox(users)
        .itemText(User::name)
        .placeholder("选择用户")
        .searchable(true)
        .selectAllVisible(true)
        .onSelectionChange(selected ->
                status.setText(selected.size() + " 个用户"))
        .build();
```

组件方法：

```java
List<E> getItems();
void setItems(Collection<E> items);

List<E> getSelectedItems();            // 按 items 顺序返回不可变列表
void setSelectedItems(Collection<E> items);
void selectAll();
void invertSelection();
void clearSelection();

void addSelectionListener(Consumer<List<E>> listener);
void removeSelectionListener(Consumer<List<E>> listener);

void showPopup();
void hidePopup();
boolean isPopupVisible();

void setPlaceholder(String placeholder);
void setSearchable(boolean searchable);
```

Builder 方法：

```java
items(Collection<E>)
itemText(Function<? super E, String>)
selectedItems(Collection<E>)
placeholder(String)
searchable(boolean)
selectAllVisible(boolean)
invertVisible(boolean)
clearable(boolean)
popupHeight(int)
maxSelected(int)                    // 可选
disabledPredicate(Predicate<? super E>) // 可选
onSelectionChange(Consumer<List<E>>)
```

### 4.3 字段展示（不展开时）

- 一个 `JPanel` 外壳：左边摘要文本，右边清除按钮 + 下拉箭头。
- 选中摘要：
  - 0 项：placeholder（弱化色）
  - 1 项：`itemText(item)`
  - 2 项：`A, B`
  - 3+ 项：`A, B +N`（tooltip 展示完整列表）
  - tooltip 展示完整选中项
- 空值时隐藏清除按钮，避免误触。
- 焦点态：画 FlatLaf 的 focus border/outline。
- 禁用态：弱化文字和箭头，禁止打开 popup。
- 高度跟随字体，默认约 30–34px；不使用 `JButton` 伪装，避免按钮内边距和 pressed 状态干扰。

### 4.4 弹层

`JPopupMenu` + 内容面板：

```
┌──────────────────────────────┐
│ [搜索/过滤…]                  │
├──────────────────────────────┤
│ ☑ Alice                       │
│ ☐ Bob                         │
│ ☑ Carol                       │
│ ...（滚动）                    │
├──────────────────────────────┤
│ [全选] [反选] [清空]    [完成] │
└──────────────────────────────┘
```

- 宽度至少与字段一致，最大高度约 320px；空间不足时向上弹出。
- 搜索框过滤 `itemText`，大小写不敏感；空结果显示“无匹配项”。
- 行渲染：复选框 + 文本（可选图标），选中态来自模型，不依赖 `JList` 的选中索引。
- 点击行切换勾选，popup 保持打开；点击“完成”/外部/Esc 关闭。
- 全选/清空默认作用于**当前筛选结果**，避免搜索时误操作全部数据。
- 列表只做单选高亮用于键盘焦点，实际多选状态由模型维护。

### 4.5 选择模型

- `items` 使用 `List<E>` 保存显示顺序；建议去重（按 `equals`）。
- `selected` 使用 `LinkedHashSet<E>` 维护成员关系。
- `getSelectedItems()` 按 `items` 顺序返回，保证展示稳定。
- `setSelectedItems` 忽略不在 items 中的元素。
- 重复 item 的语义：首版按 `equals` 去重，避免同一项出现两次。
- `itemText` 默认 `String.valueOf(item)`，允许业务自定义。
- 所有 UI 变更在 EDT 上执行；listener 也在 EDT 回调。

### 4.6 键盘与焦点

| 按键 | 行为 |
| :--- | :--- |
| `Space` / `Enter` / `Alt+Down`（字段） | 打开 popup |
| `Esc` | 关闭 popup，焦点回到字段 |
| `Up/Down` | 在列表中移动键盘焦点行 |
| `Space` / `Enter`（列表） | 切换当前行勾选 |
| `Ctrl+A` | 全选当前筛选结果 |
| 输入字符（搜索框） | 过滤列表 |
| `Tab` | 关闭 popup，按正常焦点顺序移动 |

- 字段本身 `focusable`，画 focus border。
- popup 打开时优先聚焦搜索框；没有搜索框时聚焦列表。
- popup 关闭后恢复字段焦点。
- 需要验证 `JPopupMenu` 内 `JTextField` 在 macOS/Windows 上的焦点行为；不稳定则改用 `JWindow`/`PopupFactory`。

### 4.7 事件与 EventBus

- 组件本身是**叶子控件**，推荐 `extends JPanel`，不继承 `JEventPanel`，避免每个下拉框都注册 EventBus。
- 选中变化通过 `Consumer<List<E>>` 回调和 `PropertyChangeSupport` 通知。
- 视图需要跨组件通信时：

```java
combo.onSelectionChange(selected ->
        userPanel.post(new UsersSelectedEvent(selected)));
```

- 如果确实希望组件自己发 EventBus 事件，可以后续加 `eventBus(boolean)` 选项或让组件继承 `JEventPanel`（不推荐默认）。

### 4.8 样式

- 字段：使用 `TextField.background` / `TextField.border` / `Component.focusColor` / `Component.borderColor`。
- 箭头：优先 `UIManager.getIcon("ComboBox.arrowIcon")`，没有则用简单字符。
- popup：使用 `PopupMenu.border` / `List.selectionBackground` / `List.selectionForeground`。
- 复选框：使用 FlatLaf `JCheckBox` 渲染，保留暗色主题适配。
- 错误态：后续可复用 FlatLaf `JComponent.outline` 的 error/warning 颜色。

### 4.9 测试与 demo

- `MultiSelectModelTest`：去重、选中、过滤、全选/清空、未知项、顺序。
- `JMultiSelectComboBoxTest`：
  - builder/factory/generic 推断；
  - `setItems` / `setSelectedItems` / listener（EDT）；
  - 搜索过滤（直接测试 popup 模型）；
  - select all/clear；
  - 禁用/最大选择（若实现）；
  - 字段摘要文本。
- popup 在无头环境不 `show()`，只渲染内容面板做视觉快照。
- `MultiSelectComboBoxDemo`：用户/角色示例，展示字段和打开后的 popup 截图。
- Gradle 任务：`multiSelectComboBox`、`multiSelectComboBoxSnapshot`。

---

## 5. 里程碑

| 阶段 | 内容 | 验收 |
| :--- | :--- | :--- |
| **M0** ✅ | `MultiSelectModel` + 字段 + popup + 复选框 + 搜索 + 全选/清空 + 禁用项 + 立即生效 | 可多选、搜索、键盘操作；单测通过 |
| **M1** | 标签/Chips 展示、OK/Cancel 模式、最大选择、EventBus 选项 | 按反馈 |
| **M2** | 分组、自定义值、远程/懒加载、虚拟化 | 按反馈 |

---

## 6. 风险

| 风险 | 影响 | 对策 |
| :--- | :--- | :--- |
| `JPopupMenu` 内搜索框焦点不稳定 | 无法输入搜索 | 先做焦点冒烟；必要时切 `JWindow`/`PopupFactory` |
| 用户期望它可赋值给 `JComboBox` | API 不兼容 | 明确它是自定义 JPanel；如必须兼容再评估继承 `JComboBox` |
| 大列表过滤性能 | 输入卡顿 | 首版重建模型；大列表用 `RowFilter`/防抖 |
| 弹层定位/HiDPI/多屏 | 位置偏移 | 用屏幕可视区域计算，向上翻转；多屏截图验证 |
| 选中项顺序/重复值 | 显示不一致 | items 去重；按 items 顺序返回 |
| 暗色主题/禁用态 | 视觉割裂 | 全部颜色取 UIManager；demo 亮暗主题各跑一遍 |
| 与 EventBus 的边界 | 组件过度耦合 | 叶子组件只发 listener；由视图决定是否 post |

---

## 7. 已确认决策

| 决策 | 结果 |
| :--- | :--- |
| 类名 | **`JMultiSelectComboBox<E>`** |
| 字段展示 | **摘要文本**：0 项 placeholder，1 项 itemText，2 项 `A, B`，3+ 项 `A, B +N`；tooltip 展示完整列表 |
| 生效方式 | **勾选立即生效**；popup 保持打开，外部点击/Esc/“完成”关闭 |
| 基类 | **`JPanel` 叶子控件**，不继承 `JEventPanel`，不自动发 EventBus 事件 |
| 选择通知 | `onSelectionChange(Consumer<List<E>>)`，回调在 EDT |
| MVP 功能 | **搜索/过滤、全选/反选/清空、禁用项** |
| 数据规模 | **几百条以内**；首版不做虚拟化 |
| 兼容性 | 不继承 `JComboBox`，不保证赋值给 `JComboBox` |
| 总线边界 | 视图监听选择变化后自行 `post` 事件 |

## 8. 实现顺序与文件清单

1. **`MultiSelectModel<E>`**（包内）
   - items 去重、selected 成员、filter、selectAll/反选/clear、disabled 判断。
   - 纯 Java，无 Swing 依赖，先写单测。
2. **`JMultiSelectComboBox<E> extends JPanel`**
   - 字段：summary label、clear button、arrow button、focus border、placeholder、disabled 样式。
   - 方法：`getItems/setItems`、`getSelectedItems/setSelectedItems`、
     `selectAll/clearSelection`、`showPopup/hidePopup`、`onSelectionChange`。
3. **`MultiSelectPopup<E>`**
   - `JPopupMenu` + 搜索框 + `JList` + footer（全选/清空/完成）。
   - 复选框 renderer；禁用项灰色；空结果提示；宽度/高度/向上翻转。
4. **`MultiSelectComboBoxBuilder<E>` + `SwingNext.multiSelectComboBox(...)`**
   - `items`、`itemText`、`selectedItems`、`placeholder`、`searchable`、
     `selectAllVisible`、`invertVisible`、`clearable`、`popupHeight`、`disabledPredicate`、
     `onSelectionChange`。
5. **测试与 demo**
   - `MultiSelectModelTest`、`JMultiSelectComboBoxTest`；
   - `MultiSelectComboBoxDemo` + 无头截图；
   - README / 本规划更新。

预计新增文件：

```
buddha/swingnext/component/
├── JMultiSelectComboBox.java
├── MultiSelectPopup.java
├── MultiSelectModel.java
└── CheckListRenderer.java

buddha/swingnext/builder/
└── MultiSelectComboBoxBuilder.java
```

工厂方法：

```java
public static <E> MultiSelectComboBoxBuilder<E> multiSelectComboBox() { ... }
public static <E> MultiSelectComboBoxBuilder<E> multiSelectComboBox(Collection<E> items) { ... }
```

## 9. 风险与后续

- `JPopupMenu` 内搜索框焦点需要先冒烟；不稳定则换 `JWindow`/`PopupFactory`。
- 禁用项与全选/清空：全选跳过 disabled；清空清除全部已选（包括 disabled 的已选项）。
- 后续可加 Chips、OK/Cancel、最大选择、分组、虚拟化、EventBus 选项。


---

## 10. 实现记录

### 已落地

- `JMultiSelectComboBox<E>`：摘要字段、清除/展开按钮、焦点边框、禁用态、placeholder。
- `MultiSelectModel<E>`：items 去重、selected、filter、全选/清空、disabled。
- `MultiSelectPopup<E>`：搜索框、复选框 `JList`、全选/反选/清空/完成、空结果、向上翻转。
- `CheckListRenderer<E>`：复选框行渲染、禁用态。
- `MultiSelectComboBoxBuilder<E>` + `SwingNext.multiSelectComboBox()`。
- `MultiSelectComboBoxDemo` + `multiSelectComboBoxSnapshot`。

### 验证

- 新增 24 个用例（`MultiSelectModelTest` 11 + `JMultiSelectComboBoxTest` 13）；当前总计 **73 个测试全部通过**。
- `./gradlew build` 通过。
- 截图：
  - `docs/images/multiselect-field.png`
  - `docs/images/multiselect-popup.png`

运行：

```bash
./gradlew :swingnext-demo:multiSelectComboBox
./gradlew :swingnext-demo:multiSelectComboBoxSnapshot
```

### 待真实窗口确认

- `JPopupMenu` 里的搜索框焦点在 macOS/Windows 上还需要真实窗口验证；无头截图只能验证布局。
- 如果发现焦点无法落到搜索框，后续把 popup 换成 `JWindow`/`PopupFactory`，组件 API 不变。
- 弹层跟随窗口移动/多屏定位目前是基础实现，后续按实际使用情况增强。
