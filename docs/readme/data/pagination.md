# 分页器 + JTable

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

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.model(PagedTableModel)` | 绑定分页模型 |
| `.current(int)` | 初始页码 |
| `.pageSizeOptions(int...)` | 每页条数的可选值 |
| `.showSizeChanger(boolean)` | 是否显示每页条数选择器 |
| `.showQuickJumper(boolean)` | 是否显示快速跳页 |
| `.showTotal(IntFunction<String>)` | 总数文案格式化 |
| `.onChange(PaginationChangeListener)` | 页码/每页条数变化回调 |

- `PagedTableModel` 只向 JTable 暴露当前页数据，自动完成行号映射和编辑透传。
- `JPagination.bind(paged)` 双向同步页码、每页条数和总行数。
- 源 `TableModel` 增删/修改后自动重新计算页数并刷新表格。
- 支持页码省略、上一页/下一页、每页条数选择、快速跳页和总数文案。
- 可独立使用，也可作为 JTable 底部 footer。

## 截图

![分页器](../../images/pagination.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:paginationDemo

# 无头生成截图
./gradlew :swinglet-demo:paginationSnapshot
```

---

[← 返回组件索引](../README.md)
