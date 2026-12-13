# JTreeSelect 树选择器规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：参考 Ant Design TreeSelect，实现输入框展示选中项、下拉树选择、搜索、
> 多选、树形复选框、禁用节点和清空。

---

## 1. API

```java
JTreeSelect<String> treeSelect = SwingNext.treeSelect(List.of(
                TreeSelectNode.of("design", "设计")
                        .child(TreeSelectNode.of("ui", "UI 设计"))
                        .child(TreeSelectNode.of("ux", "UX 设计")),
                TreeSelectNode.of("dev", "研发")
                        .child(TreeSelectNode.of("frontend", "前端"))
                        .child(TreeSelectNode.of("backend", "后端"))))
        .values(List.of("ui", "frontend"))
        .multiple(true)
        .checkable(true)
        .showSearch(true)
        .allowClear(true)
        .placeholder("选择角色")
        .onChange((values, labels) -> { })
        .build();
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `values(Collection<T>)` | 初始选中值 |
| `multiple(boolean)` | 多选 |
| `checkable(boolean)` | 树形复选框，隐式开启多选 |
| `showSearch(boolean)` | 下拉搜索框，默认 true |
| `allowClear(boolean)` | 清空按钮，默认 true |
| `expandAll(boolean)` | 打开时展开全部 |
| `placeholder(String)` | 占位文案 |
| `disabled(boolean)` | 禁用整个控件 |
| `onChange(BiConsumer<List<T>, List<String>>)` | 值/标签变化回调 |

运行时：

```java
treeSelect.getSelectedValues();
treeSelect.getSelectedLabels();
treeSelect.setSelectedValues(List.of("ui"));
treeSelect.setItems(nodes);
treeSelect.setMultiple(true);
treeSelect.setCheckable(true);
treeSelect.openPopup();
treeSelect.closePopup();
```

---

## 2. 数据模型

```java
TreeSelectNode<String> design = TreeSelectNode.of("design", "设计")
        .child(TreeSelectNode.of("ui", "UI 设计"))
        .child(TreeSelectNode.of("ux", "UX 设计"))
        .selectable(true)
        .disabled(false);
```

- `value`：唯一 key。
- `title`：显示文字。
- `children`：子节点。
- `disabled`：不可选中。
- `selectable`：分组节点可设为 false，只作为展开容器。

---

## 3. 下拉与搜索

- 输入框点击、空格、Enter、Alt+Down 打开下拉。
- 下拉使用 `JWindow(owner)`，不是全屏遮罩；点击窗口外部失焦关闭。
- 下拉宽度与控件一致，高度固定 320，贴近控件下方；底部空间不足时向上弹出。
- 搜索框实时过滤树：
  - 节点标题匹配时保留该节点及其全部子节点。
  - 子节点匹配时保留路径上的祖先。
  - 无结果显示“无匹配结果”。
- 搜索时自动展开结果路径。

---

## 4. 选择模式

### 单选

点击可选中节点，写入值并关闭下拉，输入框显示标题。

### 多选

点击节点切换选中，输入框展示多个标签，清空按钮可移除全部。

### 树形复选框

- `checkable(true)` 隐式开启多选。
- 点击父节点会级联选中/取消所有可选中后代。
- 点击子节点只切换该节点（父节点不自动回填）。
- 禁用节点和 `selectable(false)` 节点不可选。

---

## 5. 输入框

- 左侧选中标签/占位文字，右侧清空和下拉箭头。
- 多选标签使用浅色 chip 样式。
- 获得焦点时边框变主题蓝。
- 支持键盘打开/关闭。
- 禁用时降低交互能力并关闭下拉。

---

## 6. 测试与截图

- `JTreeSelectTest`：值/标签、单选收窄、checkable 隐式多选、清空配置。
- `TreeSelectBuilderTest`：values、multiple/checkable、搜索/清空/展开配置。
- 真实窗口探针验证下拉窗口、搜索框焦点、复选框树。
- 截图：

```bash
./gradlew :swingnext-demo:treeSelectSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:treeSelectDemo
```

当前全量测试 **227 个全部通过**；`clean build` 通过。

---

## 7. 已知限制

- 未实现 Ant 的 `treeCheckStrictly` / `SHOW_PARENT` / `SHOW_CHILD` 策略。
- 未实现异步加载（`loadData`）。
- 未实现 `maxTagCount` 折叠。
- 下拉窗口不跟随 owner 移动/缩放实时重定位。
- 树未做虚拟滚动，超大节点集性能有限。
