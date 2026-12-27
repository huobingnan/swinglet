# 单选组

`RadioGroupBuilder` 构建原生 `javax.swing.JPanel`，内含若干原生 `JRadioButton`，
并注册到 Swing 原生的 `javax.swing.ButtonGroup` 实现互斥。对应 Ant Design 的 `Radio.Group`。

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.RadioOption;

import javax.swing.JPanel;
import java.util.List;

JPanel group = Swinglet.radioGroup()
        .options(List.of(
                RadioOption.of("male", "男"),
                RadioOption.of("female", "女"),
                RadioOption.of("other", "其他", true)))
        .value("male")
        .onChange(value -> status.setText("已选性别: " + value))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.options(Collection<RadioOption>)` | 批量声明选项 |
| `.option(RadioOption)` | 追加单个选项 |
| `.value(Object)` | 初始选中的值，**按 `value` 匹配而非下标** |
| `.disabled(boolean)` | 禁用整组 |
| `.vertical(boolean)` | 排列方向，默认竖排 |
| `.onChange(Consumer<Object>)` | 变化回调，参数为当前选中项的 `value` |

`RadioOption` 是不可变数据载体（对应 Ant Design 的 `RadioOptionType`）：

```java
RadioOption.of(value, label);            // 可用
RadioOption.of(value, label, disabled);   // 指定禁用
```

## 说明

- **互斥由 Swing 原生 `ButtonGroup` 提供**，不自己实现单选逻辑。
- 初始值按 `value` 身份匹配，所以选项顺序变化不会选错。
- **选项级禁用只影响该选项**，组级 `disabled(true)` 才禁用全部。
- 回调**只在用户交互时触发**；构建时设置初值不会触发回调。
- 组本身不提供 `getValue()` 反向读取 API —— 需要当前值时由 `onChange` 回调传出，
  或遍历内部 `JRadioButton` 读取。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:checkBoxDemo

# 无头生成截图
./gradlew :swinglet-demo:checkBoxSnapshot
```

---

[← 返回组件索引](../README.md)
