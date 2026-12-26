# swinglet

渐进式、零侵入、融合的 Swing UI 快速开发框架。

- **渐进式**：所有 Builder 的 `build()` 都返回 Swing 原生组件，学习成本低。
- **零侵入**：不改变既有 Swing 开发方式，原生组件、原生监听器随时可用。
- **融合**：整合 FlatLaf、MigLayout、modal-dialog、SwingX 的能力。
- **单一工厂**：所有组件和图标从 `Swinglet.*` 一个入口进入，不维护多个分散工厂。
- **聚合入口**：`swinglet-all` 聚合核心组件、图标引擎和图标库，通常只需依赖这一个模块。
- **图片查看器**：内置 `JImageViewer`，支持缩放、拖动、旋转、目录导航、缩略图、全屏、幻灯片。
- **事件总线**：`JEventPanel` 在挂载/卸载时自动注册/反注册 EventBus，跨组件通信不再手工管理订阅。
- **多选组件**：`JMultiSelectComboBox` 支持搜索、复选框、全选/反选/清空、禁用项和摘要展示。
- **下拉菜单**：`JDropdown` 支持点击/悬停/右键触发、12 种位置、子菜单、禁用项和自定义弹层。
- **日志视图**：`JLogView` 只读展示流式日志，支持 ANSI 颜色、等级着色、自动跟随和有界缓冲。
- **SVG 图标**：独立 `swinglet-icon` 模块把 SVG 渲染为标准 `Icon`，使用 FlatLaf SVG 能力但不暴露其类型。
- **Ant Design 图标库**：`swinglet-icon-antd` 内置 Ant Design Icons 4.6.0 的 Outlined / Filled 图标。

![JImageViewer](docs/images/jimageviewer.png)

## 当前进度

**已跑通**：

- M0：Builder 核心抽象、统一 `Swinglet` 工厂、Button / Label / TextField / Panel / Frame。
- `TextField`：FlatLaf 前置/后置图标与组件、数字输入、正则校验、内容内边距、聚焦全选、清除按钮。
- `PasswordField`：reveal 按钮、Caps Lock 提示、自定义回显字符、前置/后置、正则校验。
- `JDateTimePicker`：日期 / 日期时间 / 时间三种模式，年月可点击进入网格，支持秒、min/max 和今日高亮。
- `JSwitch`：带图标和提示文字的开关，支持选中态图标、动画、键盘和禁用状态。
- `JDescription`：只读描述列表，支持多列、跨列、分组、边框和自定义组件值。
- `JLoading`：全局/目标组件 Loading 遮罩，拦截鼠标键盘，支持超时自动关闭。
- `JNotification`：右上角通知卡片，支持类型、操作按钮、自动关闭和进度线。
- `JMessage`：顶部居中轻量消息，图标 + 文本，自动消失，支持加载态。
- `JDrawer`：上/右/下/左滑入抽屉，带遮罩、Esc、焦点恢复和滑出动画。
- `JSteps`：水平/垂直步骤条，支持完成/进行中/等待/错误、自定义图标和点击切换。
- `JTransfer`：左右穿梭框，支持搜索、全选、禁用项、目标 key 和自定义行内容。
- `JPagination`：分页器，支持页码省略、每页条数、快速跳页，可直接绑定 JTable。
- `JTreeSelect`：树选择器，支持搜索、多选、树形复选框、禁用节点和清空。
- `JForm`：Bean 表单，负责字段绑定、类型转换、回填、提交校验与回滚。
- `JModal`：通用模态窗口外壳，接收任意 JComponent，支持关闭前阻断回调。
- `JConfirmPopover`：锚定确认弹层，支持箭头、危险操作、同步/异步确认和加载态。
- `JDropdown`：锚定菜单，支持多种触发方式、自动避让屏幕边缘、子菜单、分隔线和危险项。
- `JLogView`：只读流式日志视图，支持任意线程追加、ANSI SGR、回车进度覆写、最大行数裁剪、
  自动跟随与暂停提示；`ProcessLogPump` 独立适配 `ProcessBuilder` 的 stdout / stderr。
- SwingX 核心增强组件：`xTable` / `xTree` / `xList` / `xComboBox` / `xDatePicker` /
  `xMonthView` / `xBusyLabel` / `xHyperlink` / `xSearchField` / `xStatusBar` /
  `xTaskPane` / `xTaskPaneContainer` / `xCollapsiblePane` / `xTitledPanel` / `xHeader`。
- `JImageViewer`：打开/异步加载、适应窗口、滚轮/按钮缩放、拖动平移、视图旋转、状态栏、
  目录上一张/下一张、缩略图胶片条、全屏、幻灯片、拖放、键盘快捷键。
- `JEventPanel`：`Swinglet.panel(...)` 默认构建，`addNotify` 注册 EventBus、
  `removeNotify` 反注册、`dispose` 清理；`on(Class, Consumer)` handler 保证在 EDT。
- `JMultiSelectComboBox`：搜索、复选框列表、全选/反选/清空、禁用项、摘要文本、立即生效；
  `JPopupMenu` 内含搜索框和操作栏。
- `JAudioPlayer`：BAR / COMPACT 布局、波形 seek、异步打开、播放/暂停/停止/循环、
  音量/静音、拖放、状态/进度监听；WAV/AU/AIFF 开箱即用。
- `swinglet-icon`：独立 SVG 图标模块，支持 classpath 资源、URL、文件与固有/指定尺寸，
  返回标准 `javax.swing.Icon`；支持亮暗变体和 `currentColor`；通过 `IconLibrary` 类型化句柄、
  `IconLibraryProvider` SPI 和 `IconLibraries` 门面发现第三方图标库，不向外暴露 FlatLaf/JSVG 类型。
- `swinglet-icon-antd`：封装 Ant Design Icons 4.6.0 的 Outlined 447 个、Filled 251 个图标，
  通过枚举目录和 SPI 库句柄 `AntdIconLibrary.ANTD` 返回标准 `Icon`；资源归一化为 `currentColor`
  和 24px 固有尺寸。
- `swinglet-all`：迁入统一入口 `Swinglet` 并提供应用侧图标 API，包含图标库查询、图标库图标
  和直接 SVG 图标的创建。

