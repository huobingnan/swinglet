# 日期时间选择器

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JDateTimePicker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

JDateTimePicker date = Swinglet.datePicker(LocalDate.of(2026, 12, 13))
        .minDate(LocalDate.of(2020, 1, 1))
        .maxDate(LocalDate.of(2030, 12, 31))
        .build();

JDateTimePicker dateTime = Swinglet.dateTimePicker()
        .dateTime(LocalDateTime.of(2026, 12, 13, 14, 30))
        .seconds(true)
        .build();

JDateTimePicker time = Swinglet.timePicker(LocalTime.of(9, 15))
        .build();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.date(LocalDate)` / `.dateTime(LocalDateTime)` / `.time(LocalTime)` | 设置当前值（类型与模式一致） |
| `.seconds(boolean)` | 是否显示秒（默认只到分钟） |
| `.minDate(LocalDate)` / `.maxDate(LocalDate)` | 可选范围 |
| `.placeholder(String)` | 占位文字 |
| `.accent(Color)` | 自定义强调色 |
| `.editable(boolean)` | 是否允许直接编辑文本 |
| `.onChange(Consumer<Object>)` | 值变化回调 |

## 说明

- 三种模式：`DATE` / `DATE_TIME` / `TIME`，值分别是 `LocalDate` / `LocalDateTime` / `LocalTime`。
- 日期视图点击“2026年”“12月”进入年份/月份网格。
- DATE 点击日期立即回填并关闭；DATE_TIME / TIME 使用底部“确定”。
- 默认分钟，`.seconds(true)` 开启秒；24 小时制；周一开头。
- 支持 `minDate` / `maxDate`、今日高亮、清除、直接编辑文本。
- 文本格式错误或超出范围时显示 1px 错误边框，不覆盖原值。

月份视图与年份视图：

| 月份视图 | 年份视图 |
| :--- | :--- |
| ![月份](../../images/datetimepicker-month.png) | ![年份](../../images/datetimepicker-year.png) |

日期时间与时间模式：

| 日期时间 | 时间 |
| :--- | :--- |
| ![日期时间](../../images/datetimepicker-datetime.png) | ![时间](../../images/datetimepicker-time.png) |

## 截图

![日期时间选择器字段](../../images/datetimepicker-field.png)

![日期弹出层](../../images/datetimepicker-date.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:dateTimePicker

# 无头生成截图
./gradlew :swinglet-demo:dateTimePickerSnapshot
```

---

[← 返回组件索引](../README.md)
