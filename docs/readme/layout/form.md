# Bean 表单

```java
JForm<User> form = Swinglet.form(user)
        .field("name", "姓名", nameField)
        .field("age", "年龄", ageField)
        .field("role", "角色", roleCombo)
        .field("active", "启用账号", activeSwitch)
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

- `JForm` 只负责 Bean 字段绑定、类型转换、回填、提交校验和回滚，不关心窗口和按钮。
- 可单独嵌入页面：

```java
form.resetFromBean();
if (form.submit()) {
    User edited = form.getBean();
} else {
    String error = form.getErrorMessage();
}
```

- 内置文本框、下拉框、Spinner、Slider、Switch、日期时间选择器和 JLabel 适配。
- 只读字段用 `.display(...)`；自定义组件用 `.field(..., reader, writer)`。
- `.beforeSubmit(Function<T, String>)` 在提交前执行校验：
  - 返回 null/空白：提交成功。
  - 返回错误文字：阻止提交、回滚本次 Bean 写入，`submit()` 返回 false。

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:modalDemo

# 无头生成截图
./gradlew :swinglet-demo:modalSnapshot
```

---

[← 返回组件索引](../README.md)