下一步：音频播放列表/自动折叠/加载动画/流式引擎、M1/M2 常用组件与弹框/主题、
SwingX 进阶组件、查看器进阶（EXIF/动图等）。
详见 [docs/PLAN.md](docs/PLAN.md)、
[docs/PLAN_SWINGX_IMAGE.md](docs/PLAN_SWINGX_IMAGE.md) 与
[docs/PLAN_EVENT_BUS.md](docs/PLAN_EVENT_BUS.md)。

多选 ComboBox 的实现见 [docs/PLAN_MULTI_SELECT_COMBOBOX.md](docs/PLAN_MULTI_SELECT_COMBOBOX.md)。

包结构约定见 [docs/PACKAGE_STRUCTURE.md](docs/PACKAGE_STRUCTURE.md)。

## 环境要求

- JDK 17
- Gradle 8.x（已提供 Wrapper）

> 说明：MigLayout 11.4.3 为 Java 11 字节码，兼容 JDK 17；11.5.x 需要 Java 21，
> 因此本项目固定使用 11.4.3。

## 快速开始

应用侧依赖 `swinglet-all`。`Swinglet` 位于该模块，包名仍为 `buddha.swinglet`；只依赖
`swinglet-core` 时可直接使用各个 Builder。

### 在本地其他工程中使用

先在 swinglet 仓库根目录把库模块发布到 `GRADLE_USER_HOME` 下的本地 Maven 仓库
（默认 `~/.gradle/maven-repository`，本机环境是 `~/env/maven-local-repo/maven-repository`）：

```bash
./gradlew publish
```

这会安装 `swinglet-core`、`swinglet-icon`、`swinglet-icon-antd` 和 `swinglet-all`
（坐标为 `buddha:<module>:<version>`，当前版本 `0.0.1`）。本机已在
`$GRADLE_USER_HOME/init.d/` 注册该仓库，因此其他本地 Gradle 工程只需依赖聚合模块：

```groovy
dependencies {
    implementation 'buddha:swinglet-all:0.0.1'
}
```

注意 `GRADLE_USER_HOME` 本身是 Gradle 的缓存目录，不是 Maven 本地仓库；
`mavenLocal()` 默认读取的是 `~/.m2/repository`，与本仓库无关。没有该 init 脚本时，
需要在 `repositories` 中显式加上仓库地址：

```groovy
repositories {
    maven { url = uri("${gradle.gradleUserHomeDir}/maven-repository") }
    mavenCentral()
}
```

```java
import buddha.swinglet.Swinglet;

public final class QuickStart {

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(QuickStart::show);
    }

    private static void show() {
        Swinglet.frame("swinglet")
                .size(640, 360)
                .center()
                .content(Swinglet.panel("fill, insets 24")
                        .add(Swinglet.label("Hello, swinglet").title())
                        .add(Swinglet.button("确定")
                                .primary()
                                .onClick(event -> System.out.println("clicked"))
                                .build())
                        .build())
                .show();
    }
}
```

### 图标

应用侧依赖 `swinglet-all` 后，统一通过 `Swinglet` 使用由 SPI 发现的图标库或直接加载 SVG：

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.icon.antd.AntdIconLibrary;

import javax.swing.Icon;
import javax.swing.JButton;

Icon home = Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", 16);
Icon star = Swinglet.icon(AntdIconLibrary.ANTD, "star-filled"); // 默认 24 逻辑像素
Icon save = Swinglet.svg("icons/save.svg", 16, 16);

JButton button = Swinglet.button("保存")
        .icon(save)
        .build();
```

- `icon(library, name[, size])` 接受类型化的图标库句柄（如 `AntdIconLibrary.ANTD`）和图标名；
  图标库由第三方模块通过 SPI 注册。`iconLibraries()` 返回已发现的库句柄，`iconNames(library)`
  返回该库支持的图标名。库定位不使用字符串，传错库会在编译期报错。
- 图标名仍是 `String`；需要逐图标编译期安全时可以直接使用 `AntdIcons` 等图标库枚举。
- `svg(...)` 支持 classpath 资源、URL 和本地文件；不传宽高时使用 SVG 固有尺寸，显式宽高按
  逻辑像素由 FlatLaf 缩放。需要自定义 `ClassLoader` 等高级能力时继续使用 `SvgIcons`。
- 颜色、尺寸、错误语义和底层 `SvgIcons` / `IconLibraries` 能力见下文及
  [swinglet-icon/README.md](swinglet-icon/README.md)。

#### 图标库 SPI

`swinglet-icon` 用 `IconLibrary` 表示类型化的图标库句柄，用 `ServiceLoader` 发现提供者：

```java
public interface IconLibrary {
    String id();                        // 例如 "antd"
    Set<String> iconNames();            // 例如 "home-outlined"
    Icon icon(String name, int size);   // 标准 Icon，逻辑像素边长
}

public interface IconLibraryProvider {
    IconLibrary library();              // 通常返回图标库导出的枚举常量
}
```

每个图标库导出一个实现 `IconLibrary` 的枚举常量（如 `AntdIconLibrary.ANTD`），
并提供一个 public、带 public 无参构造的 `IconLibraryProvider` 类，在
`META-INF/services/buddha.swinglet.icon.IconLibraryProvider` 中注册。ServiceLoader 不能直接
实例化枚举，因此由 Provider 返回枚举常量。提供者放入 classpath 后由 `IconLibraries` 自动发现：

```java
List<IconLibrary> libraries = IconLibraries.libraries();
Set<String> names = IconLibraries.iconNames(AntdIconLibrary.ANTD);
Icon icon = IconLibraries.icon(AntdIconLibrary.ANTD, "home-outlined", 16);
```

- 图标库实现通常调用 `SvgIcons.resource(...)` 渲染自带的 SVG 资源。库标识用于内部唯一性校验，
  不是门面的查询参数；应用直接使用枚举常量等类型化句柄定位库。
- 传入未通过 SPI 注册的句柄、未知图标名、非正尺寸抛 `IllegalArgumentException`；空参数抛
  `NullPointerException`；提供者加载失败、重复库标识或元数据错误抛 `IllegalStateException`。
- 默认尺寸为 24 逻辑像素。`IconLibraries` 只返回库句柄、图标名和标准 `Icon`，不暴露 FlatLaf
  或 JSVG 类型。发现使用当前线程上下文类加载器，提供者模块需对其可见；发现结果仅在成功后缓存。
- `SvgIcons` 继续提供独立 SVG 来源加载：`resource(...)` 读取 classpath 资源，`of(URL)` /
  `of(Path)` 读取 URL 或本地文件；classpath 资源支持 `_dark` 亮暗变体，图标中的
  `currentColor` 跟随组件前景色，非正尺寸或损坏 SVG 在创建时即报 `IllegalArgumentException`。

#### Ant Design 图标库

`swinglet-icon-antd` 在 `swinglet-icon` 之上内置 Ant Design Icons 4.6.0，导出类型化库句柄
`AntdIconLibrary.ANTD`（由 `AntdIconLibraryProvider` 注册）；`swinglet-all` 默认包含它：

```java
import buddha.swinglet.icon.antd.AntdIconLibrary;
import buddha.swinglet.icon.antd.AntdIcons;

