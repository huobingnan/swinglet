# 编辑模态框

`ModalBuilder` 构建通用模态窗口外壳，接收任意 `JComponent`，不依赖 `JForm`。

```java
JModal modal = Swinglet.modal(form)
        .owner(frame)
        .title("编辑用户")
        .description("修改用户资料")
        .beforeClose(content -> form.submit() ? null : form.getErrorMessage())
        .build();

if (modal.showAndWait()) {
    User edited = form.getBean();
}
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.owner(Window)` | 父窗口，决定模态归属 |
| `.title(String)` | 标题 |
| `.description(String)` | 描述文字 |
| `.okText(String)` / `.cancelText(String)` | 确认/取消按钮文案 |
| `.width(int)` | 弹窗宽度 |
| `.resizable(boolean)` | 是否可缩放 |
| `.beforeClose(Function<JComponent, String>)` | 关闭前校验，返回非空文字则阻止关闭 |
| `.beforeClose(Supplier<String>)` | 关闭前校验的简写形式 |
| `.onConfirm(Runnable)` | 关闭前回调通过后执行 |
| `.onCancel(Runnable)` | 取消/Esc/窗口关闭时执行 |

## 说明

- `JModal` 只负责模态外壳，接收任意 `JComponent`，不再依赖 JForm。
- 可以把 JForm、普通 JPanel、自定义表单或任意内容放进 Modal。
- `.beforeClose(...)` 在关闭前执行：
  - 返回 null/空白：允许关闭。
  - 返回错误文字：阻止关闭并显示错误；可以在这里调用 `form.submit()` 做校验。
- `.onConfirm(...)` 在关闭前回调通过后执行；`.onCancel(...)` 在取消/Esc/窗口关闭时执行。
- `showAndWait()` 返回 `boolean`：确认 true，取消/关闭 false。
- 自动滚动、默认按钮、Esc 取消、窗口关闭等同取消。

## 截图

![Bean 编辑模态框](../../images/modal.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:modalDemo

# 无头生成截图
./gradlew :swinglet-demo:modalSnapshot
```

---

[← 返回组件索引](../README.md)
