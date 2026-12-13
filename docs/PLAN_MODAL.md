# JForm + JModal 表单与模态框规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：把 Bean 字段绑定、类型转换、回填和校验放进 `JForm`；`JModal` 只负责
> 模态窗口、按钮和结果返回。JForm 可单独嵌入页面，JModal 只做外壳。

---

## 1. 职责划分

```text
JForm<T>                      JModal
├── Bean 属性绑定              ├── JDialog 生命周期
├── 字段组件适配               ├── 标题 / 描述 / 滚动容器
├── 值类型转换                 ├── 任意 JComponent 内容
├── resetFromBean              ├── 取消 / 确定
├── submit + 校验 + 回滚       ├── beforeClose 阻断回调
└── getBean / getErrorMessage  └── onConfirm / onCancel
```

- `JForm` 不创建窗口，也不含按钮，可直接放进任意 Panel。
- `JModal` 不读取 Bean 属性，不关心字段类型；可以承载 JForm，也可以承载任意 JComponent。
- 校验钩子 `beforeSubmit` 属于 JForm；Modal 级别的 `beforeClose` 由调用方组合。

---

## 2. JForm

```java
JForm<User> form = SwingNext.form(user)
        .field("name", "姓名", nameField)
        .field("age", "年龄", ageField)
        .field("role", "角色", roleCombo)
        .display("id", "用户 ID", idLabel)
        .beforeSubmit(candidate -> {
            if (candidate.getName().isBlank()) {
                return "姓名不能为空";
            }
            if (candidate.getAge() < 0) {
                return "年龄不能为负数";
            }
            return null;
        })
        .build();
```

独立使用：

```java
form.resetFromBean();

if (form.submit()) {
    User edited = form.getBean();
} else {
    String error = form.getErrorMessage();
}
```

JForm API：

| 方法 | 说明 |
| :--- | :--- |
| `addField(FormField)` | 添加字段 |
| `resetFromBean()` | 从 Bean 重新回填组件 |
| `submit()` | 读取、转换、写入；成功 true |
| `getErrorMessage()` | 最近一次提交/回填错误 |
| `clearError()` | 清空错误 |
| `getBean()` | 当前 Bean |
| `focusFirstField()` | 聚焦第一个可编辑组件 |
| `beforeSubmit(Function<T,String>)` | 提交前校验钩子 |

---

## 3. 字段绑定

字段通过 Bean 属性名绑定：

- 打开时：getter -> 组件。
- 提交时：组件 -> 类型转换 -> setter。
- Bean 需要可写 getter/setter（JavaBean）；record 不支持直接编辑。

内置适配：

| 组件 | 读取/写入 |
| :--- | :--- |
| `JTextField` / `JTextArea` / `JPasswordField` | 文本 |
| `JFormattedTextField` | `getValue` / `setValue` |
| `JComboBox` | selected item |
| `JSpinner` | value |
| `JSlider` | int |
| `JSwitch` / `JCheckBox` / `JToggleButton` | selected |
| `JDateTimePicker` | LocalDate / LocalDateTime / LocalTime |
| `JLabel` | 文本（通常用于只读展示） |
| 自定义组件 | 通过 `FormField.reader/writer` |

支持的类型转换：String、boolean、char、数字、BigDecimal/BigInteger、枚举、
LocalDate/LocalDateTime/LocalTime。

只读字段：

```java
.display("id", "用户 ID", idLabel)
```

自定义组件：

```java
.field("notes", "备注", notesScroll,
       c -> notesArea.getText(),
       (c, value) -> notesArea.setText(String.valueOf(value)))
```

---

## 4. 提交校验钩子

```java
.beforeSubmit(user -> {
    if (user.getName().isBlank()) {
        return "姓名不能为空";
    }
    return null;
})
```

执行流程：

1. 读取所有字段并转换为属性类型。
2. 写入 Bean。
3. 调用 `beforeSubmit`。
4. 返回 null/空白：提交成功。
5. 返回错误文字：回滚本次写入，设置错误信息，`submit()` 返回 false。

这样校验函数可以读取完整的候选 Bean，失败时不会污染原 Bean。

- 取消/关闭窗口不会调用 `beforeSubmit`。
- 回调用 EDT 执行。
- 回滚只针对本次字段写入；回调自身修改 Bean 的部分需要调用方处理。

---

## 5. JModal

```java
JModal modal = SwingNext.modal(form)
        .owner(frame)
        .title("编辑用户")
        .description("修改用户资料")
        .okText("保存")
        .cancelText("返回")
        .beforeClose(content -> form.submit() ? null : form.getErrorMessage())
        .build();

if (modal.showAndWait()) {
    User edited = form.getBean();
}
```

- 内容：任意 `JComponent`；JForm 只是其中一种。
- 关闭前回调：`beforeClose(Function<JComponent, String>)`。
  - 返回 null/空白：允许关闭。
  - 返回错误文字：阻止关闭并显示错误。
  - 可以在回调里调用 `form.submit()` 完成校验和写回。
- `onConfirm(Runnable)` 在回调通过后执行；`onCancel(Runnable)` 在取消/Esc/窗口关闭时执行。
- `showAndWait()` 返回 `boolean`：确认 true，取消/关闭 false。
- 取消 / Esc / 窗口关闭不会调用 `beforeClose`。
- 默认宽度 520，可配置 360+；高度超过 640 自动滚动。
- 确认按钮是默认按钮，Esc 取消。

---

## 6. UI

- JForm 两列：标签 110px + 组件填充。
- 空标签字段占满整行，适合 `JSwitch`。
- 字段多时由 JModal 提供竖向滚动条。
- JModal 底部左侧错误信息，右侧取消/确定。
- JModal 自身是 JPanel，便于无头预览/测试；`showAndWait()` 才创建 JDialog。

---

## 7. 测试与截图

- `JFormTest`：字段回填、类型转换、只读字段、非法数字、校验失败回滚、校验通过。
- `JModalTest`：任意内容、确认、beforeClose 阻断、onConfirm/onCancel、取消状态。
- `FormBuilderTest` / `ModalBuilderTest` / `FormFieldTest`：Builder 与字段模型。
- 截图：

```bash
./gradlew :swingnext-demo:modalSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:modalDemo
```

当前全量测试 **203 个全部通过**；`clean build` 通过。

---

## 8. 已知限制

- 仅支持单层属性（`name`），不支持 `address.city` 这种嵌套路径。
- Bean 必须是可写 JavaBean；record/不可变对象不支持直接编辑。
- 值转换是通用转换，不包含字段级格式化/国际化。
- JForm 不支持多列表单布局或分组标题。
- JForm 的校验钩子只在提交时执行；Modal 的 beforeClose 只在确认关闭时执行，取消不校验。
