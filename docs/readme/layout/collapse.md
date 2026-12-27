# 折叠面板

折叠面板参考 Ant Design Collapse：一个可点击的头部（箭头图标 + 标题 + 可选附加内容）
和一块内容区域，点击头部展开/折叠。框架提供两个构件：

- `JCollapsePanel`：单个折叠项，可独立使用。
- `JCollapse`：分组容器，把多个折叠项放进同一个边框里，并支持**手风琴模式**。

![折叠面板](../../images/collapse.png)

## 单个折叠面板

```java
import buddha.swinglet.Swinglet;

JCollapsePanel panel = Swinglet.collapsePanel("基本信息")
        .content(form)
        .onToggle(expanded -> status.setText(expanded ? "已展开" : "已折叠"))
        .build();
```

| Builder 方法 | 说明 |
| :--- | :--- |
| `.title(String)` | 头部标题 |
| `.content(Component \| Builder)` | 内容组件，Builder 会自动 `build()` |
| `.extra(Component)` | 头部右侧的附加内容（对应 AntD 的 `extra`） |
| `.expanded(boolean)` | 是否默认展开，默认 **true** |
| `.collapsible(boolean)` | 是否允许用户折叠，默认允许 |
| `.iconPosition(CollapseIconPosition)` | 箭头位置，`LEFT`（默认）/ `RIGHT` |
| `.size(CollapseSize)` | 尺寸等级，`SMALL` / `MEDIUM`（默认）/ `LARGE` |
| `.onToggle(Consumer<Boolean>)` | 展开状态变化回调，参数是切换后的状态 |

交互：

- **点击头部**（箭头或标题）切换展开状态；点击 `extra` 不会切换。
- **键盘可达**：头部可聚焦，`Enter` / `Space` 切换。
- `collapsible(false)` 时用户只能展开、不能折叠。
- 面板被禁用（`enabled(false)`）时不响应任何交互。
- 展开箭头随状态在「右向 / 下向」之间切换（**瞬时切换，无动画**）。

## 尺寸等级

折叠面板分大 / 中 / 小三档（对应 AntD 的 `size`），影响头部内边距、标题字号、
箭头尺寸与内容内边距：

| 尺寸 | 头部内边距（上下 / 左右） | 标题字号 | 箭头 | 内容内边距 |
| :--- | :--- | :--- | :--- | :--- |
| `SMALL` | 8 / 12 | 基准 -1 | 10px | 12px |
| `MEDIUM`（默认） | 12 / 16 | 基准 | 12px | 16px |
| `LARGE` | 16 / 20 | 基准 +2 | 14px | 20px |

```java
Swinglet.collapsePanel("大号标题")
        .size(CollapseSize.LARGE)
        .content(form)
        .build();
```

组件上的对应方法是 `getCollapseSize()` / `setCollapseSize(CollapseSize)`
（方法名带 `Collapse` 前缀，避免与 `Component.getSize()` 冲突）。

## 分组容器与手风琴

```java
JCollapse group = Swinglet.collapse()
        .panel(Swinglet.collapsePanel("基本信息").content(form))
        .panel(Swinglet.collapsePanel("高级设置").content(advanced))
        .panel(Swinglet.collapsePanel("其它").content(rest))
        .accordion(true)
        .build();
```

| Builder 方法 | 说明 |
| :--- | :--- |
| `.panel(JCollapsePanel \| Builder)` | 添加一个折叠项 |
| `.accordion(boolean)` | 手风琴模式：同一时刻只允许一个面板展开，默认关闭 |
| `.bordered(boolean)` | 是否显示分组外边框，默认显示 |

- 分组共享一条外边框，项之间有 1px 分隔线（最后一项不画）。
- **手风琴模式**下展开某一项时，其余项自动折叠；分组初始化时会静默折叠多余的面板，
  不会在构建期触发面板的 `onToggle` 回调。
- 不开手风琴时，多个面板可以同时展开。

## 组件 API

`JCollapsePanel` / `JCollapse` 也可以直接 `new` 出来使用，Builder 只是便捷入口：

| 方法 | 说明 |
| :--- | :--- |
| `panel.isExpanded()` / `setExpanded(boolean)` / `toggle()` | 展开状态 |
| `panel.getTitle()` / `setTitle(String)` | 标题 |
| `panel.getContent()` / `setContent(Component)` | 内容 |
| `panel.setExtra(Component)` | 头部附加内容 |
| `panel.isCollapsible()` / `setCollapsible(boolean)` | 是否允许折叠 |
| `panel.getIconPosition()` / `setIconPosition(...)` | 箭头位置 |
| `panel.setOnToggle(Consumer<Boolean>)` | 展开回调 |
| `group.addPanel(...)` / `removePanel(...)` / `getPanels()` | 分组内的面板管理 |
| `group.isAccordion()` / `setAccordion(boolean)` | 手风琴模式 |
| `group.isBordered()` / `setBordered(boolean)` | 外边框 |

## 与滚动面板组合

折叠面板可以放进 `Swinglet.panel(...).scrollable(true)` 的可滚动区域：内容超出容器高度时
出现滚动条，展开折叠项不会破坏滚动区域的尺寸与滚动位置。

```java
Swinglet.panel("fill", "[grow,fill]", "[]")
        .add(Swinglet.collapse()
                .panel(Swinglet.collapsePanel("第 1 项").content(text1))
                .panel(Swinglet.collapsePanel("第 2 项").content(text2))
                .accordion(true)
                .build(), "grow")
        .scrollable(true)
        .build();
```

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:collapseDemo

# 无头生成截图
./gradlew :swinglet-demo:collapseSnapshot
```

---

[← 返回组件索引](../README.md)
