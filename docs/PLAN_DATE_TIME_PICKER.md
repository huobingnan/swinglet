# 日期时间选择器规划与实现

> 状态：**P0 已落地（2026-12-13）**。
>
> 目标：自研一个现代风格的 Swing 日期选择组件，替代 SwingX `JXDatePicker`，
> 同时支持日期、日期时间、时间三种模式。

---

## 1. 已确认的决策

| 决策 | 选择 |
| :--- | :--- |
| 时间精度 | 默认分钟；`seconds(true)` 开启秒 |
| 周起始日 | 周一 |
| 确认方式 | DATE 点击日期立即回填并关闭；DATE_TIME / TIME 底部“确定” |
| 选择范围 | 本期只做单值，范围选择放后续 |
| 时间制式 | 24 小时制 |
| 日期约束 | `minDate` / `maxDate` + 今日高亮 |
| 年份/月份 | 日期视图点击“2026年”“12月”进入年/月网格 |
| 组件形态 | 文本编辑框 + 弹出层；不内置范围选择、不做 12 小时制 |

非目标：日期范围、禁用日期 predicate、12 小时 AM/PM、时区转换、多语言资源包。

---

## 2. 组件形态

```text
日期        [ 2026-12-13                              ×  📅 ]
日期时间    [ 2026-12-13 14:30:00                     ×  📅 ]
时间        [ 09:15                                   ×  🕒 ]
```

- 外层是 `JPanel`，内部是一个 FlatLaf `JTextField`。
- 日历/时钟图标作为 FlatLaf trailing component 放在输入框内部。
- FlatLaf 清除按钮与图标共存；清除时同步把值置空。
- 文本可以直接编辑；按 Enter 或失焦时解析。
- 格式错误/超出 min/max：1px 错误色边框 + tooltip，保留原值。

格式：

| 模式 | 默认 | 开启秒 |
| :--- | :--- | :--- |
| `DATE` | `yyyy-MM-dd` | — |
| `DATE_TIME` | `yyyy-MM-dd HH:mm` | `yyyy-MM-dd HH:mm:ss` |
| `TIME` | `HH:mm` | `HH:mm:ss` |

---

## 3. 日期弹出层

### 3.1 日期视图

```text
‹   2026年   12月   ›
一  二  三  四  五  六  日
    1   2   3   4   5   6
 7  8   9  10  11  12  13
14 15  16  17  18  19  20
...
今天     清除
```

- 6×7 日期网格，周一开头。
- 选中日期：accent 圆角背景 + 白字。
- 今日：日期下方一个 accent 小圆点；选中时不重复显示。
- 相邻月份日期：弱化颜色，可点击并自动切换月份。
- `minDate`/`maxDate` 外的日期禁用。
- 头部“年份”“月份”都是可点击按钮：
  - 点击年份 → 12 年网格；
  - 点击月份 → 12 月网格；
  - 年/月网格选中后回到日视图。
- 头部左右箭头按当前视图切换月 / 年 / 12 年页。

### 3.2 月份视图

```text
‹        2026年        ›
 1月   2月   3月
 4月   5月   6月
 7月   8月   9月
10月  11月  12月
今天     清除
```

- 选中月份 accent 背景。
- 点击月份回到日期视图，并保留原来的“日”（超出月份天数时自动收敛到月末）。
- 头部年份可继续点击进入年份视图。

### 3.3 年份视图

```text
‹      2016–2027       ›
2016  2017  2018
2019  2020  2021
2022  2023  2024
2025  2026  2027
今天     清除
```

- 每页 12 年；左右箭头翻页。
- 选中当前年份 accent 背景。
- 点击年份进入月份视图；再点月份回到日期视图。

### 3.4 日期时间 / 时间

- `DATE_TIME`：日期网格 + “时间”选择行（时 / 分 / 可选秒）+ 今天 / 清除 / 取消 / 确定。
- `TIME`：独立的小弹出层，只显示时间选择行 + 现在 / 清除 / 取消 / 确定。
- 24 小时制；`JSpinner` 显示 `00` 格式，支持键盘输入和上下箭头。
- 未开启秒时，值的秒和纳秒归一化为 0，避免“界面看不到秒但值里有秒”。

---

## 4. 架构

```text
buddha.swingnext.component
├── JDateTimePicker           // 对外组件：输入框 + 弹出层协调
├── DateTimePickerMode        // DATE / DATE_TIME / TIME
├── DateTimePickerPopup       // JPopupMenu：日历 + 时间 + footer
├── CalendarPanel             // 日 / 月 / 年三种视图
├── TimePanel                 // 时 / 分 / 秒
├── DateTimeFormats           // 格式化、解析、占位文案
└── DateTimePickerIcons       // 日历/时钟/chevron 矢量图标

buddha.swingnext.builder
└── DateTimePickerBuilder
```

