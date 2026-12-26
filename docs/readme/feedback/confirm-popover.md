# 确认 Popover

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JConfirmPopover;

JConfirmPopover popover = Swinglet.confirmPopover()
        .title("删除这条记录？")
        .message("删除后无法恢复，请确认。")
        .confirmText("删除")
        .danger()
        .onConfirm(() -> deleteRecord())
        .build();

popover.show(deleteButton);
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.title(String)` / `.message(String)` | 标题与说明 |
| `.confirmText(String)` / `.cancelText(String)` | 按钮文案 |
| `.danger()` | 危险操作（红色确认按钮） |
| `.icon(Icon)` / `.showIcon(boolean)` | 自定义图标 |
| `.accent(Color)` | 自定义强调色 |
| `.maxWidth(int)` | 内容最大宽度（默认 320） |
| `.placement(PopoverPlacement)` | AUTO / BOTTOM / TOP |
| `.onConfirm(Runnable)` / `.onConfirmAsync(Supplier<...>)` | 同步或异步确认 |
| `.onCancel(...)` / `.onOpenChange(...)` | 取消与开关回调 |
| `.closeOnConfirm(boolean)` | 确认后是否自动关闭 |

- 锚定在触发组件旁，自动选择上方/下方，并带箭头指向锚点。
- 可用 `.placement(PopoverPlacement.AUTO/BOTTOM/TOP)` 指定自动、下方或上方。
- 标题 + 说明 + 取消/确认；危险操作用红色确认按钮，默认焦点在“取消”。
- 支持同步确认和异步确认；异步期间显示“处理中…”和进度条，失败时保持打开并显示错误。
- Esc 或点击外部关闭；`onConfirm` / `onCancel` / `onOpenChange` 回调。
- 内容最大宽度默认 320px，说明按字体自动换行。

| 默认确认 | 危险操作 |
| :--- | :--- |
| ![默认确认](../../images/confirm-popover-default.png) | ![危险操作](../../images/confirm-popover-danger.png) |

异步处理中：

```java
Swinglet.confirmPopover()
        .title("删除这条记录？")
        .message("操作会在后台执行，完成前请稍候。")
        .confirmText("删除")
        .danger()
        .onConfirmAsync(() -> service.deleteAsync(id))
        .build()
        .show(deleteButton);
```

## 截图

![异步处理中](../../images/confirm-popover-busy.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:confirmPopover

# 无头生成截图
./gradlew :swinglet-core:confirmPopoverSnapshot
```

---

[← 返回组件索引](../README.md)
