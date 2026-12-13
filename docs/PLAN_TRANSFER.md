# JTransfer 穿梭框规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：参考 Ant Design Transfer，实现左右双列表、搜索、全选、复选框、
> 中间移动按钮、目标 key 初始化和自定义行内容。

---

## 1. API

```java
JTransfer<String> transfer = SwingNext.transfer(List.of(
                TransferItem.of("alice", "Alice").description("产品设计师"),
                TransferItem.of("bob", "Bob").description("前端工程师"),
                TransferItem.of("carol", "Carol").description("后端工程师")))
        .targetKeys(List.of("bob"))
        .titles("待选成员", "项目成员")
        .onChange((source, target) -> System.out.println(target))
        .build();
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `targetKeys(Collection<T>)` | 初始在右侧的 key |
| `titles(String, String)` | 左右标题 |
| `showSearch(boolean)` | 是否显示搜索框，默认 true |
| `showSelectAll(boolean)` | 是否显示全选，默认 true |
| `renderer(TransferRenderer<T>)` | 自定义行内容 |
| `onChange(BiConsumer<List<T>, List<T>>)` | 左右数据变化回调 |

运行时：

```java
transfer.getSourceValues();
transfer.getTargetValues();
transfer.getTargetKeys();
transfer.getSelectedSourceKeys();
transfer.getSelectedTargetKeys();
transfer.selectSourceKeys(List.of("alice"));
transfer.moveSelectedToTarget();
transfer.moveSelectedToSource();
transfer.setTargetKeys(List.of("bob"));
transfer.setItems(items);
```

---

## 2. 数据模型

`TransferItem<T>`：

```java
TransferItem<String> item = TransferItem.of("alice", "Alice")
        .description("产品设计师")
        .disabled(false);
```

- `value`：唯一 key，按 `equals` 去重。
- `title`：主标题；未提供时使用 `String.valueOf(value)`。
- `description`：可选描述。
- `disabled`：禁用项不能被选中或移动。

`JTransfer` 用一个 `Set<T> targetKeys` 表示右侧集合；
左侧 = 全部数据 - 右侧，所以数据顺序始终按原始 `items` 顺序稳定。

---

## 3. 布局

```text
JTransfer
├── 左侧 ListPanel
│   ├── 标题 + 已选/总数
│   ├── 搜索框
│   ├── 全选
│   └── 可滚动行列表
├── 中间按钮 › / ‹（垂直堆叠）
└── 右侧 ListPanel
```

- 左右面板等宽填满。
- 行内容：复选框 + 标题 + 描述。
- 选中行使用 `List.selectionBackground` 背景。
- 空列表显示“暂无数据”；搜索无结果显示“无匹配结果”。
- 行通过组件树递归监听点击，点击复选框、标题、描述都能切换选中。

---

## 4. 选择 / 搜索 / 移动

- 选中状态用 key 集合维护，切换搜索条件后不会丢失。
- 搜索匹配标题和描述，忽略大小写。
- 全选只作用于当前可见且未禁用的项。
- 中间按钮在没有选中项时禁用。
- 移动后清空两侧选中，触发 `onChange`。
- 编程式 `setTargetKeys` / `setItems` 不触发 `onChange`。

---

## 5. 自定义渲染

```java
JTransfer<String> transfer = SwingNext.transfer(items)
        .renderer((item, selected) -> {
            JLabel label = new JLabel(item.getTitle());
            label.setForeground(selected ? Color.BLUE : Color.GRAY);
            return label;
        })
        .build();
```

复选框由组件统一绘制；自定义渲染器只负责右侧内容。

---

## 6. 测试与截图

- `JTransferTest`：初始 targetKeys 分发、选中移动、禁用项、重复 key。
- `TransferBuilderTest`：targetKeys、标题、搜索/全选配置。
- 截图：

```bash
./gradlew :swingnext-demo:transferSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:transferDemo
```

当前全量测试 **227 个全部通过**；`clean build` 通过。

---

## 7. 已知限制

- 未实现分页、虚拟滚动，大列表性能有限。
- 未实现“全部移动”按钮。
- 未实现 oneWay 模式。
- 未实现拖拽排序。
- 行内容由自定义 renderer 返回组件，未做渲染器缓存。
