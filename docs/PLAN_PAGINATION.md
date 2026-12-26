# JPagination 分页器规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：参考 Ant Design Pagination，实现总数、页码省略、上一页/下一页、
> 每页条数切换、快速跳页，并可直接绑定 JTable。

---

## 1. JTable 集成

```java
PagedTableModel paged = new PagedTableModel(sourceModel, 8);
JTable table = new JTable(paged);

JPagination pagination = Swinglet.pagination(paged)
        .pageSizeOptions(8, 16, 24)
        .showSizeChanger(true)
        .showQuickJumper(true)
        .showTotal(total -> "共 " + total + " 条")
        .onChange((page, size) -> status.setText(page + "/" + size))
        .build();
```

`PagedTableModel` 负责：

- 行号映射：当前页第 `row` 行 → 源模型第 `(page-1)*pageSize + row` 行
- 只暴露当前页 `getRowCount()`
- `getValueAt` / `setValueAt` / `isCellEditable` 透传
- 源 `TableModel` 增删/修改后重新计算总行数、页码边界，并通知 JPagination
- `setPage` / `setPageSize` 触发表格刷新

`JPagination.bind(paged)` 之后，页码、每页条数、总行数双向同步。

---

## 2. 独立分页

```java
JPagination pagination = Swinglet.pagination()
        .total(128)
        .current(4)
        .pageSize(10)
        .pageSizeOptions(10, 20, 50)
        .showSizeChanger(true)
        .showQuickJumper(true)
        .showTotal(total -> "共 " + total + " 条")
        .onChange((page, size) -> { })
        .build();
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `total(int)` | 总条数 |
| `current(int)` | 当前页 |
| `pageSize(int)` | 每页条数 |
| `pageSizeOptions(int...)` | 每页条数选项 |
| `showSizeChanger(boolean)` | 显示每页条数选择器 |
| `showQuickJumper(boolean)` | 显示快速跳页 |
| `showTotal(IntFunction<String>)` | 自定义总数文案 |
| `onChange(PaginationChangeListener)` | 页码/每页条数回调 |
| `model(PagedTableModel)` | 绑定分页表格模型 |

---

## 3. 页码规则

- 总页数 ≤ 7：全部显示。
- 当前页靠前：`1 2 3 4 5 … last`
- 当前页靠后：`1 … last-4 last-3 last-2 last-1 last`
- 当前页在中间：`1 … current-1 current current+1 … last`
- 当前页使用主题蓝加粗。
- 上一页/下一页在边界禁用。
- 总数 0 时仍显示第 1 页。

---

## 4. 每页条数 / 跳页

- 每页条数选择器使用 `JComboBox<Integer>`，默认选项 `10/20/50/100`。
- 绑定模型时，模型当前 pageSize 会自动补进选项。
- 修改每页条数会重置到第 1 页。
- 快速跳页输入框按 Enter 跳转；非法输入恢复当前页。

---

## 5. 布局

```text
[共 128 条] [‹] [1] [2] [3] [4] [5] [..] [10] [›] [10 v] 条/页 [跳至] [__] 页
```

- 使用 FlowLayout 左对齐，可作为表格 footer 或独立控件。
- 背景透明，跟随 FlatLaf 亮暗主题。
- 页码按钮 borderless，当前页蓝色加粗。

---

## 6. 测试与截图

- `PagedTableModelTest`：当前页行数、页码映射、编辑透传、源模型变化。
- `JPaginationTest`：页数、边界、与分页模型双向绑定。
- `PaginationBuilderTest`：独立分页、绑定分页、配置。
- `TableBuilderTest` / `PagedTableBuilderTest`：表格外观与跨页排序。
- 截图：

```bash
./gradlew :swinglet-demo:paginationSnapshot
```

- demo：

```bash
./gradlew :swinglet-demo:paginationDemo
```

当前全量测试 **269 个全部通过**；`clean build` 通过。

---

## 7. 表格 Builder 与跨页排序（2026-12-27 补充）

新增两个 Builder，把“表格 + 分页”这一常用场景收进 Builder 体系：

| Builder | 产出 | 说明 |
| :--- | :--- | :--- |
| `Swinglet.table(model)` | `JTable` | 纯表格，自带 FlatLaf 外观默认值与常用开关 |
| `Swinglet.pagedTable(model)` | `JPagedTable` | 表格 + 滚动区 + 分页条一体，默认开启跨页排序 |

### 7.1 模型链路

```text
源 TableModel
   └─ TableRowSorter（真正的排序，作用于全部数据）
        └─ SortedTableModel（把排序视图包装成 TableModel）
             └─ PagedTableModel（只暴露当前页）
                  └─ JTable
```

排序器必须装在**源模型**上：若直接给 JTable 挂排序器，排序只会发生在当前页的 10 行里，
翻页后顺序就乱了——这是分页表格最常见的错误。

表格侧挂的是 `CrossPageRowSorter`：`RowSorter` 的行映射保持恒等（不做页内重排），
排序键与 `toggleSortOrder` 全部转发给源排序器。因此表头点击、FlatLaf 原生排序箭头
都保持原生行为，而排序结果始终是全局的。排序后自动回到第 1 页。

### 7.2 FlatLaf 表格外观

Builder 通过 FlatLaf 的 `style` 客户端属性下发外观，默认值在前、用户 `style(...)` 在后
（后者优先，不会被默认值覆盖）：

| 能力 | style 键 | 默认 |
| :--- | :--- | :--- |
| 行高 | `rowHeight` | 36 |
| 横向分隔线 | `showHorizontalLines` | true |
| 竖向网格线 | `showVerticalLines` | false |
| 圆角选中 | `selectionArc` | 8 |
| 选中配色 | `selectionBackground` / `selectionForeground` | 主题默认 |

FlatLaf 3.8 的单元格内边距只有全局 `Table.cellMargins`，没有 per-table 方案，
因此没有提供 `cellPadding` 选项。

### 7.3 测试

- `TableBuilderTest`：默认外观、用户 style 覆盖、`rows(...)` 构造模型、自定义选项。
- `PagedTableBuilderTest`：组合件装配、分页与模型同步、跨页排序、表头点击排序、关闭排序。

### 7.4 demo 与截图

```bash
./gradlew :swinglet-demo:tableDemo        # 表格：行高/竖线/圆角选中实时切换
./gradlew :swinglet-demo:paginationDemo    # 分页表格：跨页排序
./gradlew :swinglet-demo:tableSnapshot    # → build/table.png
./gradlew :swinglet-demo:paginationSnapshot # → build/pagination.png
```

无头环境下滚动区的表头不会绘制，`DemoTablePanel` 把表头单独放进面板，保证截图可见。

---

## 8. 已知限制

- 未实现 Ant 的 simple 模式。
- 未实现服务端分页模式（当前适用于客户端全量数据）。
- 过滤（RowFilter）尚未封装；排序已支持跨页。
- 单元格内边距没有 per-table 方案（FlatLaf 3.8 限制）。
- 页码文案和“条/页”“跳至”暂未做国际化。
- 页码按钮最多显示 7 个位置（含省略号）。
