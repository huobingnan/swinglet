# JErrorDialog 运行时异常对话框规划与实现

> 状态：**P0 已落地（2026-12-27）**。
>
> 目标：新增 `JErrorDialog`，在程序运行时出现异常时，把异常信息（摘要 + 完整堆栈）
> 以模态对话框展示给用户；并提供**可选**的全局未捕获异常处理器。

---

## 1. 职责划分

```text
Swinglet.errorDialog(throwable)      swinglet-all 门面：工厂 + 安装/卸载处理器
        │
        ▼
ErrorDialogBuilder                    swinglet-core/builder：链式配置
        │ build()
        ▼
JErrorDialog (JPanel)                 swinglet-core/component：UI + 摘要/详情渲染 + JDialog 生命周期
        ▲
        │ showAndWait()
ErrorHandler                          swinglet-core/component：全局 UncaughtExceptionHandler
```

- `JErrorDialog` 只负责渲染与展示，不认识 Builder。
- `ErrorHandler` 只做「崩溃 → 弹窗」的桥接，不含 UI 逻辑。
- `ErrorHandler` 位于 `component` 包，**直接 `new JErrorDialog(...)`**，不 import `builder`
  （遵守 [PACKAGE_STRUCTURE.md](PACKAGE_STRUCTURE.md) 的依赖方向）。

---

## 2. 组件 API

`component/JErrorDialog.java`，`public final class JErrorDialog extends JPanel`。

与 `JModal` 一致：组件本身是面板，`showAndWait()` 才创建 `JDialog`，
因此可以无头渲染与单测。

### 2.1 配置

| 方法 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `getTitle()` / `setTitle(String)` | `"发生错误"` | 对话框标题 + 面板标题行 |
| `getMessage()` / `setMessage(String)` | `null`（自动） | 自定义摘要；非空时覆盖自动摘要 |
| `getContext()` / `setContext(String)` | `""` | 可选补充行（如全局处理器填 `线程: main`） |
| `getPreferredWidth()` / `setPreferredWidth(int)` | `520` | 小于 360 时按 360 夹取 |
| `isDetailsVisible()` / `setDetailsVisible(boolean)` | `false` | 详情区是否展开 |
| `getOwner()` / `setOwner(Window)` | `null` | 父窗口；null 时回退到当前活动窗口 |
| `onClose(Runnable)` | `null` | 关闭后回调 |
| `isClosed()` | `false` | 是否已关闭 |

### 2.2 只读派生值

| 方法 | 说明 |
| :--- | :--- |
| `getThrowable()` | 原始异常 |
| `getSummaryText()` | 最终摘要文本（自动或自定义） |
| `getDetailsText()` | 完整堆栈文本（`printStackTrace` 到 `StringWriter`，含 `Caused by` 链） |

### 2.3 行为

| 方法 | 说明 |
| :--- | :--- |
| `showAndWait()` | 模态显示，阻塞到用户关闭；非 EDT 线程经 `util.Edt.call` 转发到 EDT |
| `copyDetailsToClipboard()` | 把堆栈写入系统剪贴板；成功返回 `true`，无剪贴板/无权限返回 `false` |
| `toggleDetails()` | 展开/折叠详情区 |

### 2.4 摘要规则

- `throwable == null` → `发生未知错误`。
- 自动摘要 = `throwable.getClass().getName()` +（`getMessage()` 非空时 `": " + message`）。
  - 例：`java.lang.IllegalStateException: 保存失败`。
  - `getMessage()` 为 null/空白时只显示类名，不带冒号。
- `setMessage(...)` 非空时完全覆盖自动摘要。

---

## 3. Builder API

`builder/ErrorDialogBuilder.java`。

| 方法 | 说明 |
| :--- | :--- |
| `title(String)` | 标题 |
| `message(String)` | 自定义摘要 |
| `context(String)` | 补充信息行 |
| `owner(Window)` | 父窗口 |
| `width(int)` | 宽度，`< 360` 抛 `IllegalArgumentException`（与 `ModalBuilder.width` 一致） |
| `detailsVisible(boolean)` | 默认 `false` |
| `onClose(Runnable)` | 关闭回调 |
| `build()` | 返回 `JErrorDialog` |
| `showAndWait()` | `build().showAndWait()` |

---

## 4. 全局异常处理器

### 4.1 `component/ErrorHandler.java`

| 方法 | 说明 |
| :--- | :--- |
| `install()` | 安装全局未捕获异常处理器；幂等，不叠加 |
| `uninstall()` | 卸载并还原安装前的处理器 |
| `isInstalled()` | 是否已安装 |
| `handle(Throwable)` | 手动上报并弹窗，不影响全局处理器状态 |

- 安装时保存当前 `Thread.getDefaultUncaughtExceptionHandler()`，卸载时原样还原（可为 `null`）。
- 崩溃处理顺序：**先弹窗**，再**转交安装前的处理器**；没有旧处理器时 `printStackTrace()`。
  → 装了对话框也不会丢栈信息。
