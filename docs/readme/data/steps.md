# 步骤条

```java
JSteps steps = Swinglet.steps()
        .current(1)
        .item("填写信息", "填写用户基础资料")
        .item("确认订单", "核对商品、地址和金额")
        .item("完成", "提交后等待发货")
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.current(int)` | 当前步骤索引（从 0 开始） |
| `.horizontal()` / `.vertical()` | 排列方向 |
| `.orientation(StepsOrientation)` | 显式指定方向 |
| `.small(boolean)` | 小尺寸模式 |
| `.clickable(boolean)` | 是否可点击切换 |
| `.onChange(IntConsumer)` | 点击切换时的回调 |
| `.item(String)` / `.item(String, String)` / `.item(StepItem)` | 添加步骤 |

- 支持水平/垂直、`small()` 小尺寸和 `clickable(true)` 点击切换。
- 状态：`WAIT` / `PROCESS` / `FINISH` / `ERROR`，未显式设置时按 `current` 推导。
- 支持 `StepItem.status(...)` 覆盖单步状态、`StepItem.icon(...)` 自定义图标。
- 标题和描述按可用列宽自动换行；连接线随完成状态变色。
- `onChange(IntConsumer)` 在点击切换时回调，`setCurrent` 编程调用不触发。

## 截图

![步骤条](../../images/steps.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:stepsDemo

# 无头生成截图
./gradlew :swinglet-demo:stepsSnapshot
```

---

[← 返回组件索引](../README.md)
