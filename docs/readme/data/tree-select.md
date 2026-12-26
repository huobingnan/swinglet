# 树选择器

```java
JTreeSelect<String> treeSelect = Swinglet.treeSelect(List.of(
                TreeSelectNode.of("design", "设计")
                        .child(TreeSelectNode.of("ui", "UI 设计"))
                        .child(TreeSelectNode.of("ux", "UX 设计")),
                TreeSelectNode.of("dev", "研发")
                        .child(TreeSelectNode.of("frontend", "前端"))))
        .values(List.of("ui", "frontend"))
        .multiple(true)
        .checkable(true)
        .showSearch(true)
        .onChange((values, labels) -> { })
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.items(List<TreeSelectNode<T>>)` | 树节点数据 |
| `.values(List<T>)` | 初始选中值 |
| `.multiple(boolean)` | 是否多选 |
| `.checkable(boolean)` | 是否显示复选框（隐含多选） |
| `.showSearch(boolean)` | 是否显示搜索框 |
| `.allowClear(boolean)` | 是否允许清空 |
| `.placeholder(String)` | 占位文字 |
| `.expandAll(boolean)` | 是否默认展开全部 |
| `.disabled(Predicate<TreeSelectNode<T>>)` | 禁用节点判定 |
| `.onChange(...)` | 选中值变化回调 |

- 点击输入框打开下拉树，支持搜索过滤和路径自动展开。
- 支持单选、多选和树形复选框；`checkable(true)` 隐式开启多选。
- 复选框父节点级联选中后代；禁用节点不可选。
- 多选值以 chip 标签展示，支持清空。
- 下拉使用 owner 绑定的 `JWindow`，点击外部失焦关闭。
- 支持键盘打开/关闭，焦点边框使用主题蓝。

## 截图

![树选择器](../../images/tree-select.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:treeSelectDemo

# 无头生成截图
./gradlew :swinglet-demo:treeSelectSnapshot
```

---

[← 返回组件索引](../README.md)
