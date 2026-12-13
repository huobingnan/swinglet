# 确认 Popover 规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：为 swingnext 提供一个锚定在按钮/组件旁的现代确认弹层，替代大而重的确认对话框。

---

## 1. 参考的现代模式

现代组件库里的确认弹层通常具备：

- 小尺寸、锚定触发组件，带箭头指向锚点。
- 标题 + 说明，而不是只有一句正文。
- 取消 / 确认两个动作，危险操作使用红色确认按钮。
- 危险操作默认焦点在“取消”，避免误确认。
- 点击外部或 Esc 关闭。
- 叠加在应用窗口内，不产生原生 Popup 窗口的矩形背景和系统阴影。
- 支持同步确认和异步确认；异步期间显示加载态、禁用按钮。
- 失败时保持弹层打开并显示错误，而不是静默关闭。

参考：

- Ant Design Popconfirm：<https://ant.design/components/popconfirm>
- Radix UI Popover：<https://www.radix-ui.com/primitives/docs/components/popover>
- shadcn/ui 的 Popover/AlertDialog 组合思路：<https://ui.shadcn.com/docs/components/popover>

---

## 2. 交互设计

```text
        ▲
 ┌──────────────────────────────┐
 │ (!)  删除这条记录？           │
 │ 删除后无法恢复，请确认。       │
 │                  取消   删除  │
 └──────────────────────────────┘
```

- 默认放在锚点下方；下方空间不足时自动放上方；显式指定上方/下方但空间不足时会自动翻转。
- 水平方向居中于锚点，并限制在屏幕内；箭头始终尽量指向锚点中心。
- 标题加粗，说明自动换行；支持自定义最大宽度。
- 默认图标为圆圈感叹号；危险模式红色，普通模式使用 accent 色。
- 按钮顺序：取消在左、确认在右。
- 危险模式默认焦点在“取消”；普通模式默认焦点在“确认”。
- Esc / 点击外部关闭；显式取消触发 `onCancel`。
- 图标可以通过 `.icon(Icon)` 替换，也可以 `.showIcon(false)` 隐藏。

### 尺寸与样式

- 内容最大宽度默认 320px；说明按当前字体测量后换行，避免 Swing HTML 宽度不生效的问题。
- 卡片圆角 12px，1px 边框，轻阴影，箭头 8px。
- 背景使用 `Panel.background`，边框使用 `Component.borderColor`，跟随 FlatLaf 亮暗主题。
- 主操作色默认 `#2563EB`；危险色 `#DC2626`；可用 `.accent(Color)` 覆盖普通主色。

---

## 3. 同步 / 异步确认

### 同步

```java
SwingNext.confirmPopover()
        .title("发布这篇文章？")
        .message("发布后所有读者都能看到。")
        .confirmText("发布")
        .onConfirm(() -> publish())
        .build()
        .show(publishButton);
```

- 回调正常返回：关闭 Popover。
- 回调抛出 `RuntimeException`：保持打开，在说明下方显示“操作失败：...”。

### 异步

```java
SwingNext.confirmPopover()
        .title("删除这条记录？")
        .message("操作会在后台执行，完成前请稍候。")
        .confirmText("删除")
        .danger()
        .onConfirmAsync(() -> service.deleteAsync(id))
        .build()
        .show(deleteButton);
```

- 确认按钮变为“处理中…”，取消/确认禁用。
- 底部显示 3px 不确定进度条。
- `CompletionStage` 正常完成：关闭（`closeOnConfirm` 默认 true）。
- 异常完成：恢复按钮，显示“操作失败：...”，保持打开。
- 异步回调在 EDT 上调用，应快速返回 `CompletionStage`，不要阻塞。
- 通过 generation token 丢弃过期异步结果，避免重新打开后旧结果覆盖新状态。

---

## 4. 架构

```text
buddha.swingnext.component
├── JConfirmPopover       // JPanel 叠加层：锚定、确认、异步、错误状态
├── PopoverPlacement      // AUTO / BOTTOM / TOP
└── PopoverIcons          // 感叹号矢量图标

buddha.swingnext.builder
└── ConfirmPopoverBuilder
```

- `JConfirmPopover` 不再创建原生弹出窗口，而是作为 `JPanel` 叠加到锚点所在窗口的
  `JLayeredPane` 上；这样不会出现 macOS 等平台弹出窗口附带的矩形面板/系统阴影。