Icon viaSpi = Swinglet.icon(AntdIconLibrary.ANTD, "search-outlined", 16);
Icon typed = AntdIcons.Outlined.SEARCH.icon(16);
Icon star = AntdIcons.Filled.STAR.icon(24);
```

- SPI 图标名为 `<源名>-outlined` 或 `<源名>-filled`，共 698 个；`AntdIcons.Outlined`（447 个）
  和 `AntdIcons.Filled`（251 个）类型化枚举继续可用，常量名由上游文件名转为 `UPPER_SNAKE`。
- 图标使用 `currentColor`，颜色跟随组件前景色和 FlatLaf 主题；TwoTone 图标使用固定
  颜色，本模块暂不包含。
- 只使用图标库时可依赖 `swinglet-icon-antd`（它会导出 `swinglet-icon` API）；上游版本、
  资源归一化、重新生成和 MIT 许可说明见 [swinglet-icon-antd/README.md](swinglet-icon-antd/README.md)。

### SwingX 增强组件

SwingX 组件统一使用 `x` 前缀，和标准 Swing 组件区分：

```java
import buddha.swinglet.Swinglet;
import org.jdesktop.swingx.JXTable;

JXTable table = Swinglet.xTable(
                new Object[][]{{"Alice", "Admin"}, {"Bob", "User"}},
                new String[]{"Name", "Role"})
        .columnControl(true)
        .packAll()
        .build();
```

### 图片查看器

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JImageViewer;

import java.io.File;

JImageViewer viewer = Swinglet.imageViewer()
        .thumbnails(true)
        .build();

viewer.open(new File("photo.jpg"));
```

### 文本输入增强

`TextFieldBuilder` 提供 FlatLaf 的前置/后置能力、数字输入和正则校验，底层仍是原生 `JTextField`。

```java
import buddha.swinglet.Swinglet;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JTextField;

JTextField search = Swinglet.textField()
        .placeholder("搜索组件、文档…")
        .leadingIcon(new FlatSVGIcon("icons/search.svg", 16, 16))
        .trailingComponent(Swinglet.button("搜索").ghost())
        .clearButton(true)
        .padding(6, 4, 6, 4)
        .selectAllOnFocus(true)
        .build();
```

- `leadingIcon` / `trailingIcon`：输入框内左右图标。
- `leadingComponent` / `trailingComponent`：输入框内左右组件，可直接传入 Builder。
- 同一侧的图标与组件互斥，后调用的生效；清除按钮可与后置组件共存。
- `padding(Insets)` 设置内容内边距；`selectAllOnFocus` 控制聚焦时是否全选。

#### 数字输入

```java
JTextField quantity = Swinglet.textField()
        .number(false)          // 整数，不允许负号
        .trailingComponent(Swinglet.label("个").muted())
        .build();

JTextField price = Swinglet.textField()
        .number(2)              // 最多两位小数，允许负号
        .leadingComponent(Swinglet.label("￥").muted())
        .build();
```

- `number()`：整数，允许负号；`number(maxFractionDigits)`：小数。
- `number(maxFractionDigits, allowNegative)`：完整控制小数位和负号。
- 编辑时通过 `DocumentFilter` 过滤，只接受数字、负号和小数点；不支持千分位，
  被拒绝的编辑保留原内容。

#### 正则校验

```java
JTextField phone = Swinglet.textField()
        .placeholder("11 位手机号")
        .regex("1\\d{10}", "请输入 11 位手机号")
        .onValidation(valid -> submit.setEnabled(valid))  // submit 为表单提交按钮
        .build();
```

- 完整匹配；文本变化时立即校验，空文本视为通过。
- 不匹配时切换为 1px 错误色边框，不叠加 FlatLaf 的粗 outline 环；聚焦时焦点环同色，
  总粗细与普通聚焦一致。
- tooltip 与可访问描述同步为错误提示；恢复匹配后还原原样式和提示。
- `onValidation` 只在文本变化时回调，构建时不回调。

![文本输入增强](docs/images/textfield.png)

### 密码框增强

```java
import buddha.swinglet.Swinglet;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JPasswordField;

JPasswordField password = Swinglet.passwordField()
        .placeholder("请输入密码")
        .leadingIcon(new FlatSVGIcon("icons/lock.svg", 16, 16))
        .showRevealButton(true)     // 眼睛按钮，临时显示明文
        .showCapsLock(true)         // Caps Lock 提示；FlatLaf 默认开启
        .clearButton(true)
        .echoChar('●')
        .build();
```

- 复用文本输入的全部 FlatLaf 能力：placeholder、清除按钮、前置/后置图标与组件、内边距、
  聚焦全选。
- `showRevealButton` 开启密码 reveal 按钮；`showCapsLock` 控制 Caps Lock 提示。
- `echoChar` 自定义回显字符。
- `regex` / `onValidation` 同样可用；`onChange` 回调 `char[]`，不直接暴露 String。

![密码框增强](docs/images/passwordfield.png)

### 开关

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JSwitch;

