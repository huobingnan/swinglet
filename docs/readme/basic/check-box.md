# 复选框

`CheckBoxBuilder` 构建**原生** `javax.swing.JCheckBox`，在 Builder 构造时把增强注册到组件上
（客户端属性 + 监听器），不新增任何组件类。

```java
import buddha.swinglet.Swinglet;

import javax.swing.JCheckBox;

JCheckBox box = Swinglet.checkBox("记住我")
        .checked(true)
        .indeterminate(false)
        .value("remember")
        .onChange(checked -> status.setText("已勾选: " + checked))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.checked(boolean)` | 初始选中状态 |
| `.indeterminate(boolean)` | 半选状态（横杠），与选中状态相互独立 |
| `.value(Object)` | 业务身份值，分组时按该值匹配 |
| `.onChange(Consumer<Boolean>)` | 选中状态变化回调 |

通用属性（`enabled` / `tooltip` / `font` / `style` / `clientProperty` 等）见
[Builder 通用属性](../README.md#builder-通用属性)。

## 半选状态（indeterminate）

对应 Ant Design 的 `indeterminate`。它与 `checked` **相互独立**：半选只影响绘制（画成横杠），
不改变 `isSelected()` 的结果。

实现上通过 FlatLaf 的公开常量 `FlatClientProperties.SELECTED_STATE` 注册客户端属性，
底层仍是原生 `JCheckBox`，**不引入 `FlatTriStateCheckBox`**。

> 半选态是视觉/交互状态，Ant Design 也把 `indeterminate` 与 `checked` 分开。
> `JForm` 读取该字段时拿到的是 `checked` 语义，这是符合预期的。

## 回调时机

`onChange` **只在用户交互时触发**；程序化调用 `setSelected(...)` 不会触发 —— 与 Ant Design 一致。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:checkBoxDemo

# 无头生成截图
./gradlew :swinglet-demo:checkBoxSnapshot
```

---

[← 返回组件索引](../README.md)
