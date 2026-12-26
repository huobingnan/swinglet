# 开关

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSwitch;

JSwitch notifications = Swinglet.switchButton("通知")
        .hint("接收桌面通知和声音提醒")
        .icon(bellIcon)
        .selected(true)
        .onChange(on -> status.setText(on ? "已开启" : "已关闭"))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.selected(boolean)` | 初始选中状态 |
| `.checked(boolean)` | 同上，另一种写法 |
| `.hint(String)` | 标题下方的可见提示文字 |
| `.icon(Icon)` | 左侧图标 |
| `.selectedIcon(Icon)` | 选中时替换的图标 |
| `.showIcon(boolean)` | 是否显示图标 |
| `.label(JComponent)` | 自定义前置标签组件 |
| `.showLabel(boolean)` | 是否显示内建标题/提示 |
| `.compact()` | 只保留轨道，隐藏标签和图标 |
| `.accent(Color)` | 开启态主色 |
| `.onChange(Consumer<Boolean>)` | 状态变化回调 |
| `.onAction(...)` | 用户点击回调 |

- 左侧图标、标题和提示文字，右侧开关轨道。
- 支持 `.selectedIcon(iconOn)` 在选中时替换图标。
- 支持 `.label(JComponent)` 自定义前置标签组件。
- 集成到 JForm 等已有字段标签的表单时，用 `.showLabel(false)` 隐藏内建标题/提示；
  `.compact()` 同时隐藏标签和图标，只保留轨道。
- 点击整行或开关本身切换，Space / Enter 切换；带 150ms 滑动动画。
- `.onChange(Consumer<Boolean>)` 监听状态，`.onAction(...)` 监听用户点击。
- `.hint(String)` 是标题下方的可见提示；需要悬浮提示时仍可用 `.tooltip(...)`。
- `.accent(Color)` 自定义开启态主色；禁用状态自动弱化。

## 截图

![开关](../../images/switch.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:switchDemo

# 无头生成截图
./gradlew :swinglet-demo:switchSnapshot
```

---

[← 返回组件索引](../README.md)