JSwitch notifications = Swinglet.switchButton("通知")
        .hint("接收桌面通知和声音提醒")
        .icon(bellIcon)
        .selected(true)
        .onChange(on -> status.setText(on ? "已开启" : "已关闭"))
        .build();
```

- 左侧图标、标题和提示文字，右侧开关轨道。
- 支持 `.selectedIcon(iconOn)` 在选中时替换图标。
- 支持 `.label(JComponent)` 自定义前置标签组件。
- 集成到 JForm 等已有字段标签的表单时，用 `.showLabel(false)` 隐藏内建标题/提示；
  `.compact()` 同时隐藏标签和图标，只保留轨道。
- 点击整行或开关本身切换，Space / Enter 切换；带 150ms 滑动动画。
- `.onChange(Consumer<Boolean>)` 监听状态，`.onAction(...)` 监听用户点击。
- `.hint(String)` 是标题下方的可见提示；需要悬浮提示时仍可用 `.tooltip(...)`。
- `.accent(Color)` 自定义开启态主色；禁用状态自动弱化。

![开关](docs/images/switch.png)

### 描述列表

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JDescription;

JDescription description = Swinglet.description()
        .title("订单详情")
        .extra(Swinglet.button("复制").ghost().build())
        .columns(3)
        .item("Product", "Cloud Database")
        .item("Billing Mode", "Prepaid")
        .item("Automatic Renewal", "YES")
        .item("Order time", "2018-04-24 18:00:00")
        .item("Usage Time", "2019-04-24 18:00:00", 2)
        .item("Status", runningLabel, 3)
        .section("Config Info")
        .item("Region", "cn-hangzhou")
        .build();
```

- 只读信息展示：多列、跨列、整行分组标题。
- 默认 3 列、带边框、标签在上；可切换无边框和 `HORIZONTAL`（标签在左）。
- 值支持字符串、`Icon` 或任意 Swing 组件，状态标签、徽章、按钮都可以直接放入。
- 标题右侧可通过 `.extra(Component)` 放操作按钮。
- 自动跟随 FlatLaf 亮暗主题。

![描述列表](docs/images/description.png)

### 日期时间选择器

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

- 三种模式：`DATE` / `DATE_TIME` / `TIME`，值分别是 `LocalDate` / `LocalDateTime` / `LocalTime`。
- 日期视图点击“2026年”“12月”进入年份/月份网格。
- DATE 点击日期立即回填并关闭；DATE_TIME / TIME 使用底部“确定”。
- 默认分钟，`.seconds(true)` 开启秒；24 小时制；周一开头。
- 支持 `minDate` / `maxDate`、今日高亮、清除、直接编辑文本。
- 文本格式错误或超出范围时显示 1px 错误边框，不覆盖原值。

![日期时间选择器字段](docs/images/datetimepicker-field.png)

![日期弹出层](docs/images/datetimepicker-date.png)

月份视图与年份视图：

| 月份视图 | 年份视图 |
| :--- | :--- |
| ![月份](docs/images/datetimepicker-month.png) | ![年份](docs/images/datetimepicker-year.png) |

日期时间与时间模式：

| 日期时间 | 时间 |
| :--- | :--- |
| ![日期时间](docs/images/datetimepicker-datetime.png) | ![时间](docs/images/datetimepicker-time.png) |

### 音频播放器

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JAudioPlayer;

import java.io.File;

JAudioPlayer player = Swinglet.audioPlayer(new File("music/midnight-city.wav"))
        .waveform(true)          // 波形 seek
        .volume(0.8f)
        .loop(false)
        .autoplay(true)
        .onStateChange(state -> System.out.println(state))
        .build();

// 紧凑布局
JAudioPlayer compact = Swinglet.audioPlayer(new File("music/midnight-city.wav"))
        .compact()
        .waveform(true)
        .build();
```

- `BAR`：完整横向播放条，适合底部常驻。
- `COMPACT`：紧凑条（约 380×64），适合侧栏、列表和空间受限区域。
- 波形：异步提取音频峰值，作为 seek 条显示；未开启或提取失败时自动回落为普通滑轨。
- 进度指示器是 4px 宽的 accent 竖条，落在已播放/未播放分界线上；滑块每次重绘都会先铺
  父级底色，拖动不会留下拖影或残影。
- 打开文件在后台线程执行，不阻塞 EDT；支持拖放本地音频文件。
- `WAV / AU / AIFF` 开箱即用；MP3 需要安装 Java Sound SPI，例如：

  ```groovy
  dependencies {
      runtimeOnly 'com.googlecode.soundlibs:mp3spi:1.9.5.4'
  }
  ```

  `mp3spi` 为 LGPL 2.1，核心不默认打包。
- 运行时 API：`open(File)`、`play()`、`pause()`、`stop()`、`seek(Duration)`、`setVolume()`、
  `setLoop()`、`setWaveformVisible()`、`dispose()`。
- 监听器：`onStateChange`、`onProgress`、`onError`、`onTrackChange`。
- 播放列表、自动折叠、加载动画、时间气泡、流式引擎在 P1。

![音频播放器](docs/images/audioplayer.png)

### Dropdown

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.DropdownItem;
import buddha.swinglet.component.DropdownTrigger;
import buddha.swinglet.component.JDropdown;

JDropdown dropdown = Swinglet.dropdown()
        .trigger(Swinglet.button("更多操作").build())
        .triggerMode(DropdownTrigger.CLICK)
        .item("edit", "编辑", () -> editRecord())
        .divider()
        .item(DropdownItem.of("delete", "删除").danger()
                .onClick(() -> deleteRecord()))
        .build();
```

- 默认悬停打开，也可设置点击、右键或多个触发方式。
- 支持上下左右 12 种位置，并可自动避开屏幕边缘。
- `DropdownItem` 支持图标、禁用态、危险操作、分隔线和级联子菜单；也可用 `popupContent(...)` 自定义弹层。
- 可通过 `setOpen` / `onOpenChange` 控制和监听开关，通过 `onSelect` 获取选中的菜单项。

### 日志视图

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JLogView;
import buddha.swinglet.component.LogLevel;
import buddha.swinglet.component.ProcessLogPump;

