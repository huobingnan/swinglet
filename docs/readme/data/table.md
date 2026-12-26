# 表格 / 分页表格

```java
// 纯表格：自带 FlatLaf 表格外观（行高、横向分隔线、圆角选中）
JTable table = Swinglet.table(sourceModel)
        .rowHeight(40)
        .horizontalLines(true)
        .roundedSelection(true)
        .build();

// 分页表格：表格 + 滚动区 + 分页条一体，默认开启跨页排序
JPagedTable paged = Swinglet.pagedTable(sourceModel)
        .pageSize(8)
        .pageSizeOptions(8, 16, 24)
        .showSizeChanger(true)
        .showQuickJumper(true)
        .showTotal(total -> "共 " + total + " 条")
        .table(t -> t.rowHeight(32))
        .build();

paged.getTable();      // JTable
paged.getPagination(); // JPagination
paged.getPagedModel(); // PagedTableModel
```

## TableBuilder 选项

| 方法 | 说明 |
| :--- | :--- |
| `.model(TableModel)` | 设置数据模型 |
| `.rows(Object[][], String[])` | 用二维数组 + 列名构造模型 |
| `.rowHeight(int)` | 行高 |
| `.verticalLines(boolean)` | 是否显示竖向网格线 |
| `.horizontalLines(boolean)` | 是否显示横向网格线 |
| `.roundedSelection(boolean)` | 选中行是否圆角高亮 |
| `.selectionColors(Color, Color)` | 自定义选中背景/前景色 |
| `.fillsViewportHeight(boolean)` | 表格是否填满视口高度 |
| `.autoResizeMode(int)` | 列宽自适应模式（`JTable.AUTO_RESIZE_*`） |
| `.selectionMode(int)` | 选择模式（`ListSelectionModel.*`） |
| `.autoCreateRowSorter(boolean)` | 是否自动创建行排序器 |

## PagedTableBuilder 选项

| 方法 | 说明 |
| :--- | :--- |
| `.model(TableModel)` | 设置源数据模型 |
| `.pageSize(int)` | 每页条数 |
| `.pageSizeOptions(int...)` | 每页条数的可选值 |
| `.showSizeChanger(boolean)` | 是否显示每页条数选择器 |
| `.showQuickJumper(boolean)` | 是否显示快速跳页 |
| `.showTotal(IntFunction<String>)` | 总数文案格式化 |
| `.onChange(PaginationChangeListener)` | 页码/每页条数变化回调 |
| `.sortable(boolean)` | 是否开启跨页排序（默认开启） |
| `.table(Consumer<TableBuilder>)` | 配置内嵌表格，复用 `TableBuilder` 全部选项 |

## 说明

- **跨页排序**：排序器装在源模型上，点击表头排序作用于全部数据，翻页后顺序保持一致，
  不会出现"只排了当前页"的经典问题；排序后自动回到第 1 页。
- FlatLaf 外观全部通过 FlatLaf 的 `style` 客户端属性下发（`rowHeight`、`showHorizontalLines`、
  `showVerticalLines`、`selectionArc`），用户自己写的 `style(...)` 优先级更高，不会被默认值覆盖。
- 表格样式通过 `.table(t -> ...)` 复用 `TableBuilder`，不需要重复一份选项。
- 单元格内边距在 FlatLaf 3.8 只有全局 `Table.cellMargins`，没有 per-table 方案，
  因此未提供 `cellPadding` 选项；其余外观都可以用 `style(...)` 自行追加。

## 截图

![表格](../../images/table.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:tableDemo

# 无头生成截图
./gradlew :swinglet-demo:tableSnapshot
```

---

[← 返回组件索引](../README.md)
