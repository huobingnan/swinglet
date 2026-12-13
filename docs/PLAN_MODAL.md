# JModal Bean 编辑模态框规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：接收一个 JavaBean，把字段绑定到编辑/展示组件；确认后把值写回 Bean 并返回 Bean；
> 支持在关闭前执行校验钩子。

---

## 1. API

```java
User edited = SwingNext.modal(user)
        .owner(frame)
        .title("编辑用户")
        .description("修改用户资料")
        .field("name", "姓名", nameField)
        .field("age", "年龄", ageField)
        .field("role", "角色", roleCombo)
        .field("active", "", activeSwitch)
        .display("id", "用户 ID", idLabel)
        .beforeClose(candidate -> {
            if (candidate.getName().isBlank()) {
                return "姓名不能为空";
            }
            if (candidate.getAge() < 0) {
                return "年龄不能为负数";
            }
            return null;
        })
        .showAndWait();
```

- 确认：返回编辑后的 Bean。
- 取消 / Esc / 窗口关闭：返回 `null`。
- `showAndWaitOptional()` 返回 `Optional<T>`。

---

## 2. 字段绑定

字段通过 Bean 属性名绑定：

- 打开时：getter -> 组件。
- 确认时：组件 -> 类型转换 -> setter。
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
| 自定义组件 | 通过 `ModalField.reader/writer` |

支持的类型转换：String、boolean、char、数字、BigDecimal/BigInteger、枚举、
LocalDate/LocalDateTime/LocalTime。

只读字段：

```java
.display("id", "用户 ID", idLabel)
```

只读字段只做打开时的回填，不参与确认写回。

自定义组件：

```java
.field("notes", "备注", notesScroll,
       c -> notesArea.getText(),
       (c, value) -> notesArea.setText(String.valueOf(value)))
```

---

## 3. 关闭前校验钩子

```java
.beforeClose(user -> {
    if (user.getName().isBlank()) {
        return "姓名不能为空";
    }
    return null;
})
```

执行时机：

1. 确认按钮触发。
2. 所有字段读取、类型转换并写入 Bean。
3. 调用 `beforeClose`。
4. 返回 null/空白 -> 关闭并返回 Bean。
5. 返回错误文字 -> 阻止关闭、显示错误、**回滚本次字段写入**，Modal 保持打开。

因此校验函数可以直接读取完整候选 Bean，而失败时不会污染原 Bean。

- 取消 / Esc 不触发校验（取消本来就不保存）。
- 回调用 EDT 执行。
- 回滚只针对本次写入的字段；如果回调自己又修改了 Bean，需要调用方自行处理。

---

## 4. UI

- `JModal` 自身是 `JPanel`，便于无头预览/测试；`showAndWait()` 才创建模态 `JDialog`。
- 表单两列：标签 110px + 组件填充。
- 空标签字段占满整行，适合 `JSwitch`。
- 字段多时自动出现竖向滚动条。
- 底部左侧错误信息，右侧取消/确定。
- 默认宽度 520，可配置 360+；高度超过 640 自动滚动。
- 支持 `.resizable(true)`、`.okText`、`.cancelText`。
- 确认按钮为默认按钮，Esc 取消，窗口关闭等同取消。

---

## 5. 测试与截图

- `JModalTest`：字段回填、类型转换、只读字段、非法数字、校验失败回滚、校验通过返回 Bean。
- `ModalBuilderTest`：标题/描述/按钮/宽度/字段数量。
- `ModalFieldTest`：自定义 reader/writer、只读。
- 截图：

```bash
./gradlew :swingnext-demo:modalSnapshot
```

- demo：

```bash
./gradlew :swingnext-demo:modalDemo
```

当前全量测试 **176 个全部通过**；`clean build` 通过。

---

## 6. 已知限制

- 仅支持单层属性（`name`），不支持 `address.city` 这种嵌套路径。
- Bean 必须是可写 JavaBean；record/不可变对象不支持直接编辑。
- 值转换是通用转换，不包含字段级格式化/国际化。
- 不支持多列表单布局或分组标题。
- 校验钩子只在确认时执行；取消不校验。
