# 复选框组

`CheckBoxGroupBuilder` 构建原生 `javax.swing.JPanel`，内含若干原生 `JCheckBox`。
对应 Ant Design 的 `Checkbox.Group`。

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.CheckOption;

import javax.swing.JPanel;
import java.util.List;

JPanel group = Swinglet.checkBoxGroup()
        .options(List.of(
                CheckOption.of("read", "读取"),
                CheckOption.of("write", "写入"),
                CheckOption.of("delete", "删除", true)))
        .values(List.of("read"))
        .onChange(values -> status.setText("已选权限: " + values))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.options(Collection<CheckOption>)` | 批量声明选项 |
| `.option(CheckOption)` | 追加单个选项 |
| `.values(Collection<?>)` | 初始选中的值，按 `value` 匹配 |
| `.disabled(boolean)` | 禁用整组 |
| `.vertical(boolean)` | 排列方向，默认竖排 |
| `.onChange(Consumer<List<Object>>)` | 变化回调，参数为当前所有选中项的 `value` |

`CheckOption` 是不可变数据载体（对应 Ant Design 的 `CheckboxOptionType`）：

```java
CheckOption.of(value, label);            // 可用
CheckOption.of(value, label, disabled);   // 指定禁用
```

## 说明

- 返回类型是原生 `JPanel`，可以直接放进任何布局，也能取到内部 `JCheckBox` 做额外定制。
- **选项级禁用只影响该选项**，组级 `disabled(true)` 才禁用全部。
- 回调**只在用户交互时触发**；构建时设置初值不会触发回调。
- 组本身不提供 `getValues()` 反向读取 API —— 需要当前值时由 `onChange` 回调传出，
  或遍历内部 `JCheckBox` 读取。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:checkBoxDemo

# 无头生成截图
./gradlew :swinglet-demo:checkBoxSnapshot
```

---

[← 返回组件索引](../README.md)