- `component` 继续不依赖 `builder`。
- 弹出层使用 `JPopupMenu`：自动处理 outside click 与 Esc，焦点位于日历按钮。
- 日历按钮使用自绘背景，避免依赖 FlatLaf 按钮 style 的 arc/background 兼容问题。
- 时间行使用 `JSpinner`，保留键盘输入、上下箭头和读屏数值语义。

---

## 5. API

```java
JDateTimePicker date = SwingNext.datePicker(LocalDate.of(2026, 12, 13))
        .minDate(LocalDate.of(2020, 1, 1))
        .maxDate(LocalDate.of(2030, 12, 31))
        .onChange(value -> System.out.println(value))
        .build();

JDateTimePicker dateTime = SwingNext.dateTimePicker()
        .dateTime(LocalDateTime.of(2026, 12, 13, 14, 30))
        .seconds(true)
        .build();

JDateTimePicker time = SwingNext.timePicker(LocalTime.of(9, 15))
        .build();
```

Builder：

| 方法 | 说明 |
| :--- | :--- |
| `date(LocalDate)` / `dateTime(LocalDateTime)` / `time(LocalTime)` | 初始值，类型必须匹配模式 |
| `seconds(boolean)` | DATE_TIME / TIME 开启秒 |
| `minDate(LocalDate)` / `maxDate(LocalDate)` | 日期范围（TIME 模式忽略） |
| `placeholder(String)` | 自定义占位文案 |
| `accent(Color)` | 选中色 |
| `editable(boolean)` | 是否允许直接编辑文本 |
| `onChange(Consumer<Object>)` | 值变化回调，类型与模式一致 |
| `customize(...)` | 继承自 `ComponentBuilder` 的逃生舱 |

运行时：

```java
Object value = picker.getValue();          // LocalDate / LocalDateTime / LocalTime
picker.setValue(value);
picker.clear();
picker.openPopup();
picker.closePopup();
picker.getEditor();                        // 原生 JTextField
picker.minDate(...);
picker.addValueListener(...);
```

---

## 6. 键盘与可访问性

| 区域 | 按键 | 行为 |
| :--- | :--- | :--- |
| 日历日视图 | ← / → | 前后一天 |
| 日历日视图 | ↑ / ↓ | 前后一周 |
| 日历日视图 | Page Up / Page Down | 上/下个月 |
| 日历日视图 | Ctrl+Page Up / Down | 上/下一年 |
| 日历日视图 | Home / End | 本周一 / 本周日 |
| 日历日视图 | Enter / Space | 选择焦点日期 |
| 输入框 | ↓ / Alt+↓ | 打开弹出层 |
| 输入框 | Enter | 提交文本 |
| 弹出层 | Esc | 关闭 |
| 月份/年份网格 | Tab | 在按钮间移动，Enter 选择 |

- 每个日期按钮的 accessible name 是完整日期，例如“2026年12月13日”。
- 选中项 accessible description 为“已选择”。
- 输入框有“日期选择器 / 日期时间选择器 / 时间选择器”的可访问名称。
- 日历按钮有可见的 accent 焦点环；选中不以颜色为唯一信息（描述同步）。
- 所有按钮保留键盘焦点。

---

## 7. 测试与截图

- 单元测试覆盖：
  - 三种模式的格式化/解析；
  - 文本提交、非法文本、范围校验、清空；
  - 年/月选择、闰日收敛、范围 clamp；
  - 时间面板（含秒/不含秒）；
  - Builder 三种工厂与错误类型。
- 无头截图：
  - 字段：`docs/images/datetimepicker-field.png`
  - 日期弹出层：`docs/images/datetimepicker-date.png`
  - 月份视图：`docs/images/datetimepicker-month.png`
  - 年份视图：`docs/images/datetimepicker-year.png`
  - 日期时间弹出层：`docs/images/datetimepicker-datetime.png`
  - 时间弹出层：`docs/images/datetimepicker-time.png`

截图任务：

```bash
./gradlew :swingnext-demo:dateTimePickerSnapshot
./gradlew :swingnext-core:dateTimePickerPopupSnapshot
```

---

## 8. 实现记录

- 三种模式共用 `JDateTimePicker`；Builder 通过工厂确定模式。
- 日期弹出层支持日/月/年三级视图；年份、月份均可点击。
- DATE 即选即关；DATE_TIME / TIME 通过 footer 确定。
- 时间默认分钟，支持可选秒；24 小时制。
- 支持 `minDate` / `maxDate`、今日高亮、清除、文本直接编辑。
- 当前全量测试 **186 个全部通过**（日期选择器新增 21 个）；`clean build` 通过。

### 已知限制

- 范围选择、禁用日期 predicate、12 小时制、时区转换未实现。
- 日历日视图有方向键导航；月份/年份网格目前使用 Tab 导航。
- `JPopupMenu` 的真实窗口焦点/outside click 已按 Swing 标准实现，
  但无头测试无法覆盖真实窗口弹出；需要在 demo 中做一次手工验收。