- 叠加层由一个透明 `JPanel` 拦截外部点击；Popover 本身位于 `POPUP_LAYER`，只绘制自绘卡片。
- 关闭时主动重绘旧卡片区域并 `paintImmediately`，避免部分 LAF 下残影要等窗口重绘才消失。
- 内容表面 `PopoverSurface` 自绘圆角卡片、阴影和箭头；Popover 自身完全透明、无边框。
- 文本按 `FontMetrics` 主动换行，避免 Swing HTML `width` 在某些 LAF/字体下不生效。
- 普通文字、按钮、进度条仍使用原生 Swing 组件，零侵入。

---

## 5. API

```java
JConfirmPopover popover = SwingNext.confirmPopover()
        .title("删除记录？")
        .message("删除后无法恢复。")
        .confirmText("删除")
        .cancelText("取消")
        .danger()
        .showIcon(true)
        .icon(customIcon)              // 可选
        .maxWidth(320)
        .placement(PopoverPlacement.AUTO)
        .closeOnConfirm(true)
        .onConfirm(() -> delete())
        .onCancel(() -> status.setText("已取消"))
        .onOpenChange(open -> { })
        .build();

popover.show(deleteButton);
```

Builder 方法：

| 方法 | 说明 |
| :--- | :--- |
| `title(String)` / `message(String)` | 标题与说明 |
| `confirmText(String)` / `cancelText(String)` | 按钮文案 |
| `danger()` / `danger(boolean)` | 危险操作样式 |
| `showIcon(boolean)` / `icon(Icon)` | 图标控制 |
| `accent(Color)` | 普通模式主色 |
| `maxWidth(int)` | 内容最大宽度，最小 180 |
| `placement(PopoverPlacement)` | AUTO / BOTTOM / TOP |
| `closeOnConfirm(boolean)` | 确认成功后是否关闭 |
| `onConfirm(Runnable)` | 同步确认 |
| `onConfirmAsync(Supplier<CompletionStage<Void>>)` | 异步确认 |
| `onCancel(Runnable)` | 取消 / Esc 回调 |
| `onOpenChange(Consumer<Boolean>)` | 打开状态变化 |

运行时 API：

```java
popover.show(anchor);
popover.confirm();   // package-private，测试可用
popover.cancel();    // package-private，测试可用
popover.isBusy();
popover.setTitle(...);
popover.setMessage(...);
popover.setDanger(...);
popover.setPlacement(...);
```

---

## 6. 键盘与可访问性

- 危险模式默认焦点在“取消”；普通模式默认焦点在“确认”。
- Tab 在取消/确认之间移动，Enter/Space 触发按钮。
- Esc 取消并关闭。
- 点击外部关闭；`onOpenChange(false)` 回调。
- 窗口大小变化、锚点移动/尺寸变化时自动关闭，避免错位。
- Popover 的 accessible name 使用标题；取消/确认按钮保留原生按钮语义。
- 装饰性图标不进入 Tab 链。
- 异步处理中按钮禁用，进度条提供状态；失败文本使用错误色。

---

## 7. 测试与截图

- `JConfirmPopoverTest`：同步确认、异常、异步 busy/成功/失败、取消、busy 时取消被忽略。
- `ConfirmPopoverBuilderTest`：标题/说明/按钮文案/危险模式/图标/宽度/位置。
- 当前全量 **166 个测试全部通过**；`clean build` 通过。
- 无头截图：
  - `docs/images/confirm-popover-default.png`
  - `docs/images/confirm-popover-danger.png`
  - `docs/images/confirm-popover-busy.png`
- 截图任务：

```bash
./gradlew :swingnext-core:confirmPopoverSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:confirmPopover
```

Demo 包含同步发布、危险删除和异步删除三种场景。

---

## 8. 已知限制

- 只实现 AUTO / BOTTOM / TOP，未实现左右放置。
- Popover 叠加在锚点窗口内，不能超出应用窗口；窗口较小时会被边界裁剪。
- 未做打开/关闭动画；保持 Swing 弹层的即时响应。
- 异步处理中点击外部仍可能关闭弹层；操作会继续，结果通过 generation token 丢弃过期 UI 更新。
- 真实窗口的 outside-click、焦点和箭头位置需要在 demo 中手工验收；无头测试覆盖状态与回调。
- 没有“不再提示”复选框、倒计时确认、输入确认等扩展形态。