import java.util.concurrent.CompletableFuture;

JLogView log = Swinglet.logView()
        .maxLines(5000)
        .wrap(true)
        .build();
log.appendLine("服务启动", LogLevel.INFO);
log.append("\u001B[1;33m警告内容\u001B[0m\n", LogLevel.WARN);

Process process = new ProcessBuilder("git", "status").start();
ProcessLogPump pump = ProcessLogPump.attach(process, log);
CompletableFuture.allOf(pump.completion(), process.onExit())
        .thenRun(() -> Swinglet.onEdt(() ->
                log.appendLine("进程已退出，退出码 " + process.exitValue(), LogLevel.INFO)));
```

- 只读但可选择复制，支持从任意线程追加文本、ANSI SGR 颜色、等级着色、回车进度覆写和换行开关。
- 只保留最近 `maxLines` 行；默认跟随最新日志，向上滚动后暂停并显示“回到底部”。
- `JLogView` 不依赖进程或日志框架；`ProcessLogPump` 是独立的 `ProcessBuilder` 适配器，
  标准输出以 INFO、错误输出以 ERROR 转发，不负责启动或销毁进程。
- 可用 `ProcessLogPump.attach(process, log, charset)` 指定字符集；需要严格合并流顺序时，
  可使用 `ProcessBuilder.redirectErrorStream(true)`。

![日志视图](docs/images/logview.png)

### 确认 Popover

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

- 锚定在触发组件旁，自动选择上方/下方，并带箭头指向锚点。
- 可用 `.placement(PopoverPlacement.AUTO/BOTTOM/TOP)` 指定自动、下方或上方。
- 标题 + 说明 + 取消/确认；危险操作用红色确认按钮，默认焦点在“取消”。
- 支持同步确认和异步确认；异步期间显示“处理中…”和进度条，失败时保持打开并显示错误。
- Esc 或点击外部关闭；`onConfirm` / `onCancel` / `onOpenChange` 回调。
- 内容最大宽度默认 320px，说明按字体自动换行。

| 默认确认 | 危险操作 |
| :--- | :--- |
| ![默认确认](docs/images/confirm-popover-default.png) | ![危险操作](docs/images/confirm-popover-danger.png) |

异步处理中：

![异步处理中](docs/images/confirm-popover-busy.png)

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

### 全局 Loading

```java
import buddha.swinglet.Swinglet;

import java.time.Duration;

Swinglet.loading()
        .text("Loading")
        .timeout(Duration.ofSeconds(10))
        .onTimeout(() -> status.setText("加载超时"))
        .show(cardPanel);          // 只遮住目标组件

Swinglet.loading()
        .text("Loading")
        .timeout(Duration.ofSeconds(10))
        .showGlobal();             // 遮住当前活动窗口

Swinglet.loading().close();
```

- 作用于目标组件或当前活动窗口；也可 `showGlobal(window)` 指定窗口。
- 显示期间拦截鼠标、滚轮、键盘和焦点，被遮挡区域不能点击或响应快捷键。
- 支持 `.timeout(Duration)` 超时自动关闭和 `.onTimeout(...)` 回调。
- 亮暗主题自适应遮罩；2×2 圆点 + `Loading` 文本动画。
- 遮罩只覆盖目标可见区域，并跟随滚动/布局变化。

![全局 Loading](docs/images/loading.png)

### 通知

```java
JNotification notification = Swinglet.notification("保存成功")
        .message("用户资料已更新")
        .success()
        .timeout(Duration.ofSeconds(4))
        .action("查看", () -> openDetails())
        .show(frame);

notification.close();
```

- 右上角堆叠显示，不阻塞通知之外的交互。
- 支持 `info` / `success` / `warning` / `error` 四种类型图标和颜色。
- 可配置宽度、超时时间、操作按钮和 `onClose` 回调。
- 自动关闭时卡片底部显示类型色进度线。
- 关闭按钮、超时、操作关闭都会触发 `onClose`；`timeout(0)` 不自动关闭。
- 通知按窗口独立堆叠，窗口 resize 自动重新布局。

![通知](docs/images/notification.png)

### 轻量消息

```java
JMessage message = Swinglet.message("This is a success message")
        .success()
        .duration(Duration.ofSeconds(3))
        .show(frame);

message.close();
```

- 顶部居中堆叠，不阻塞其他操作。
- `info` / `success` / `warning` / `error` / `loading` 五种类型。
- 默认 3 秒自动消失；`duration(0)` 常驻，可手动 `close()`。
- 文字自动换行；加载态图标持续旋转。
- 不抢焦点，不包含标题和操作按钮；复杂通知请用 `JNotification`。

![轻量消息](docs/images/message.png)

### 抽屉

```java
JDrawer drawer = Swinglet.drawer(content)
        .title("订单详情")
        .description("右侧抽屉")
        .placement(DrawerPlacement.RIGHT)
        .size(380)
        .footer(actions)
        .closeOnMaskClick(true)
        .onClose(() -> status.setText("已关闭"))
        .build();

drawer.open(frame);
drawer.close();
```

- 支持 `TOP` / `RIGHT` / `BOTTOM` / `LEFT` 四个方向。
- 左右设置宽度，上下设置高度；内容区自动滚动。
- 带遮罩、180ms 滑入/滑出动画，点击遮罩或按 Esc 关闭。
- 打开后焦点进入抽屉，关闭后恢复原焦点；遮罩拦截鼠标点击。
- 内容可以是任意 `JComponent`，标题、描述和 footer 均可选。

![抽屉](docs/images/drawer.png)

### 步骤条

```java
JSteps steps = Swinglet.steps()
        .current(1)
        .item("填写信息", "填写用户基础资料")
        .item("确认订单", "核对商品、地址和金额")
        .item("完成", "提交后等待发货")
        .build();
