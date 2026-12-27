# swinglet

渐进式、零侵入、融合的 Swing UI 快速开发框架。

- **渐进式**：所有 Builder 的 `build()` 都返回 Swing 原生组件，学习成本低。
- **零侵入**：不改变既有 Swing 开发方式，原生组件、原生监听器随时可用。
- **融合**：整合 FlatLaf、MigLayout、modal-dialog 的能力，全部依赖均为 Apache 2.0 / MIT / BSD 等宽松许可。
- **单一工厂**：所有组件和图标从 `Swinglet.*` 一个入口进入，不维护多个分散工厂。
- **聚合入口**：`swinglet-all` 聚合核心组件、图标引擎和图标库，通常只需依赖这一个模块。

![JImageViewer](docs/images/jimageviewer.png)

## 文档导航

组件 API 与截图按 **Builder 分类** 组织在 [docs/readme/](docs/readme/README.md)：

| 分类 | 组件 |
| :--- | :--- |
| [基础控件](docs/readme/README.md#基础控件) | 按钮、标签、文本框、密码框、文本域、开关、复选框、单选框 |
| [布局与容器](docs/readme/README.md#布局与容器) | 面板、水印、骨架面板、分割面板、窗口、Bean 表单、模态框、抽屉、事件面板 |
| [数据展示](docs/readme/README.md#数据展示) | 表格、分页器、树选择器、穿梭框、步骤条、面包屑、描述列表、多选框、日期时间 |
| [反馈与浮层](docs/readme/README.md#反馈与浮层) | 通知、轻量消息、Loading、确认 Popover、下拉菜单、错误对话框 |
| [媒体与日志](docs/readme/README.md#媒体与日志) | 图片查看器、音频播放器、日志视图 |
| [并发与线程](docs/readme/README.md#并发与线程) | 后台任务、EDT 调度 |
| [图标](docs/readme/README.md#图标) | SVG 图标、图标库 SPI、Ant Design 图标库 |

其他文档：

| 文档 | 内容 |
| :--- | :--- |
| [docs/readme/README.md](docs/readme/README.md) | 组件索引与 Builder 通用属性 |
| [docs/PLAN.md](docs/PLAN.md) | 架构与里程碑 |
| [docs/PACKAGE_STRUCTURE.md](docs/PACKAGE_STRUCTURE.md) | 包结构约定 |
| [docs/PLAN_IMAGE_VIEWER.md](docs/PLAN_IMAGE_VIEWER.md) | 图片查看器专项 |
| [docs/PLAN_EVENT_BUS.md](docs/PLAN_EVENT_BUS.md) | 事件总线与 `JEventPanel` |
| [docs/PLAN_MULTI_SELECT_COMBOBOX.md](docs/PLAN_MULTI_SELECT_COMBOBOX.md) | 多选 ComboBox |
| [docs/PLAN_PAGINATION.md](docs/PLAN_PAGINATION.md) | 分页器与表格 Builder |
| [docs/PLAN_AUDIO_PLAYER.md](docs/PLAN_AUDIO_PLAYER.md) | 音频播放组件 |
| [docs/PLAN_DATE_TIME_PICKER.md](docs/PLAN_DATE_TIME_PICKER.md) | 日期时间选择器 |
| [docs/PLAN_CONFIRM_POPOVER.md](docs/PLAN_CONFIRM_POPOVER.md) | 确认 Popover |
| [docs/PLAN_DESCRIPTION.md](docs/PLAN_DESCRIPTION.md) | 只读描述列表 |
| [docs/PLAN_SWITCH.md](docs/PLAN_SWITCH.md) | 开关 |
| [docs/PLAN_LOADING.md](docs/PLAN_LOADING.md) | 全局 Loading |
| [docs/PLAN_NOTIFICATION.md](docs/PLAN_NOTIFICATION.md) | 通知 |
| [docs/PLAN_MESSAGE.md](docs/PLAN_MESSAGE.md) | 轻量消息 |
| [docs/PLAN_DRAWER.md](docs/PLAN_DRAWER.md) | 抽屉 |
| [docs/PLAN_STEPS.md](docs/PLAN_STEPS.md) | 步骤条 |
| [docs/PLAN_BREADCRUMB.md](docs/PLAN_BREADCRUMB.md) | 面包屑 |
| [docs/PLAN_TRANSFER.md](docs/PLAN_TRANSFER.md) | 穿梭框 |
| [docs/PLAN_TREE_SELECT.md](docs/PLAN_TREE_SELECT.md) | 树选择器 |
| [docs/PLAN_MODAL.md](docs/PLAN_MODAL.md) | `JForm` + `JModal` |
| [docs/PLAN_ERROR_DIALOG.md](docs/PLAN_ERROR_DIALOG.md) | 运行时异常对话框 |
| [docs/PLAN_BACKGROUND_TASK.md](docs/PLAN_BACKGROUND_TASK.md) | 后台任务与 EDT 回切 |
| [docs/PLAN_WATERMARK.md](docs/PLAN_WATERMARK.md) | 面板水印规划与实现 |
| [docs/PLAN_SKELETON.md](docs/PLAN_SKELETON.md) | 骨架面板规划与实现 |
| [docs/PLAN_TEXT_AREA.md](docs/PLAN_TEXT_AREA.md) | 文本域规划与实现 |
| [docs/PLAN_SELECTABLE_LABEL.md](docs/PLAN_SELECTABLE_LABEL.md) | 可选中标签规划与实现 |
| [docs/GIT_WORKFLOW.md](docs/GIT_WORKFLOW.md) | Git 提交约定 |

## 环境要求

- JDK 17
- Gradle 8.x（已提供 Wrapper）

> 说明：MigLayout 11.4.3 为 Java 11 字节码，兼容 JDK 17；11.5.x 需要 Java 21，
> 因此本项目固定使用 11.4.3。

## 快速开始

### 依赖

应用侧依赖 `swinglet-all`。`Swinglet` 位于该模块，包名仍为 `buddha.swinglet`；只依赖
`swinglet-core` 时可直接使用各个 Builder。

```groovy
dependencies {
    implementation 'buddha:swinglet-all:0.0.1'
}
```

### 第一个窗口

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

### 在本地其他工程中使用

先在 swinglet 仓库根目录把库模块发布到 `GRADLE_USER_HOME` 下的本地 Maven 仓库
（默认 `~/.gradle/maven-repository`，本机环境是 `~/env/maven-local-repo/maven-repository`）：

```bash
./gradlew publish
```

这会安装 `swinglet-core`、`swinglet-icon`、`swinglet-icon-antd` 和 `swinglet-all`
（坐标为 `buddha:<module>:<version>`，当前版本 `0.0.1`）。本机已在
`$GRADLE_USER_HOME/init.d/` 注册该仓库，因此其他本地 Gradle 工程只需依赖聚合模块。

注意 `GRADLE_USER_HOME` 本身是 Gradle 的缓存目录，不是 Maven 本地仓库；
`mavenLocal()` 默认读取的是 `~/.m2/repository`，与本仓库无关。没有该 init 脚本时，
需要在 `repositories` 中显式加上仓库地址：

```groovy
repositories {
    maven { url = uri("${gradle.gradleUserHomeDir}/maven-repository") }
    mavenCentral()
}
```

## 运行 demo

每个组件页底部都标注了对应的 demo 与截图任务，完整清单：

```bash
# 运行交互 demo
./gradlew :swinglet-demo:run                  # M0 基础
./gradlew :swinglet-demo:textField
./gradlew :swinglet-demo:passwordField
./gradlew :swinglet-demo:switchDemo
./gradlew :swinglet-demo:descriptionDemo
./gradlew :swinglet-demo:dateTimePicker
./gradlew :swinglet-demo:audioPlayer
./gradlew :swinglet-demo:confirmPopover
./gradlew :swinglet-demo:loadingDemo
./gradlew :swinglet-demo:notificationDemo
./gradlew :swinglet-demo:messageDemo
./gradlew :swinglet-demo:drawerDemo
./gradlew :swinglet-demo:stepsDemo
./gradlew :swinglet-demo:transferDemo
./gradlew :swinglet-demo:tableDemo
./gradlew :swinglet-demo:checkBoxDemo
./gradlew :swinglet-demo:paginationDemo
./gradlew :swinglet-demo:treeSelectDemo
./gradlew :swinglet-demo:modalDemo
./gradlew :swinglet-demo:multiSelectComboBox
./gradlew :swinglet-demo:dropdownDemo
./gradlew :swinglet-demo:logViewDemo
./gradlew :swinglet-demo:eventBus
./gradlew :swinglet-demo:imageViewer
./gradlew :swinglet-demo:errorDialogDemo
./gradlew :swinglet-demo:backgroundTaskDemo
./gradlew :swinglet-demo:splitPaneDemo
./gradlew :swinglet-demo:panelDemo
./gradlew :swinglet-demo:collapseDemo
./gradlew :swinglet-demo:breadcrumbDemo
```

无头生成截图：

```bash
./gradlew :swinglet-demo:snapshot
./gradlew :swinglet-demo:textFieldSnapshot
./gradlew :swinglet-demo:passwordFieldSnapshot
./gradlew :swinglet-demo:switchSnapshot
./gradlew :swinglet-demo:descriptionSnapshot
./gradlew :swinglet-demo:dateTimePickerSnapshot
./gradlew :swinglet-demo:audioPlayerSnapshot
./gradlew :swinglet-demo:loadingSnapshot
./gradlew :swinglet-demo:notificationSnapshot
./gradlew :swinglet-demo:messageSnapshot
./gradlew :swinglet-demo:drawerSnapshot
./gradlew :swinglet-demo:stepsSnapshot
./gradlew :swinglet-demo:transferSnapshot
./gradlew :swinglet-demo:tableSnapshot
./gradlew :swinglet-demo:checkBoxSnapshot
./gradlew :swinglet-demo:paginationSnapshot
./gradlew :swinglet-demo:treeSelectSnapshot
./gradlew :swinglet-demo:modalSnapshot
./gradlew :swinglet-demo:multiSelectComboBoxSnapshot
./gradlew :swinglet-demo:dropdownSnapshot
./gradlew :swinglet-demo:logViewSnapshot
./gradlew :swinglet-demo:eventBusSnapshot
./gradlew :swinglet-demo:imageViewerSnapshot
./gradlew :swinglet-demo:errorDialogSnapshot
./gradlew :swinglet-demo:backgroundTaskSnapshot
./gradlew :swinglet-demo:splitPaneSnapshot
./gradlew :swinglet-demo:panelSnapshot
./gradlew :swinglet-demo:collapseSnapshot
./gradlew :swinglet-demo:breadcrumbSnapshot

# 以下两个截图任务在测试类路径下
./gradlew :swinglet-core:dateTimePickerPopupSnapshot
./gradlew :swinglet-core:confirmPopoverSnapshot
```

> 上述 demo 任务统一注册在根目录的 `demo-configuration.gradle`（由 `build.gradle` 以
> `apply from` 引入），新增 demo 时在该文件里加一行 `demo(...)` 或 `snapshot(...)` 即可。
> 截图输出在 `swinglet-demo/build/`。

## 当前进度

**已跑通**：

- M0：Builder 核心抽象、统一 `Swinglet` 工厂、Button / Label / TextField / Panel / Frame。
- `TextField`：FlatLaf 前置/后置图标与组件、数字输入、正则校验、内容内边距、聚焦全选、清除按钮。
- `PasswordField`：reveal 按钮、Caps Lock 提示、自定义回显字符、前置/后置、正则校验。
- `JDateTimePicker`：日期 / 日期时间 / 时间三种模式，年月可点击进入网格，支持秒、min/max 和今日高亮。
- `JSwitch`：带图标和提示文字的开关，支持选中态图标、动画、键盘和禁用状态。
- `CheckBox` / `RadioButton`：直接构建原生 `JCheckBox` / `JRadioButton`，支持半选态、
  业务身份值与「仅用户交互触发」的变更回调；`CheckBoxGroup` / `RadioGroup` 用 `options`
  批量声明，单选互斥走 Swing 原生 `ButtonGroup`。
- `JDescription`：只读描述列表，支持多列、跨列、分组、边框和自定义组件值。
- `JLoading`：全局/目标组件 Loading 遮罩，拦截鼠标键盘，支持超时自动关闭。
- `JNotification`：右上角通知卡片，支持类型、操作按钮、自动关闭和进度线。
- `JMessage`：顶部居中轻量消息，图标 + 文本，自动消失，支持加载态。
- `JErrorDialog`：运行时异常模态对话框，摘要 + 可展开堆栈 + 复制详情；
  另提供可选的全局未捕获异常处理器（`Swinglet.installErrorHandler()`）。
- `BackgroundTask`：`Swinglet.background(...)` 在后台线程执行工作体，
  成功/失败/取消/进度/终态五个回调**全部自动在 EDT 执行**，
  任务体内可用 `ctx.progress(...)`、`ctx.ui(...)` 回切 EDT 更新中间状态。
- `JDrawer`：上/右/下/左滑入抽屉，带遮罩、Esc、焦点恢复和滑出动画。
- `JSteps`：水平/垂直步骤条，支持完成/进行中/等待/错误、自定义图标和点击切换。
- `JBreadcrumb`：层级路径面包屑，支持文本/图标分隔符、当前项、禁用项、点击导航回调，
  宽度不足时中间层级折叠为「…」（弹出菜单可查看被折叠的层级）。
- `JTransfer`：左右穿梭框，支持搜索、全选、禁用项、目标 key 和自定义行内容。
- `JPagination`：分页器，支持页码省略、每页条数、快速跳页，可直接绑定 JTable。
- `TableBuilder` / `PagedTableBuilder`：FlatLaf 表格外观、**跨页排序**、分页表格一体。
- `JTreeSelect`：树选择器，支持搜索、多选、树形复选框、禁用节点和清空。
- `JForm`：Bean 表单，负责字段绑定、类型转换、回填、提交校验与回滚。
- `JModal`：通用模态窗口外壳，接收任意 JComponent，支持关闭前阻断回调。
- `JConfirmPopover`：锚定确认弹层，支持箭头、危险操作、同步/异步确认和加载态。
- `JDropdown`：锚定菜单，支持多种触发方式、自动避让屏幕边缘、子菜单、分隔线和危险项。
- `JLogView`：只读流式日志视图，支持任意线程追加、ANSI SGR、回车进度覆写、最大行数裁剪、
  自动跟随与暂停提示；`ProcessLogPump` 独立适配 `ProcessBuilder` 的 stdout / stderr。
- `JImageViewer`：打开/异步加载、适应窗口、滚轮/按钮缩放、拖动平移、视图旋转、状态栏、
  目录上一张/下一张、缩略图胶片条、全屏、幻灯片、拖放、键盘快捷键。
- `SplitPaneBuilder`：原生 `JSplitPane`，水平/垂直分割、两块内容槽位、像素或比例分隔位置、
  resize 权重、折叠箭头与分隔位置回调。
- 面板滚动：`Swinglet.panel(...).scrollable(true)`，内容高度超出父容器分配的高度时出现
  纵向滚动条，内容宽度仍跟随视口；未开启时行为与普通面板完全一致。
- 骨架面板：`Swinglet.panel(...).skeleton(...)`，面板刷新或等待数据时展示默认骨架框
  （头像 + 标题条 + 文本行，微光扫过动画）；内容不会被销毁，数据回来后原样恢复。
- 文本域：`Swinglet.textArea(...)`，自带滚动的多行文本区（内部仍是原生 `JTextArea`），
  支持行数、换行、只读、等宽字体、自动高度、Tab 插入制表符与最大长度限制。
- 可选中标签：`Swinglet.label(...).selectable(true)`，标签文本可以划选并复制
  （Ctrl/Cmd+C、Ctrl/Cmd+A、双击选词），组件仍是原生 `JLabel`；描述列表的值默认可选中。
- `JCollapsePanel` / `JCollapse`：参考 Ant Design Collapse 的折叠面板，单项（箭头 + 标题 +
  内容 + extra 插槽、键盘可达、箭头左右可配、大/中/小三级尺寸）与分组容器（统一边框、
  项间分隔线、手风琴模式），展开/折叠瞬时完成；可与 `.scrollable(true)` 的滚动面板组合使用。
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
表格的列定义 DSL、查看器进阶（EXIF/动图等）。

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
    ├── readme/                     组件 API 文档（按 Builder 分类）
    ├── images/                     组件截图
    ├── PLAN.md                     架构与里程碑
    ├── PACKAGE_STRUCTURE.md        包结构约定
    ├── GIT_WORKFLOW.md             Git 提交约定
    ├── PLAN_IMAGE_VIEWER.md        图片查看器专项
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
    ├── PLAN_BREADCRUMB.md          面包屑规划与实现
    ├── PLAN_TRANSFER.md            穿梭框规划与实现
    ├── PLAN_PAGINATION.md          分页器与表格 Builder 规划与实现
    ├── PLAN_TREE_SELECT.md         树选择器规划与实现
    ├── PLAN_WATERMARK.md           面板水印规划与实现
    ├── PLAN_SKELETON.md            骨架面板规划与实现
    ├── PLAN_TEXT_AREA.md           文本域规划与实现
    ├── PLAN_SELECTABLE_LABEL.md   可选中标签规划与实现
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
| EventBus | 3.3.1 | Apache 2.0 | 跨组件事件总线（`eventbus-java`） |
| JUnit Jupiter | 5.11.4 | EPL 2.0 | 测试 |

## 设计要点

- **单一工厂**：`Swinglet` 是唯一组件入口。标准组件用 `button` / `label` / `textField` /
  `passwordField` / `switchButton` / `description` / `datePicker` / `dateTimePicker` /
  `timePicker` / `audioPlayer` / `dropdown` / `confirmPopover` / `loading` / `notification` /
  `message` / `drawer` / `steps` / `breadcrumb` / `transfer` / `pagination` / `table` / `pagedTable` /
  `treeSelect` / `form` / `modal` / `panel` / `splitPane` / `frame` / `skeleton` /
  `textArea`。
- **聚合模块**：`Swinglet` 位于 `swinglet-all`，该模块通过 `api` 聚合 `swinglet-core`、
  `swinglet-icon` 和 `swinglet-icon-antd`；`swinglet-core` 不反向依赖聚合模块。
- **图标隔离**：`swinglet-icon` 只向调用方提供标准 `Icon`，FlatLaf 的 SVG 实现和 JSVG
  留在模块内部；第三方图标库导出实现 `IconLibrary` 的枚举句柄，并通过 `IconLibraryProvider`
  注册，由 `IconLibraries` 发现；组件模块不反向依赖图标模块。
- **Builder 类型公开**：`ButtonBuilder`、`PanelBuilder`、`TableBuilder` 等可用于声明变量或扩展，
  日常从 `Swinglet` 进入。
- `Builder<T>` 只有一个方法：`build()`，返回原生对象；Builder 一次性。
- `customize(Consumer<T>)` 在最后执行，可覆盖任何默认值，是零侵入的逃生舱。
- 容器同时接受 `Component` 和 `Builder<? extends Component>`。
- `JImageViewer` 是框架提供的复合组件：`JToolBar` + 自绘 `ImageCanvas` + 状态栏 + 可选缩略图。
- `JEventPanel` 是面板基类：挂载时注册 EventBus，卸载时反注册；`on(...)` 的 handler 在 EDT 执行。
- `Swinglet.panel(...)` 默认返回 `JEventPanel`，因为 `JEventPanel extends JPanel`，现有代码仍可按 `JPanel` 使用。
- `JMultiSelectComboBox` 是叶子控件：继承 `JPanel`，不自动接入 EventBus；选择变化用 listener 通知。
- `Swinglet.background(...)` 是后台任务入口：工作在后台线程执行，回调统一回送 EDT；
  任务体拿到的是**非泛型**上下文，因此结果类型可由返回值直接推断，链式调用不会退化成 `Object`。
- 主题、间距、字体、按钮语义统一收口；所有组件默认跟随 FlatLaf 主题。

## 测试

当前 546 个 JUnit 5 用例，覆盖 Builder、FlatLaf 文本框/密码框增强、数字与正则校验、
JSwitch 状态/可访问性/Builder、复选框半选态/回调时机/分组互斥、JDescription 多列/跨列/分组、JLoading 配置与状态、
JNotification 配置/关闭回调、JMessage 配置/关闭回调、JDrawer 方向/尺寸/关闭配置、
JSteps 状态推导/边界/Builder、JBreadcrumb 层级/当前项/导航回调/宽度折叠/折叠菜单/Builder、
JTransfer 分发/移动/禁用项/按钮布局、
JPagination 页码/每页条数/JTable 行映射、表格 Builder 的 FlatLaf 外观与**跨页排序**、
JTreeSelect 值/标签/多选校验、JForm Bean 绑定/类型转换/校验回滚、JModal 通用外壳/关闭前阻断、
日期时间选择器、音频播放器状态引擎/波形/紧凑布局、确认 Popover 同步/异步流程、
查看器变换与文件加载、事件面板生命周期、多选 ComboBox，以及 `swinglet-icon` 的
SVG 渲染、类型化图标库句柄与 SPI 发现、主题变体和 API 隔离、`swinglet-icon-antd` 的 698 个图标
加载/绘制与资源归一化，和 `swinglet-all` 的统一图标入口。

新增覆盖：错误对话框的摘要/堆栈/折叠/复制、全局异常处理器的安装与还原、
后台任务的 EDT 回调语义、进度顺序、取消与静默失败，
以及分割面板的方向、内容槽位、像素/比例分隔位置与分隔条回调，
以及面板滚动开关的组件结构、滚动条出现条件与宽度跟随视口，
以及折叠面板的展开/折叠、点击与键盘交互、不可折叠与禁用态、手风琴联动与三档尺寸，
以及面包屑的层级增删改、当前项收敛、导航回调与禁用/不可点击判定、宽度不足时的中间层级折叠、
折叠层级弹出菜单与可访问性描述。

## 许可证

本项目采用 **Apache License 2.0**，完整文本见 [LICENSE](LICENSE)。

所有运行时依赖均为宽松许可，可与 Apache 2.0 一并分发：

| 依赖 | 许可证 |
| :--- | :--- |
| FlatLaf / flatlaf-extras | Apache 2.0 |
| MiGLayout | BSD 3-Clause |
| modal-dialog | MIT |
| EventBus | Apache 2.0 |
| JSVG | MIT |
| Ant Design Icons | MIT |

第三方许可声明见 [NOTICE](NOTICE)。

> **历史说明**：早期版本曾集成 SwingX（LGPL 2.1，copyleft）。为保持纯 Apache 2.0 分发，
> 已于 2026-12-27 移除全部 SwingX 组件与依赖，相关能力改用自研组件或原生 Swing 替代。
