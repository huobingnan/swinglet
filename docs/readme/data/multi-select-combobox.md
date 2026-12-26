# 多选 ComboBox

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JMultiSelectComboBox;

JMultiSelectComboBox<User> combo = Swinglet.multiSelectComboBox(users)
        .itemText(User::name)
        .placeholder("选择用户")
        .searchable(true)
        .disabledPredicate(User::disabled)
        .onSelectionChange(selected -> status.setText(selected.size() + " 个用户"))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.items(Collection<E>)` | 选项数据 |
| `.selectedItems(...)` | 初始选中项 |
| `.itemText(Function<E, String>)` | 选项文本提取 |
| `.placeholder(String)` | 占位文字 |
| `.searchable(boolean)` | 是否可搜索 |
| `.selectAllVisible(boolean)` / `.invertVisible(boolean)` | 全选/反选当前可见项 |
| `.clearable(boolean)` | 是否可清空 |
| `.disabledPredicate(Predicate<E>)` | 禁用项判定 |
| `.popupHeight(int)` | popup 高度 |
| `.onSelectionChange(Consumer<List<E>>)` | 选择变化回调 |

- 勾选立即生效；popup 内搜索、全选/反选/清空、禁用项。
- 摘要：0 项 placeholder；1 项名称；2 项 `A, B`；3+ 项 `A, B +N`。
- 选择变化通过 `onSelectionChange` 在 EDT 回调；需要跨组件通信时由视图 `post` 事件。

## 截图

![多选字段](../../images/multiselect-field.png)

![多选 popup](../../images/multiselect-popup.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:multiSelectComboBox

# 无头生成截图
./gradlew :swinglet-demo:multiSelectComboBoxSnapshot
```

---

[← 返回组件索引](../README.md)
