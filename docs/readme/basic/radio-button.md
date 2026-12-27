# 单选框

`RadioButtonBuilder` 构建**原生** `javax.swing.JRadioButton`，在 Builder 构造时把增强注册到组件上，
不新增任何组件类。

```java
import buddha.swinglet.Swinglet;

import javax.swing.JRadioButton;

JRadioButton radio = Swinglet.radioButton("男")
        .value("male")
        .selected(true)
        .onChange(selected -> status.setText("已选: " + selected))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.selected(boolean)` | 初始选中状态 |
| `.checked(boolean)` | 同上，Ant Design 词汇别名 |
| `.value(Object)` | 业务身份值，分组时按该值匹配 |
| `.onChange(Consumer<Boolean>)` | 选中状态变化回调 |

通用属性见 [Builder 通用属性](../README.md#builder-通用属性)。

## 互斥

单个 `JRadioButton` 没有互斥语义 —— Swing 原生用 `javax.swing.ButtonGroup` 实现。
需要互斥时用 [单选组](radio-group.md)，它内部直接使用 `ButtonGroup`。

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
