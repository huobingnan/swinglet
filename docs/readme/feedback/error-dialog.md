# 错误对话框

运行时出现异常时，把异常信息展示给用户。

```java
try {
    save(user);
} catch (RuntimeException ex) {
    Swinglet.errorDialog(ex)
            .owner(frame)
            .title("保存失败")
            .showAndWait();
}
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.title(String)` | 标题，默认「发生错误」 |
| `.message(String)` | 自定义摘要，覆盖自动摘要 |
| `.context(String)` | 补充信息行，例如线程名、时间戳 |
| `.owner(Window)` | 父窗口，默认取当前活动窗口 |
| `.width(int)` | 对话框宽度，不能小于 360，默认 520 |
| `.detailsVisible(boolean)` | 是否默认展开堆栈，默认 `false` |
| `.onClose(Runnable)` | 关闭回调 |

## 自动捕获未捕获异常

安装全局处理器后，任何线程（含 EDT）上未被捕获的异常都会自动弹窗：

```java
Swinglet.installErrorHandler();

// ... 应用运行 ...

Swinglet.uninstallErrorHandler();
```

- `Swinglet.install()` **不会**自动安装，需要显式调用 `Swinglet.installErrorHandler()`。
- 弹窗后仍会转交安装前的处理器，栈信息不会丢失。
- 无头环境下不弹窗，只把堆栈打印到标准错误。

也可以手动上报：

```java
Swinglet.errorDialog("无法写入用户信息", ex).showAndWait();
```

## 界面

- 顶部是错误图标 + 标题 + 一行摘要（异常类型 + 消息）+ 可选补充信息。
- 摘要默认就是「异常类型: 消息」，例如 `java.lang.IllegalStateException: 保存失败`。
- 底部左侧「查看详情」展开完整堆栈（含 `Caused by` 链），「复制详情」把堆栈复制到剪贴板。
- 右侧「关闭」按钮；`Esc` 与点击标题栏 X 同样关闭。

## 截图

折叠态：

![错误对话框](../../images/error-dialog.png)

展开堆栈：

![错误对话框详情](../../images/error-dialog-details.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:errorDialogDemo

# 无头生成截图
./gradlew :swinglet-demo:errorDialogSnapshot
```

---

[← 返回组件索引](../README.md)
