# JSteps 步骤条规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：参考 Ant Design Steps，实现水平/垂直步骤条，支持当前步骤、自动/显式状态、
> 自定义图标、小尺寸和点击切换。

---

## 1. API

```java
JSteps steps = SwingNext.steps()
        .current(1)
        .item("填写信息", "填写用户基础资料")
        .item("确认订单", "核对商品、地址和金额")
        .item("完成", "提交后等待发货")
        .build();
```

垂直和点击：

```java
JSteps steps = SwingNext.steps()
        .current(0)
        .vertical()
        .clickable(true)
        .onChange(index -> System.out.println("选择第 " + (index + 1) + " 步"))
        .item("创建实例", "选择地域和规格")
        .item("配置网络", "设置 VPC 与安全组")
        .item("初始化", "安装依赖并启动服务")
        .build();
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `current(int)` | 当前步骤，从 0 开始 |
| `horizontal()` / `vertical()` | 方向 |
| `small()` | 小尺寸指示器 |
| `clickable(boolean)` | 是否允许点击切换 |
| `onChange(IntConsumer)` | 点击切换回调 |
| `item(String)` / `item(String, String)` | 标题 / 标题 + 描述 |
| `item(StepItem)` | 自定义状态或图标 |

运行时：

```java
steps.setCurrent(2);
steps.getCurrent();
steps.setItems(List.of(...));
steps.addItem(...);
steps.getStatus(0);     // 当前有效状态
steps.setSmall(true);
steps.setOrientation(StepsOrientation.VERTICAL);
```

---

## 2. 状态

`StepStatus`：

- `WAIT`：等待，灰色空心圆 + 数字
- `PROCESS`：进行中，主题色实心圆 + 数字
- `FINISH`：已完成，主题色实心圆 + 对勾
- `ERROR`：错误，红色实心圆 + 叉

状态推导：

```text
显式 StepItem.status 优先；
否则 index < current -> FINISH
     index == current -> PROCESS
     index > current  -> WAIT
```

连接线颜色：

- 前一步 `FINISH` 时为主题色
- 其他情况为边框灰

---

## 3. 布局

### 水平

- 所有步骤等宽分列。
- 指示器居中，标题和描述在下方居中。
- 文本按列宽自动换行。
- 连接线连接相邻指示器中心。

### 垂直

- 指示器在左，标题和描述在右。
- 每行高度取指示器与文本高度的较大值。
- 连接线连接上下指示器中心。
- 描述可选，缺失时不占额外行。

### 尺寸

- 默认指示器 28px。
- `small()` 为 20px，标题字号略小。
- 组件高度由标题/描述换行结果计算，作为 preferred size。

---

## 4. 自定义图标与点击

```java
JSteps steps = SwingNext.steps()
        .item(StepItem.of("上传")
                .description("选择文件")
                .icon(myIcon))
        .item(StepItem.of("支付")
                .status(StepStatus.ERROR))
        .build();
```

- 自定义图标替换默认圆形指示器，直接绘制在中心。
- `clickable(true)` 时鼠标变为手型。
- 点击某一步所在列/行，设置 current 并触发 `onChange`。
- `setCurrent` 不会触发 `onChange`。

---

## 5. 测试与截图

- `JStepsTest`：状态推导、显式状态优先、current 边界、配置和越界。
- `StepsBuilderTest`：方向、小尺寸、点击、items。
- 截图：

```bash
./gradlew :swingnext-demo:stepsSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:stepsDemo
```

当前全量测试 **227 个全部通过**；`clean build` 通过。

---

## 6. 已知限制

- 未实现 Ant 的 `progressDot` 圆点模式。
- 未实现 `labelPlacement`（水平标题在下方是固定行为）。
- 未实现响应式折叠/省略。
- 自定义图标不额外绘制状态圆环。
- 水平步骤在极窄宽度下会压缩列宽，文本可能被裁剪。