- 弹窗派发统一走 `SwingUtilities.invokeLater`，不在崩溃现场重入 EDT。
- 无头环境（`GraphicsEnvironment.isHeadless()`）不弹窗，只打印堆栈。
- 弹窗构造/显示自身抛异常时兜底 `printStackTrace()`，不让错误处理产生二次异常。

### 4.2 `Swinglet` 门面（swinglet-all）

```java
public static ErrorDialogBuilder errorDialog(Throwable throwable)
public static ErrorDialogBuilder errorDialog(String message, Throwable throwable)
public static void installErrorHandler()
public static void uninstallErrorHandler()
public static boolean isErrorHandlerInstalled()
```

`Swinglet.install()` **不做任何改动**：全局处理器需要显式安装。

---

## 5. UI

- **图标**：复用 `component/NotificationIcons.icon(NotificationType.ERROR)`（24px 红底叉号），
  不新写图标代码。
- **布局**：`MigLayout("insets 20, fillx, wrap 2", "[26!]12[grow,fill]", "[]8[]8[]")`
  - 行 1：错误图标 + 标题行 / 摘要 / 补充信息。
  - 行 2（`span 2`）：详情区，展开时显示。
  - 行 3（`span 2`）：底部条 —— 左侧「查看详情 / 隐藏详情」「复制详情」，右侧「关闭」。
- **详情区**：`JScrollPane` + `JTextArea`，`editable=false`、`lineWrap=false`、
  等宽字体 `Font.MONOSPACED / PLAIN / 12`，滚动区高度 240px。
- **折叠**：详情面板使用 MigLayout 的 `hidemode 2`（`HideMode.SIZE_0_GAPS_0`），
  隐藏时连同行高与间距一起收起，折叠态不会出现空白。
- **摘要排版**：与 `JMessage` / `JNotification` 一致，手工按宽度折行并转成
  `<html>` 文本，避免 `JLabel` 首选宽度无限增长把对话框撑宽。
- **复制反馈**：复制成功后按钮文字变为「已复制」，1.5 秒后还原。
- **对话框**：`JDialog` + `APPLICATION_MODAL`，`Esc` 绑定关闭，`setLocationRelativeTo(owner)`，
  宽 `max(preferredWidth, packed)`、高 `min(640, max(220, packed))`。

---

## 6. 测试与截图

- `JErrorDialogTest`：摘要生成、null 异常、自定义摘要、堆栈与 cause 链、默认折叠、
  展开折叠切换、宽度夹取、复制失败降级、关闭回调只触发一次。
- `ErrorDialogBuilderTest`：配置落地、默认值、宽度非法。
- `ErrorHandlerTest`：安装幂等、卸载还原、headless 降级、崩溃转发链。
- `SwingletErrorHandlerTest`：门面工厂与安装委托、`Swinglet.install()` 不装错误处理器。

```bash
./gradlew :swinglet-demo:errorDialogSnapshot   # build/error-dialog*.png
./gradlew :swinglet-demo:errorDialogDemo       # 交互 demo
```

截图产物：`docs/images/error-dialog.png`（折叠）、`docs/images/error-dialog-details.png`（展开）。

---

## 7. 边界与失败模式

| 场景 | 行为 |
| :--- | :--- |
| `throwable == null` | 摘要退化为「发生未知错误」，详情为空，不 NPE |
| 异常无 message | 只显示类名 |
| 栈极长 | 详情在 `JScrollPane` 内滚动，对话框高度上限 640px |
| 无父窗口 | 回退 `KeyboardFocusManager` 活动窗口；再无则用无 owner 的 `JDialog` |
| 无头环境 | `ErrorHandler` 不弹窗，改打印栈；`copyDetailsToClipboard()` 返回 false |
| 剪贴板不可用/无权限 | 捕获异常，返回 false，按钮 tooltip 提示失败原因 |
| 崩溃发生在 EDT | 通过 `invokeLater` 派发，弹窗在当前事件结束后出现，不重入 EDT |
| 崩溃发生在后台线程 | 同样 `invokeLater` 派发到 EDT 弹窗 |
| 已有模态框打开 | 弹窗作为新的 application-modal 嵌套显示，关闭后回到原模态框 |
| 处理器链 | 弹窗后仍转交安装前的处理器，栈信息不丢失 |
| 弹窗自身抛异常 | 兜底 `printStackTrace`，错误处理不产生二次异常 |
| 详情复制 | 复制完整 `printStackTrace` 文本（含 `Caused by` 链），与折叠/展开状态无关 |

---

## 8. 已知限制

- 只负责展示，不做日志落盘、异常上报（网络）或异常分类。
- 摘要与堆栈文案硬编码为中文，未做国际化。
- 全局处理器不区分「可恢复」与「致命」异常，所有未捕获异常一律弹窗。
- 弹窗为 application-modal，会阻塞当前窗口直到用户确认。
