# JDescription 只读描述列表规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：为详情页、订单信息、配置信息等只读场景提供表格式描述列表。

---

## 1. 设计参考

Ant Design Descriptions 的核心能力：

- 标题 + 右侧附加操作。
- 多列布局，标签与内容成组显示。
- `bordered` 表格样式和无边框样式。
- 标签在上（vertical）或标签在左（horizontal）。
- 单项跨列和整行分组标题。
- 值可以是文本，也可以是任意自定义组件。

Swing 侧使用 MigLayout 构建行列，不引入 `JTable`，便于放任意 Swing 组件、跟随主题和响应尺寸变化。

---

## 2. 视觉

默认：3 列、带边框、标签在上、内容在下。

```text
订单详情                                        复制
┌──────────────┬──────────────┬──────────────┐
│ Product      │ Billing Mode │ Automatic... │
│ Cloud DB     │ Prepaid      │ YES          │
├──────────────┼──────────────┴──────────────┤
│ Order time   │ Usage Time                  │
│ 2018-...     │ 2019-...                    │
├──────────────┴─────────────────────────────┤
│ Status                                     │
│ ● Running                                  │
├──────────────┬──────────────┬──────────────┤
│ Negotiated   │ Discount     │ Receipts     │
│ $80.00       │ $20.00       │ $60.00       │
├──────────────┴──────────────┴──────────────┤
│ Config Info                                │
├──────────────┬──────────────┬──────────────┤
│ Region       │ Instance     │ Storage      │
└──────────────┴──────────────┴──────────────┘
```

- 标签使用弱化色、小一号字体。
- 内容使用正文色。
- 表头标题加粗；右侧可放按钮。
- 边框使用主题的 `Component.borderColor`；暗色主题自动切换为深灰。
- 单元格内边距 12×14。

---

## 3. 布局算法

1. 按 `columns` 把 items 顺序放入行。
2. 每项有 `span`；放不下时换行。
3. `section` 强制独占一行，并把前后未满的行切开。
4. 每行用占位单元格补齐列数，保证竖向边框对齐。
5. 带边框时：
   - 外框画上、左边。
   - 每个单元格画下、右边。
   - 跨列单元格的右边框落在跨列结束处。
6. 无边框时去掉所有线，只在行之间增加间距。

---

## 4. API

```java
JDescription description = SwingNext.description()
        .title("订单详情")
        .extra(SwingNext.button("复制").ghost().build())
        .columns(3)
        .bordered(true)
        .layout(DescriptionLayout.VERTICAL)
        .item("Product", "Cloud Database")
        .item("Billing Mode", "Prepaid")
        .item("Automatic Renewal", "YES")
        .item("Usage Time", "2019-04-24 18:00:00", 2)
        .item("Status", runningLabel, 3)
        .section("Config Info")
        .item("Region", "cn-hangzhou")
        .build();
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `title(String)` | 标题 |
| `extra(Component)` | 标题右侧操作 |
| `columns(int)` | 1–12 列，默认 3 |
| `bordered(boolean)` | 是否表格边框，默认 true |
| `layout(DescriptionLayout)` | VERTICAL / HORIZONTAL |
| `item(label, value)` | 普通项 |
| `item(label, value, span)` | 跨列项 |
| `item(JDescriptionItem)` | 完整项 |
| `section(String)` | 整行分组标题 |
| `items(Collection)` | 批量添加 |

运行时：

```java
description.addItem("Product", "Cloud Database");
description.addItem("Usage Time", time, 2);
description.addSection("Config Info");
description.setItems(items);
description.setColumns(4);
description.setBordered(false);
description.setDescriptionLayout(DescriptionLayout.HORIZONTAL);
description.clear();
```

---

## 5. 值类型

`JDescriptionItem` 的值是 `Object`：

- `String` / 其他对象：转成 `JLabel` 文本。
- `Icon`：显示为图标。
- `Component`：原样加入单元格，可放状态标签、徽章、链接按钮等。

> 同一个 Component 不要同时用于多个 item；重建时会被移动到最后一个单元格。

---

## 6. 主题与字体

- 标签字体：`Label.font` 小一号。
- 内容字体：`Label.font`。
- 标题：`Label.font` 加粗、大 3px。
- 标签色：`Label.disabledForeground`。
- 内容色：`Label.foreground`。
- 边框：亮色 `#E5E7EB`，暗色 `#3F3F46`。
- 跟随 FlatLaf 亮暗主题；组件透明，背景由父容器决定。

---

## 7. 测试与截图

- `JDescriptionTest`：添加项、跨列、分组、替换/清空、列数收敛、标题/extra/layout、组件值。
- `DescriptionBuilderTest`：属性、items、非法列数。
- 截图：

```bash
./gradlew :swingnext-demo:descriptionSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:descriptionDemo
```

当前全量测试 **166 个全部通过**；`clean build` 通过。

---

## 8. 已知限制

- 没有响应式列数（随宽度自动减少列数）。
- 没有可折叠分组、排序、复制值等交互。
- 值字符串不会自动换行；长文本/多行内容请传入自定义 `JLabel`/组件。
- 单元格等高由 MigLayout 行高决定，不提供固定行高配置。
