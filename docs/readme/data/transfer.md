# 穿梭框

```java
JTransfer<String> transfer = Swinglet.transfer(List.of(
                TransferItem.of("alice", "Alice").description("产品设计师"),
                TransferItem.of("bob", "Bob").description("前端工程师"),
                TransferItem.of("carol", "Carol").description("后端工程师")))
        .targetKeys(List.of("bob"))
        .titles("待选成员", "项目成员")
        .onChange((source, target) -> System.out.println(target))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.items(Collection<TransferItem<T>>)` | 穿梭项数据 |
| `.item(...)` | 单个添加穿梭项 |
| `.targetKeys(Collection<T>)` | 初始化右侧数据 |
| `.titles(String, String)` | 左右标题 |
| `.showSearch(boolean)` | 是否显示搜索框 |
| `.showSelectAll(boolean)` | 是否显示全选 |
| `.renderer(...)` | 自定义行内容 |
| `.onChange(BiConsumer<...>)` | 移动后的左右两侧值 |

- 左右双列表，中间 `›` / `‹` 移动选中项。
- 支持搜索、全选、禁用项和空状态。
- 选中状态按 key 维护，切换搜索条件不丢失。
- 支持 `targetKeys(...)` 初始化右侧数据。
- 支持 `renderer(...)` 自定义行内容，复选框由组件统一绘制。
- `onChange` 在移动后返回左右两侧的值列表。

## 截图

![穿梭框](../../images/transfer.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:transferDemo

# 无头生成截图
./gradlew :swinglet-demo:transferSnapshot
```

---

[← 返回组件索引](../README.md)