```

- 支持水平/垂直、`small()` 小尺寸和 `clickable(true)` 点击切换。
- 状态：`WAIT` / `PROCESS` / `FINISH` / `ERROR`，未显式设置时按 `current` 推导。
- 支持 `StepItem.status(...)` 覆盖单步状态、`StepItem.icon(...)` 自定义图标。
- 标题和描述按可用列宽自动换行；连接线随完成状态变色。
- `onChange(IntConsumer)` 在点击切换时回调，`setCurrent` 编程调用不触发。

![步骤条](docs/images/steps.png)

### 穿梭框

```java
JTransfer<String> transfer = Swinglet.transfer(List.of(
                TransferItem.of("alice", "Alice").description("产品设计师"),
                TransferItem.of("bob", "Bob").description("前端工程师"),
                TransferItem.of("carol", "Carol").description("后端工程师")))
        .targetKeys(List.of("bob"))
        .titles("待选成员", "项目成员")
        .onChange((source, target) -> System.out.println(target))
        .build();
```

- 左右双列表，中间 `›` / `‹` 移动选中项。
- 支持搜索、全选、禁用项和空状态。
- 选中状态按 key 维护，切换搜索条件不丢失。
- 支持 `targetKeys(...)` 初始化右侧数据。
- 支持 `renderer(...)` 自定义行内容，复选框由组件统一绘制。
- `onChange` 在移动后返回左右两侧的值列表。

![穿梭框](docs/images/transfer.png)

### 分页器 + JTable

```java
PagedTableModel paged = new PagedTableModel(sourceModel, 8);
JTable table = new JTable(paged);

JPagination pagination = Swinglet.pagination(paged)
        .pageSizeOptions(8, 16, 24)
        .showSizeChanger(true)
        .showQuickJumper(true)
        .showTotal(total -> "共 " + total + " 条")
        .onChange((page, size) -> status.setText(page + "/" + size))
        .build();
```

- `PagedTableModel` 只向 JTable 暴露当前页数据，自动完成行号映射和编辑透传。
- `JPagination.bind(paged)` 双向同步页码、每页条数和总行数。
- 源 `TableModel` 增删/修改后自动重新计算页数并刷新表格。
- 支持页码省略、上一页/下一页、每页条数选择、快速跳页和总数文案。
- 可独立使用，也可作为 JTable 底部 footer。

![分页器](docs/images/pagination.png)

### 表格 / 分页表格

```java
// 纯表格：自带 FlatLaf 表格外观（行高、横向分隔线、圆角选中）
JTable table = Swinglet.table(sourceModel)
        .rowHeight(40)
        .horizontalLines(true)
        .roundedSelection(true)
        .build();

// 分页表格：表格 + 滚动区 + 分页条一体，默认开启跨页排序
JPagedTable paged = Swinglet.pagedTable(sourceModel)
        .pageSize(8)
        .pageSizeOptions(8, 16, 24)
        .showSizeChanger(true)
        .showQuickJumper(true)
        .showTotal(total -> "共 " + total + " 条")
        .table(t -> t.rowHeight(32))
        .build();

paged.getTable();      // JTable
paged.getPagination(); // JPagination
paged.getPagedModel(); // PagedTableModel
```

- **跨页排序**：排序器装在源模型上，点击表头排序作用于全部数据，翻页后顺序保持一致，
  不会出现“只排了当前页”的经典问题；排序后自动回到第 1 页。
- FlatLaf 外观全部通过 FlatLaf 的 `style` 客户端属性下发（`rowHeight`、`showHorizontalLines`、
  `showVerticalLines`、`selectionArc`），用户自己写的 `style(...)` 优先级更高，不会被默认值覆盖。
- 表格样式通过 `.table(t -> ...)` 复用 `TableBuilder`，不需要重复一份选项。
- 单元格内边距在 FlatLaf 3.8 只有全局 `Table.cellMargins`，没有 per-table 方案，
  因此未提供 `cellPadding` 选项；其余外观都可以用 `style(...)` 自行追加。

![表格](docs/images/table.png)

### 树选择器

```java
JTreeSelect<String> treeSelect = Swinglet.treeSelect(List.of(
                TreeSelectNode.of("design", "设计")
                        .child(TreeSelectNode.of("ui", "UI 设计"))
                        .child(TreeSelectNode.of("ux", "UX 设计")),
                TreeSelectNode.of("dev", "研发")
                        .child(TreeSelectNode.of("frontend", "前端"))))
        .values(List.of("ui", "frontend"))
        .multiple(true)
        .checkable(true)
        .showSearch(true)
        .onChange((values, labels) -> { })
        .build();
```

- 点击输入框打开下拉树，支持搜索过滤和路径自动展开。
- 支持单选、多选和树形复选框；`checkable(true)` 隐式开启多选。
- 复选框父节点级联选中后代；禁用节点不可选。
- 多选值以 chip 标签展示，支持清空。
- 下拉使用 owner 绑定的 `JWindow`，点击外部失焦关闭。
- 支持键盘打开/关闭，焦点边框使用主题蓝。

![树选择器](docs/images/tree-select.png)

### Bean 表单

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

### 编辑模态框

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

- `JModal` 只负责模态外壳，接收任意 `JComponent`，不再依赖 JForm。
- 可以把 JForm、普通 JPanel、自定义表单或任意内容放进 Modal。
- `.beforeClose(Function<JComponent, String>)` 在关闭前执行：
  - 返回 null/空白：允许关闭。
  - 返回错误文字：阻止关闭并显示错误；可以在这里调用 `form.submit()` 做校验。
- `.onConfirm(...)` 在关闭前回调通过后执行；`.onCancel(...)` 在取消/Esc/窗口关闭时执行。
- `showAndWait()` 返回 `boolean`：确认 true，取消/关闭 false。
- 自动滚动、默认按钮、Esc 取消、窗口关闭等同取消。

![Bean 编辑模态框](docs/images/modal.png)

### 跨组件通信

`JEventPanel` 将 EventBus 生命周期收口到面板挂载/卸载：

```java
import buddha.swinglet.component.JEventPanel;
import buddha.swinglet.Swinglet;

public record UserSelected(long userId) {
}

JEventPanel panel = Swinglet.panel("fill, insets 16")
        .add(Swinglet.label("用户详情"))
        .build();

panel.on(UserSelected.class, event ->
        System.out.println("selected: " + event.userId()));

