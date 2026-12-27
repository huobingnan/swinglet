# 组件索引

按 Builder 分类的组件 API 文档。每个页面包含用法示例、关键选项和截图。

- [基础控件](#基础控件) —— 按钮、标签、文本框、密码框、文本域、开关、复选框、单选框
- [布局与容器](#布局与容器) —— 面板、水印、骨架面板、分割面板、折叠面板、窗口、表单、模态框、抽屉、事件面板
- [数据展示](#数据展示) —— 表格、分页器、树选择器、穿梭框、步骤条、面包屑、描述列表、多选框、日期时间
- [反馈与浮层](#反馈与浮层) —— 通知、消息、Loading、确认 Popover、下拉菜单、错误对话框
- [媒体与日志](#媒体与日志) —— 图片查看器、音频播放器、日志视图
- [并发与线程](#并发与线程) —— 后台任务、EDT 调度
- [图标](#图标) —— SVG 图标、图标库 SPI、Ant Design 图标库

---

## 基础控件

最基础的输入与展示控件，全部返回原生 Swing 组件。

| 组件 | Builder | 说明 |
| :--- | :--- | :--- |
| [按钮](basic/button.md) | `ButtonBuilder` | 语义变体（主/次/弱/危险/链接）、图标、点击回调 |
| [标签](basic/label.md) | `LabelBuilder` | 语义变体（标题/区块/正文/说明/弱化） |
| [文本输入增强](basic/text-field.md) | `TextFieldBuilder` | 前置/后置图标与组件、数字输入、正则校验 |
| [密码框增强](basic/password-field.md) | `PasswordFieldBuilder` | reveal 按钮、Caps Lock 提示、自定义回显字符 |
| [文本域](basic/text-area.md) | `TextAreaBuilder` / `JTextAreaPane` | 自带滚动的多行文本：自动高度、只读、等宽、长度限制 |
| [开关](basic/switch.md) | `SwitchBuilder` | 图标 + 提示文字、动画、键盘操作、禁用态 |
| [复选框](basic/check-box.md) | `CheckBoxBuilder` | 原生 `JCheckBox`、半选态、业务身份值 |
| [单选框](basic/radio-button.md) | `RadioButtonBuilder` | 原生 `JRadioButton`、业务身份值 |
| [复选框组](basic/check-box-group.md) | `CheckBoxGroupBuilder` | `options` 批量声明、值集合绑定 |
| [单选组](basic/radio-group.md) | `RadioGroupBuilder` | `options` 批量声明、原生 `ButtonGroup` 互斥 |

## 布局与容器

面板与窗口外壳，负责摆放内容和承载交互流程。

| 组件 | Builder | 说明 |
| :--- | :--- | :--- |
| [面板](layout/panel.md) | `PanelBuilder` | MigLayout 布局、`add` 接受组件或 Builder |
| [水印](layout/watermark.md) | `WatermarkBuilder` / `JWatermark` | 面板平铺水印：文字、方向、稠密，运行时可调 |
| [骨架面板](layout/skeleton.md) | `SkeletonBuilder` / `JSkeleton` | 面板的一个选项：刷新或等待数据时展示骨架框 |
| [分割面板](layout/split-pane.md) | `SplitPaneBuilder` | 原生 `JSplitPane`、水平/垂直、比例分隔、折叠箭头 |
| [折叠面板](layout/collapse.md) | `JCollapsePanelBuilder` / `JCollapseBuilder` | 单项 + 分组容器、手风琴模式、箭头位置、键盘可达 |
| [窗口](layout/frame.md) | `FrameBuilder` | 尺寸、居中、菜单栏、图标、关闭回调 |
| [Bean 表单](layout/form.md) | `FormBuilder` | 字段绑定、类型转换、回填、提交校验与回滚 |
| [编辑模态框](layout/modal.md) | `ModalBuilder` | 通用模态外壳、关闭前阻断、确认/取消回调 |
| [抽屉](layout/drawer.md) | `DrawerBuilder` | 四方向滑入、遮罩、动画、焦点恢复 |
| [跨组件通信](layout/event-bus.md) | `JEventPanel` | 挂载自动注册 EventBus，`on(...)` 在 EDT 执行 |

## 数据展示

表格、列表和选择器，负责呈现结构化数据。

| 组件 | Builder | 说明 |
| :--- | :--- | :--- |
| [表格 / 分页表格](data/table.md) | `TableBuilder` / `PagedTableBuilder` | FlatLaf 外观、**跨页排序**、分页条一体 |
| [分页器](data/pagination.md) | `PaginationBuilder` | 页码省略、每页条数、快速跳页、总数文案 |
| [树选择器](data/tree-select.md) | `TreeSelectBuilder` | 搜索、多选、树形复选框、chip 展示 |
| [穿梭框](data/transfer.md) | `TransferBuilder` | 搜索、全选、禁用项、自定义行内容 |
| [步骤条](data/steps.md) | `StepsBuilder` | 水平/垂直、四种状态、自定义图标、点击切换 |
| [面包屑](data/breadcrumb.md) | `BreadcrumbBuilder` | 层级路径、自定义分隔符、当前项、点击导航、宽度不足折叠 |
| [描述列表](data/description.md) | `DescriptionBuilder` | 多列、跨列、分组、任意组件值 |
| [多选 ComboBox](data/multi-select-combobox.md) | `MultiSelectComboBoxBuilder` | 搜索、复选框、全选/反选/清空、摘要文本 |
| [日期时间选择器](data/date-time-picker.md) | `DateTimePickerBuilder` | 日期/日期时间/时间三种模式、年月网格、min/max |

## 反馈与浮层

面向用户的即时反馈：提示、确认和浮层容器。

| 组件 | Builder | 说明 |
| :--- | :--- | :--- |
| [通知](feedback/notification.md) | `NotificationBuilder` | 右上角堆叠、四种类型、操作按钮、进度线 |
| [轻量消息](feedback/message.md) | `MessageBuilder` | 顶部居中、五种类型、自动消失 |
| [全局 Loading](feedback/loading.md) | `JLoading` | 目标组件/全局遮罩、拦截输入、超时关闭 |
| [确认 Popover](feedback/confirm-popover.md) | `ConfirmPopoverBuilder` | 锚定箭头、危险操作、同步/异步确认 |
| [Dropdown 下拉菜单](feedback/dropdown.md) | `DropdownBuilder` | 多种触发方式、12 种位置、子菜单、危险项 |
| [错误对话框](feedback/error-dialog.md) | `ErrorDialogBuilder` | 运行时异常摘要、堆栈展开折叠、复制详情、全局处理器 |

## 媒体与日志

文件与流的展示。

| 组件 | Builder | 说明 |
| :--- | :--- | :--- |
| [图片查看器](media/image-viewer.md) | `JImageViewerBuilder` | 缩放、拖动、旋转、目录导航、缩略图、全屏、幻灯片 |
| [音频播放器](media/audio-player.md) | `AudioPlayerBuilder` | BAR/COMPACT 布局、波形 seek、拖放、循环与音量 |
| [日志视图](media/log-view.md) | `LogViewBuilder` | 流式追加、ANSI 颜色、等级着色、回车进度覆写 |

## 并发与线程

后台执行与线程调度。

| 组件 | Builder | 说明 |
| :--- | :--- | :--- |
| [后台任务](concurrency/background-task.md) | `Swinglet.background(...)` | 后台线程执行、回调自动回到 EDT、进度与取消 |

## 图标

独立的 SVG 图标模块，不依赖组件模块。

| 主题 | 说明 |
| :--- | :--- |
| [图标](icon/icon.md) | `Swinglet.icon(...)` / `Swinglet.svg(...)`、图标库 SPI、Ant Design 图标库 |

---

## 选择类组件截图

![复选框与单选框](../images/checkbox.png)

---

## Builder 通用属性

所有组件 Builder 都继承 `ComponentBuilder`，共享以下通用属性：

| 属性 | 说明 |
| :--- | :--- |
| `.name(String)` / `.tooltip(String)` | 组件名与悬浮提示 |
| `.enabled(boolean)` / `.visible(boolean)` | 启用与可见状态 |
| `.font(Font)` / `.foreground(Color)` / `.background(Color)` | 字体与配色 |
| `.border(Border)` | 边框 |
| `.preferredSize(...)` / `.minimumSize(...)` / `.maximumSize(...)` | 尺寸约束 |
| `.alignmentX(float)` / `.alignmentY(float)` | 对齐 |
| `.style(String)` / `.styleClass(String)` | FlatLaf 样式字符串与样式类 |
| `.clientProperty(String, Object)` | 任意客户端属性 |

容器类 Builder 额外提供 `add(Component)` / `add(Builder)`，所有 Builder 都有
`customize(Consumer<T>)` 逃生舱和唯一的 `build()` 方法。

---

[← 返回项目 README](../../README.md)
