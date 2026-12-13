# JSwitch 开关组件规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：提供一个带图标、标题和提示文字的现代开关控件，适合设置页、权限项和功能开关。

---

## 1. 设计参考

现代开关控件通常具备：

- 左侧图标 + 标题 + 说明文字，右侧是开关轨道。
- 轨道使用品牌色表示开启，灰色表示关闭。
- 点击整行或开关本身都能切换，键盘 Space / Enter 可操作。
- 有短暂滑动动画，但保持即时反馈。
- 禁用状态明确弱化，不可点击。
- 支持自定义图标、选中态图标、提示文字和主色。
- 可访问性：角色接近复选框，暴露 checked 状态。

---

## 2. 视觉与交互

```text
 🔔  通知                                      ●━
     接收桌面通知和声音提醒

 🌙  深色模式                                  ━○
     跟随系统或手动切换深色外观
```

- 轨道尺寸 42×24，滑块 18px，圆角。
- 开启：品牌色轨道 + 白色滑块。
- 关闭：灰色轨道 + 白色滑块。
- 悬停时轨道轻微加深。
- 获得焦点时轨道出现 2px 半透明主色焦点环。
- 点击图标、标题、提示文字、空白区域或轨道本身都能切换。
- `Space` / `Enter` 切换。
- 状态变化触发 `ChangeListener`；用户点击额外触发 `ActionListener`。
- 集成到 JForm 等已有字段标签的表单时，使用 `.showLabel(false)` 或 `.compact()`，
  由表单字段标签承担标题，避免重复。

---

## 3. 布局

```text
JSwitch (JPanel, MigLayout)
├── iconLabel      可选，20×20
├── textPanel
│   ├── titleLabel 粗体标题
│   └── hintLabel  小号弱化提示
└── SwitchTrack    自绘轨道
```

- 没有图标时自动收起图标列。
- 没有标题时提示文字变成主文字。
- 标题和提示都为空时只显示开关。
- 行宽由父容器决定，轨道固定在右侧。

---

## 4. API

```java
JSwitch notifications = SwingNext.switchButton("通知")
        .hint("接收桌面通知和声音提醒")
        .icon(bellIcon)
        .selected(true)
        .accent(new Color(0x2563EB))
        .onChange(on -> status.setText(on ? "已开启" : "已关闭"))
        .onAction(event -> { })
        .build();
```

Builder 方法：

| 方法 | 说明 |
| :--- | :--- |
| `hint(String)` | 标题下方的提示文字 |
| `icon(Icon)` | 左侧图标 |
| `selectedIcon(Icon)` | 选中时替换的图标 |
| `label(JComponent)` | 自定义前置标签组件 |
| `showLabel(boolean)` | 隐藏/显示前置标签 |
| `showIcon(boolean)` | 隐藏/显示前置图标 |
| `compact()` | 隐藏标签和图标，只保留轨道 |
| `selected(boolean)` / `checked()` | 初始状态 |
| `accent(Color)` | 开启态主色 |
| `onChange(Consumer<Boolean>)` | 状态变化回调 |
| `onAction(Consumer<ActionEvent>)` | 用户点击切换后的回调 |

运行时 API：

```java
toggle.isSelected();
toggle.setSelected(true);
toggle.toggle();
toggle.doClick();
toggle.setText("通知");
toggle.setHint("接收桌面通知");
toggle.setIcon(icon);
toggle.setSelectedIcon(iconOn);
toggle.setAccent(color);
toggle.addChangeListener(listener);
toggle.addActionListener(listener);
```

---

## 5. 动画与线程

- 仅在组件已显示时启动 150ms 缓出动画。
- 非显示状态（Builder 初始化、截图、测试）直接落到目标状态。
- 动画通过 Swing `Timer` 在 EDT 上更新，不引入额外线程。
- `removeNotify` 停止动画，避免组件移除后仍持有 Timer。

---

## 6. 可访问性

- `AccessibleRole.CHECK_BOX`。
- 选中时暴露 `AccessibleState.CHECKED`。
- 标题作为 accessible name，提示文字作为 description。
- 提供 `AccessibleAction`，可通过辅助技术触发切换。
- 键盘焦点在行上，焦点环画在轨道周围。

---

## 7. 测试与截图

- `JSwitchTest`：状态变化、重复设置不重复通知、`doClick`、禁用、键盘 Action、选中图标、可访问性角色。
- `SwitchBuilderTest`：图标/选中图标/提示/主色/初始状态、`onChange`。
- 截图：

```bash
./gradlew :swingnext-demo:switchSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:switchDemo
```

当前全量测试 **192 个全部通过**；`clean build` 通过。

---

## 8. 已知限制

- 只提供左图标 + 右轨道布局，未提供轨道内图标（如太阳/月亮）和上下布局。
- 提示文字不自动换行；超长文本会撑宽行。
- 没有三态（indeterminate）开关。
- 没有内建图标库，图标由调用方提供。
