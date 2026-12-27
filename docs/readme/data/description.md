# 描述列表

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JDescription;

JDescription description = Swinglet.description()
        .title("订单详情")
        .extra(Swinglet.button("复制").ghost().build())
        .columns(3)
        .item("Product", "Cloud Database")
        .item("Billing Mode", "Prepaid")
        .item("Automatic Renewal", "YES")
        .item("Order time", "2018-04-24 18:00:00")
        .item("Usage Time", "2019-04-24 18:00:00", 2)
        .item("Status", runningLabel, 3)
        .section("Config Info")
        .item("Region", "cn-hangzhou")
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.title(String)` | 标题 |
| `.extra(Component)` | 标题右侧的操作区 |
| `.columns(int)` | 列数（默认 3） |
| `.bordered(boolean)` | 是否显示边框 |
| `.layout(DescriptionLayout)` | 标签位置（垂直/水平） |
| `.item(String, Object)` / `.item(String, Object, int)` | 添加条目，可指定跨列数 |
| `.section(String)` | 添加分组标题 |
| `.items(Collection<JDescriptionItem>)` | 批量添加 |

- 只读信息展示：多列、跨列、整行分组标题。
- 默认 3 列、带边框、标签在上；可切换无边框和 `HORIZONTAL`（标签在左）。
- 值支持字符串、`Icon` 或任意 Swing 组件，状态标签、徽章、按钮都可以直接放入。
- 标题右侧可通过 `.extra(Component)` 放操作按钮。
- 自动跟随 FlatLaf 亮暗主题。

## 截图

![描述列表](../../images/description.png)

## 值可选中复制

描述列表的值**默认可选中复制**：订单号、金额这类内容经常需要抄走，拖动即可选中，
`Ctrl/Cmd+C` 复制。

```java
JDescription description = Swinglet.description()
        .title("订单详情")
        .item("订单号", "HT-2026-00128")
        .item("金额", "￥ 128,000.00")
        .build();
```

- 字段名（左侧的 label 列）保持普通标签，不可选中。
- 图标值与自定义 `Component` 值不受影响。
- 值默认可选中意味着它们会进入 Tab 焦点顺序；需要保持原焦点顺序时：

```java
JDescription description = Swinglet.description()
        .item("订单号", "HT-2026-00128")
        .selectable(false)
        .build();
```

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:descriptionDemo

# 无头生成截图
./gradlew :swinglet-demo:descriptionSnapshot
```

---

[← 返回组件索引](../README.md)