panel.post(new UserSelected(42));
```

- `addNotify` 时注册 EventBus，`removeNotify` 时反注册，`dispose` 做最终清理。
- handler 一定在 EDT 执行；父类型 handler 可以接收子类型事件。
- 支持 `postSticky` / `getSticky` / `removeSticky`。

![JEventPanel / EventBus](docs/images/eventbus.png)

### 多选 ComboBox

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JMultiSelectComboBox;

JMultiSelectComboBox<User> combo = Swinglet.multiSelectComboBox(users)
        .itemText(User::name)
        .placeholder("选择用户")
        .searchable(true)
        .disabledPredicate(User::disabled)
        .onSelectionChange(selected -> status.setText(selected.size() + " 个用户"))
        .build();
```

- 勾选立即生效；popup 内搜索、全选/反选/清空、禁用项。
- 摘要：0 项 placeholder；1 项名称；2 项 `A, B`；3+ 项 `A, B +N`。
- 选择变化通过 `onSelectionChange` 在 EDT 回调；需要跨组件通信时由视图 `post` 事件。

![多选字段](docs/images/multiselect-field.png)

![多选 popup](docs/images/multiselect-popup.png)

## 运行 demo

> 下列 demo 任务统一注册在根目录的 `demo-configuration.gradle`（由 `build.gradle` 以
> `apply from` 引入），新增 demo 时在该文件里加一行 `demo(...)` 或 `snapshot(...)` 即可。

```bash
# M0 基础 demo
./gradlew :swinglet-demo:run

# JImageViewer
./gradlew :swinglet-demo:imageViewer

# SwingX 组件画廊
./gradlew :swinglet-demo:swingxGallery

# EventBus / JEventPanel 通信
./gradlew :swinglet-demo:eventBus

# 文本框增强
./gradlew :swinglet-demo:textField

# 密码框增强
./gradlew :swinglet-demo:passwordField

# 开关
./gradlew :swinglet-demo:switchDemo

# 描述列表
./gradlew :swinglet-demo:descriptionDemo

# 日期时间选择器
./gradlew :swinglet-demo:dateTimePicker

# 音频播放器
./gradlew :swinglet-demo:audioPlayer

# 确认 Popover
./gradlew :swinglet-demo:confirmPopover

# 全局 Loading
./gradlew :swinglet-demo:loadingDemo

# 通知
./gradlew :swinglet-demo:notificationDemo

# 轻量消息
./gradlew :swinglet-demo:messageDemo

# 抽屉
./gradlew :swinglet-demo:drawerDemo

# 步骤条
./gradlew :swinglet-demo:stepsDemo

# 穿梭框
./gradlew :swinglet-demo:transferDemo

# 表格
./gradlew :swinglet-demo:tableDemo

# 分页器
./gradlew :swinglet-demo:paginationDemo

# 树选择器
./gradlew :swinglet-demo:treeSelectDemo

# Bean 编辑模态框
./gradlew :swinglet-demo:modalDemo

# 多选 ComboBox
./gradlew :swinglet-demo:multiSelectComboBox

# Dropdown 下拉菜单
./gradlew :swinglet-demo:dropdownDemo

# 日志视图 + ProcessBuilder 子进程
./gradlew :swinglet-demo:logViewDemo
```

无头生成截图：

```bash
./gradlew :swinglet-demo:snapshot
./gradlew :swinglet-demo:imageViewerSnapshot
./gradlew :swinglet-demo:swingxGallerySnapshot
./gradlew :swinglet-demo:eventBusSnapshot
./gradlew :swinglet-demo:textFieldSnapshot
./gradlew :swinglet-demo:passwordFieldSnapshot
./gradlew :swinglet-demo:switchSnapshot
./gradlew :swinglet-demo:descriptionSnapshot
./gradlew :swinglet-demo:dateTimePickerSnapshot

# 日期弹出层截图（测试类路径）
./gradlew :swinglet-core:dateTimePickerPopupSnapshot

./gradlew :swinglet-demo:audioPlayerSnapshot
./gradlew :swinglet-core:confirmPopoverSnapshot

# Loading 截图
./gradlew :swinglet-demo:loadingSnapshot

# 通知截图
./gradlew :swinglet-demo:notificationSnapshot

# 消息截图
./gradlew :swinglet-demo:messageSnapshot

# 抽屉截图
./gradlew :swinglet-demo:drawerSnapshot

# 步骤条截图
./gradlew :swinglet-demo:stepsSnapshot

# 穿梭框截图
./gradlew :swinglet-demo:transferSnapshot

# 表格截图
./gradlew :swinglet-demo:tableSnapshot

# 分页器截图
./gradlew :swinglet-demo:paginationSnapshot

# 树选择器截图
./gradlew :swinglet-demo:treeSelectSnapshot

# Modal 截图
./gradlew :swinglet-demo:modalSnapshot
./gradlew :swinglet-demo:multiSelectComboBoxSnapshot

# Dropdown 截图
./gradlew :swinglet-demo:dropdownSnapshot

# 日志视图截图
./gradlew :swinglet-demo:logViewSnapshot
```

截图输出在 `swinglet-demo/build/`。

## 模块结构

