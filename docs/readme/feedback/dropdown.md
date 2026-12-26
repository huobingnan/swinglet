# Dropdown

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.DropdownItem;
import buddha.swinglet.component.DropdownTrigger;
import buddha.swinglet.component.JDropdown;

JDropdown dropdown = Swinglet.dropdown()
        .trigger(Swinglet.button("更多操作").build())
        .triggerMode(DropdownTrigger.CLICK)
        .item("edit", "编辑", () -> editRecord())
        .divider()
        .item(DropdownItem.of("delete", "删除").danger()
                .onClick(() -> deleteRecord()))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.trigger(Component)` | 触发组件 |
| `.triggerMode(DropdownTrigger)` | 触发方式 |
| `.triggerModes(DropdownTrigger...)` | 多个触发方式 |
| `.placement(DropdownPlacement)` | 弹出位置（12 种） |
| `.autoAdjustOverflow(boolean)` | 是否自动避开屏幕边缘 |
| `.item(String, String, Runnable)` | 添加菜单项 |
| `.items(Collection<DropdownItem>)` | 批量添加菜单项 |
| `.disabled(...)` / `.divider()` | 禁用项与分隔线 |
| `.popupContent(...)` | 自定义弹层内容 |
| `.closeOnItemClick(boolean)` | 点击菜单项后是否关闭 |

- 默认悬停打开，也可设置点击、右键或多个触发方式。
- 支持上下左右 12 种位置，并可自动避开屏幕边缘。
- `DropdownItem` 支持图标、禁用态、危险操作、分隔线和级联子菜单；也可用 `popupContent(...)` 自定义弹层。
- 可通过 `setOpen` / `onOpenChange` 控制和监听开关，通过 `onSelect` 获取选中的菜单项。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:dropdownDemo

# 无头生成截图
./gradlew :swinglet-demo:dropdownSnapshot
```

---

[← 返回组件索引](../README.md)