```
swinglet/
├── swinglet-all/
│   └── Swinglet.java              统一工厂 + 图标使用 API + 外观安装
├── swinglet-icon/
│   ├── SvgIcons.java              SVG 到标准 Icon 的渲染工厂
│   ├── IconLibrary.java           类型化图标库句柄与实现契约
│   ├── IconLibraryProvider.java   ServiceLoader 提供者 SPI
│   └── IconLibraries.java         按类型化句柄查询图标的门面
├── swinglet-icon-antd/             Ant Design Icons 4.6.0 图标目录 + SPI 提供者
├── swinglet-core/
│   ├── builder/                    所有 Builder、构建契约、构建期样式（扁平）
│   ├── component/                  所有自定义组件及其私有依赖（扁平）
│   ├── event/                      EventBus 封装
│   └── util/                       EDT 等工具
├── swinglet-demo/                 示例应用与截图
└── docs/
    ├── PLAN.md                     架构与里程碑
    ├── PACKAGE_STRUCTURE.md        包结构约定
    ├── GIT_WORKFLOW.md             Git 提交约定
    ├── PLAN_SWINGX_IMAGE.md        SwingX 与图片查看器专项
    ├── PLAN_EVENT_BUS.md           事件总线与 JEventPanel
    ├── PLAN_MULTI_SELECT_COMBOBOX.md 多选 ComboBox
    ├── PLAN_AUDIO_PLAYER.md        音频播放组件规划
    ├── PLAN_DATE_TIME_PICKER.md    日期时间选择器规划与实现
    ├── PLAN_CONFIRM_POPOVER.md     确认 Popover 规划与实现
    ├── PLAN_DESCRIPTION.md         只读描述列表规划与实现
    ├── PLAN_SWITCH.md              JSwitch 开关规划与实现
    ├── PLAN_LOADING.md             全局 Loading 规划与实现
    ├── PLAN_NOTIFICATION.md        通知规划与实现
    ├── PLAN_MESSAGE.md             轻量消息规划与实现
    ├── PLAN_DRAWER.md              抽屉规划与实现
    ├── PLAN_STEPS.md               步骤条规划与实现
    ├── PLAN_TRANSFER.md            穿梭框规划与实现
    ├── PLAN_PAGINATION.md          分页器规划与实现
    ├── PLAN_TREE_SELECT.md         树选择器规划与实现
    └── PLAN_MODAL.md               JForm + JModal 规划与实现
```

## 依赖项

| 依赖 | 版本 | 协议 | 用途 |
| :--- | :--- | :--- | :--- |
| FlatLaf | 3.8 | Apache 2.0 | 现代 Look & Feel、客户端属性、主题 |
| FlatLaf Extras | 3.8 | Apache 2.0 | 组件增强、SVG 图标渲染（`swinglet-icon` 内部使用） |
| JSVG | 2.2.0 | MIT | SVG 渲染（`swinglet-icon` 运行时依赖） |
| Ant Design Icons | 4.6.0 | MIT | Outlined / Filled SVG 资源（`swinglet-icon-antd` 内置） |
| MigLayout | 11.4.3 | BSD | 布局增强 |
| modal-dialog | 2.6.2 | MIT | 现代弹框、Toast、抽屉（M2 使用） |
| SwingX | 1.6.5-1 | **LGPL 2.1** | 增强组件（JXTable/Tree/DatePicker 等） |
| EventBus | 3.3.1 | Apache 2.0 | 跨组件事件总线（`eventbus-java`） |
| JUnit Jupiter | 5.11.4 | EPL 2.0 | 测试 |

## 设计要点

- **单一工厂**：`Swinglet` 是唯一组件入口。标准组件用 `button` / `label` / `textField` /
  `passwordField` / `switchButton` / `description` / `datePicker` / `dateTimePicker` /
  `timePicker` / `audioPlayer` / `dropdown` / `confirmPopover` / `loading` / `notification` /
  `message` / `drawer` / `steps` / `transfer` / `pagination` / `treeSelect` /
  `form` / `modal` / `panel` / `frame`；SwingX 组件用
  `xTable` / `xDatePicker` 等 `x` 前缀方法。
- **聚合模块**：`Swinglet` 位于 `swinglet-all`，该模块通过 `api` 聚合 `swinglet-core`、
  `swinglet-icon` 和 `swinglet-icon-antd`；`swinglet-core` 不反向依赖聚合模块。
- **图标隔离**：`swinglet-icon` 只向调用方提供标准 `Icon`，FlatLaf 的 SVG 实现和 JSVG
  留在模块内部；第三方图标库导出实现 `IconLibrary` 的枚举句柄，并通过 `IconLibraryProvider`
  注册，由 `IconLibraries` 发现；组件模块不反向依赖图标模块。
- **Builder 类型公开**：`ButtonBuilder`、`PanelBuilder`、`JXTableBuilder` 等可用于声明变量或扩展，
  日常从 `Swinglet` 进入。
- `Builder<T>` 只有一个方法：`build()`，返回原生对象；Builder 一次性。
- `customize(Consumer<T>)` 在最后执行，可覆盖任何默认值，是零侵入的逃生舱。
- 容器同时接受 `Component` 和 `Builder<? extends Component>`。
- `JImageViewer` 是框架提供的复合组件：`JToolBar` + 自绘 `ImageCanvas` + 状态栏 + 可选缩略图。
- `JEventPanel` 是面板基类：挂载时注册 EventBus，卸载时反注册；`on(...)` 的 handler 在 EDT 执行。
- `Swinglet.panel(...)` 默认返回 `JEventPanel`，因为 `JEventPanel extends JPanel`，现有代码仍可按 `JPanel` 使用。
- `JMultiSelectComboBox` 是叶子控件：继承 `JPanel`，不自动接入 EventBus；选择变化用 listener 通知。
- 主题、间距、字体、按钮语义统一收口；SwingX 的默认样式由 `SwingXStyles` 轻度对齐 FlatLaf。

## 测试

当前 298 个 JUnit 5 用例，覆盖 Builder、FlatLaf 文本框/密码框增强、数字与正则校验、
JSwitch 状态/可访问性/Builder、JDescription 多列/跨列/分组、JLoading 配置与状态、
JNotification 配置/关闭回调、JMessage 配置/关闭回调、JDrawer 方向/尺寸/关闭配置、
JSteps 状态推导/边界/Builder、JTransfer 分发/移动/禁用项/按钮布局、
JPagination 页码/每页条数/JTable 行映射、JTreeSelect 值/标签/多选校验、
JForm Bean 绑定/类型转换/校验回滚、JModal 通用外壳/关闭前阻断、日期时间选择器、
音频播放器状态引擎/波形/紧凑布局、确认 Popover 同步/异步流程、SwingX 组件工厂、
查看器变换与文件加载、事件面板生命周期、多选 ComboBox，以及 `swinglet-icon` 的
SVG 渲染、类型化图标库句柄与 SPI 发现、主题变体和 API 隔离、`swinglet-icon-antd` 的 698 个图标
加载/绘制与资源归一化，和 `swinglet-all` 的统一图标入口。

## 许可证

待定（计划 Apache 2.0）。SwingX 为 **LGPL 2.1**，作为依赖使用，分发时需遵循其许可。
