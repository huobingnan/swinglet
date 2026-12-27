# 包结构约定

> 状态：已落地 · 2026-12-12

## 目标

`component` 和 `builder` 下**不再分子包**，所有类直接放在这一层：

- **`component`**：自定义运行时组件，以及它们私有的运行时依赖。
- **`builder`**：`Builder` 契约、构建基础设施、所有 Builder，以及构建期支撑（变体、样式）。
- **`event` / `util`**：事件总线与 EDT 等基础设施，不属于组件或构建器。
- **`Swinglet`**：位于 `swinglet-all` 的根包，统一门面，只做工厂、图标转发、安装和调度。
- **`swinglet-core`**：只包含 `builder` / `component` / `event` / `util`，不包含也不依赖应用门面。

类多了以后用**类名前缀**区分职责，而不是继续拆子包。

## 目录树

```text
swinglet-all/src/main/java/buddha/swinglet/
└── Swinglet.java                 统一工厂 + 图标使用 API + 外观安装

swinglet-icon/src/main/java/buddha/swinglet/icon/
├── SvgIcons.java                  SVG 到标准 Icon 的渲染工厂
├── IconLibrary.java               类型化图标库句柄与实现契约
├── IconLibraryProvider.java       ServiceLoader 提供者 SPI
├── IconLibraries.java             按类型化句柄查询图标的门面
├── IconLibraryRegistry.java       包内发现、校验和查询
└── ...

swinglet-icon-antd/src/main/java/buddha/swinglet/icon/antd/
├── AntdIcons.java                 生成的两个风格枚举
├── AntdIconLibrary.java           类型化图标库句柄（枚举）
├── AntdIconLibraryProvider.java   ServiceLoader SPI 提供者
└── ...

swinglet-core/src/main/java/buddha/swinglet/
├── builder/
│   ├── Builder.java
│   ├── AbstractBuilder.java
│   ├── ComponentBuilder.java
│   ├── ButtonBuilder.java
│   ├── ButtonStyles.java
│   ├── ButtonVariant.java
│   ├── LabelBuilder.java
│   ├── LabelVariant.java
│   ├── TextFieldBuilder.java
│   ├── PasswordFieldBuilder.java
│   ├── NumberInputFilter.java      数字输入的构建期 DocumentFilter
│   ├── RegexValidation.java        文本框/密码框共用的正则校验
│   ├── FlatStyles.java             构建期 FlatLaf style 合并
│   ├── AudioPlayerBuilder.java
│   ├── DateTimePickerBuilder.java
│   ├── ConfirmPopoverBuilder.java
│   ├── DescriptionBuilder.java
│   ├── DrawerBuilder.java
│   ├── DropdownBuilder.java
│   ├── ErrorDialogBuilder.java
│   ├── FormBuilder.java
│   ├── MessageBuilder.java
│   ├── ModalBuilder.java
│   ├── PaginationBuilder.java
│   ├── TableBuilder.java
│   ├── PagedTableBuilder.java
│   ├── TableSorting.java           跨页排序接线（包内）
│   ├── CrossPageRowSorter.java     转发排序的 RowSorter（包内）
│   ├── SortedTableModel.java       排序视图模型适配（包内）
│   ├── NotificationBuilder.java
│   ├── StepsBuilder.java
│   ├── BreadcrumbBuilder.java
│   ├── SwitchBuilder.java
│   ├── CheckBoxBuilder.java
│   ├── RadioButtonBuilder.java
│   ├── CheckBoxGroupBuilder.java
│   ├── RadioGroupBuilder.java
│   ├── TransferBuilder.java
│   ├── TreeSelectBuilder.java
│   ├── PanelBuilder.java
│   ├── WatermarkBuilder.java
│   ├── SplitPaneBuilder.java
│   ├── JCollapsePanelBuilder.java
│   ├── JCollapseBuilder.java
│   ├── SkeletonBuilder.java
│   ├── TextAreaBuilder.java
│   ├── FrameBuilder.java
│   ├── JImageViewerBuilder.java
│   ├── MultiSelectComboBoxBuilder.java
│   └── LogViewBuilder.java
├── component/
│   ├── JEventPanel.java
│   ├── JTextAreaPane.java          带滚动的文本区（内含原生 JTextArea）
│   ├── JSelectableLabel.java       可选中复制的标签
│   ├── JSkeleton.java              骨架屏（占位块 + 微光扫过）
│   ├── JSkeletonPanel.java         骨架面板（内容卡 / 骨架卡切换）
│   ├── SkeletonAvatarShape.java    骨架头像形状
│   ├── JWatermark.java             水印组件（文字平铺绘制）
│   ├── JWatermarkPanel.java        带水印的面板（水印绘制在内容之上）
│   ├── WatermarkDirection.java     水印方向（角度）
│   ├── WatermarkDensity.java       水印密度（间距档位）
│   ├── JCollapsePanelTest.java
│   ├── JCollapseTest.java
│   ├── ScrollablePanel.java       滚动容器的内容面板（宽度跟随视口）
│   ├── JCollapsePanel.java        折叠面板（单项）
│   ├── JCollapse.java             折叠面板分组容器（手风琴）
│   ├── CollapseIconPosition.java  折叠面板箭头位置
│   ├── CollapseSize.java          折叠面板尺寸等级（大/中/小）
│   ├── CollapseIcons.java         折叠面板箭头图标（包内）
│   ├── JAudioPlayer.java
│   ├── JDateTimePicker.java
│   ├── JConfirmPopover.java
│   ├── JDropdown.java
│   ├── DropdownItem.java
│   ├── DropdownPlacement.java
│   ├── DropdownTrigger.java
│   ├── DropdownOpenSource.java
│   ├── JLogView.java
│   ├── LogLevel.java
│   ├── LogSink.java
│   ├── ProcessLogPump.java         ProcessBuilder 输出适配（独立于 JLogView）
│   ├── AnsiStyle.java             包内 ANSI 样式快照
│   ├── AnsiTextParser.java        包内流式终端文本解析
│   ├── LogPalette.java            包内等级/ANSI 调色板
│   ├── JDescription.java
│   ├── JDescriptionItem.java
│   ├── DescriptionLayout.java
│   ├── JLoading.java
│   ├── JForm.java
│   ├── JModal.java
│   ├── FormField.java
│   ├── JNotification.java
│   ├── JMessage.java
│   ├── JErrorDialog.java
│   ├── ErrorHandler.java           全局未捕获异常处理器
│   ├── MessageCenter.java
│   ├── MessageIcons.java
│   ├── MessageType.java
│   ├── JDrawer.java
│   ├── DrawerPlacement.java
│   ├── JSteps.java
│   ├── StepItem.java
│   ├── StepStatus.java
│   ├── StepsOrientation.java
│   ├── JBreadcrumb.java
│   ├── BreadcrumbItem.java
│   ├── BreadcrumbSeparator.java
│   ├── JTransfer.java
│   ├── JPagination.java
│   ├── PagedTableModel.java
│   ├── PaginationChangeListener.java
│   ├── TransferItem.java
│   ├── TransferRenderer.java
│   ├── JTreeSelect.java
│   ├── TreeSelectNode.java
│   ├── CheckOption.java            复选框组选项（数据载体）
│   ├── RadioOption.java            单选组选项（数据载体）
│   ├── SelectionValues.java         选择类组件的业务身份值（客户端属性）
│   ├── NotificationCenter.java
│   ├── NotificationIcons.java
│   ├── NotificationType.java
│   ├── JSwitch.java
│   ├── PopoverPlacement.java
│   ├── PopoverIcons.java
│   ├── DateTimePickerMode.java
│   ├── DateTimePickerPopup.java
│   ├── CalendarPanel.java
│   ├── TimePanel.java
│   ├── DateTimeFormats.java
│   ├── DateTimePickerIcons.java
│   ├── AudioTrack.java
│   ├── AudioPlayerLayout.java
│   ├── AudioPlayerState.java
│   ├── AudioPlayerException.java
│   ├── ProgressListener.java
│   ├── AudioEngine.java            播放引擎抽象（包内）
│   ├── ClipAudioEngine.java        Clip 实现（包内）
│   ├── AudioSeekSlider.java        进度条/波形 seek（包内）
│   ├── SolidBackgroundSliderUI.java 自绘滑块底色（包内）
│   ├── JPagedTable.java            分页表格（表格+分页条，包内可见组件）
│   ├── SolidBackgroundSliderUI.java 自绘滑块底色（包内）
│   ├── AudioWaveform.java          波形峰值提取（包内）
│   ├── AudioIcons.java             矢量图标（包内）
│   ├── AudioTime.java              时间格式化（包内）
│   ├── AudioFileFilter.java        音频文件判断（包内）
│   ├── EllipsisLabel.java          省略号标签（包内）
│   ├── JImageViewer.java
│   ├── ImageCanvas.java
│   ├── ImageFileFilter.java
│   ├── ImageLoader.java
│   ├── ImageTransform.java
│   ├── ThumbnailStrip.java
│   ├── JMultiSelectComboBox.java
│   ├── MultiSelectModel.java
│   ├── MultiSelectPopup.java
│   └── CheckListRenderer.java
├── event/
│   └── Events.java
└── util/
    ├── Edt.java
    └── BackgroundTask.java    后台任务 + EDT 回调派发
```

## 依赖方向

```text
Swinglet (swinglet-all, root)
   ├──► builder / util (swinglet-core)
   ├──► SvgIcons / IconLibraries (swinglet-icon)
   └──► 图标库提供者（swinglet-icon-antd，经 SPI 在运行时发现）

swinglet-core: builder ──► component ──► event / JDK / FlatLaf
                     └──► util
                     └──► JDK / FlatLaf
```

规则：

1. `component` **不能** import `builder`，也不能 import 根包 `Swinglet`。
2. `builder` 可以 import `component`；不能反向依赖 `Swinglet`。
3. `component` 可以依赖 `event`、`util`、Swing/FlatLaf 等运行时库。
4. `Swinglet`（`swinglet-all`）作为门面，可以 import `builder` 和图标门面，但不承载组件或图标实现。
5. `FrameBuilder` 使用 `util.Edt`，不 import `Swinglet`，避免根包与 builder 的循环依赖。
6. `swinglet-core` 不依赖 `swinglet-all`、`swinglet-icon` 或图标库模块；core 测试不得引入
   `swinglet-all`，只能直接使用 Builder / 组件 / `Edt`。
7. 图标库导出实现 `IconLibrary` 的枚举句柄，并提供实现 `IconLibraryProvider` 的服务类，
   注册到 `META-INF/services/buddha.swinglet.icon.IconLibraryProvider`；不依赖 `swinglet-all`，
   新图标库只需加入 classpath，无需修改 `Swinglet`。
8. `swinglet-all` 用 `api` 聚合 core、icon、icon-antd；`demo` 只依赖 `swinglet-all`。

## 命名与归属

| 类型 | 归属 | 例子 |
| :--- | :--- | :--- |
| 自定义组件（`J` 前缀） | `component` | `JEventPanel`、`JImageViewer`、`JMultiSelectComboBox`、`JDropdown` |
| 组件私有辅助类 | `component` | `ImageCanvas`、`MultiSelectPopup`、`MultiSelectModel`、`CheckListRenderer` |
| Builder（`XxxBuilder`） | `builder` | `ButtonBuilder`、`TableBuilder`、`PagedTableBuilder`、`CheckBoxBuilder`、`RadioButtonBuilder`、`JImageViewerBuilder` |
| 构建期枚举/样式 | `builder` | `ButtonVariant`、`ButtonStyles`、`FlatStyles` |
| 统一工厂方法 / 图标使用 | `swinglet-all` 根包 `Swinglet` | `Swinglet.multiSelectComboBox(...)`、`Swinglet.icon(...)` |
| SVG 渲染、SPI 与发现门面 | `swinglet-icon` | `SvgIcons`、`IconLibrary`、`IconLibraries` |
| 图标库句柄 / 提供者 | 独立 `swinglet-icon-*` 模块 | `AntdIconLibrary.ANTD`、`AntdIconLibraryProvider` |
| 事件/EDT 基础设施 | `event` / `util` | `Events`、`Edt`、`BackgroundTask` |

> 判断规则：运行时组件及其私有依赖放 `component`；只在构建阶段使用的 Builder、变体、样式放 `builder`。

## 测试目录

测试包保持扁平，与被测类一致：

```text
swinglet-core/src/test/java/buddha/swinglet/
├── builder/
│   ├── ButtonBuilderTest.java
│   ├── LabelBuilderTest.java
│   ├── TextFieldBuilderTest.java
│   ├── PasswordFieldBuilderTest.java
│   ├── AudioPlayerBuilderTest.java
│   ├── DateTimePickerBuilderTest.java
│   ├── ConfirmPopoverBuilderTest.java
│   ├── DescriptionBuilderTest.java
│   ├── DrawerBuilderTest.java
│   ├── FormBuilderTest.java
│   ├── MessageBuilderTest.java
│   ├── ModalBuilderTest.java
│   ├── ErrorDialogBuilderTest.java
│   ├── PaginationBuilderTest.java
│   ├── TableBuilderTest.java
│   ├── PagedTableBuilderTest.java
│   ├── NotificationBuilderTest.java
│   ├── StepsBuilderTest.java
│   ├── BreadcrumbBuilderTest.java
│   ├── SwitchBuilderTest.java
│   ├── CheckBoxBuilderTest.java
│   ├── RadioButtonBuilderTest.java
│   ├── CheckBoxGroupBuilderTest.java
│   ├── RadioGroupBuilderTest.java
│   ├── TransferBuilderTest.java
│   ├── TreeSelectBuilderTest.java
│   ├── PanelBuilderTest.java
│   ├── SkeletonBuilderTest.java
│   ├── TextAreaBuilderTest.java
│   ├── WatermarkBuilderTest.java
│   ├── SplitPaneBuilderTest.java
│   ├── JCollapsePanelBuilderTest.java
│   ├── JCollapseBuilderTest.java
│   └── ...
└── component/
    ├── JEventPanelTest.java
    ├── JTextAreaPaneTest.java
    ├── JSelectableLabelTest.java
    ├── JSkeletonTest.java
    ├── JSkeletonPanelTest.java
    ├── JWatermarkTest.java
    ├── JBreadcrumbTest.java
    ├── JAudioPlayerTest.java
    ├── AudioSeekSliderTest.java
    ├── JDateTimePickerTest.java
    ├── JConfirmPopoverTest.java
    ├── JDescriptionTest.java
    ├── JLoadingTest.java
    ├── JFormTest.java
    ├── JModalTest.java
    ├── FormFieldTest.java
    ├── JNotificationTest.java
    ├── JErrorDialogTest.java
    ├── ErrorHandlerTest.java
    ├── JSwitchTest.java
    ├── AnsiTextParserTest.java
    ├── JLogViewTest.java
    ├── LogViewBuilderTest.java
    ├── ProcessLogPumpTest.java
    ├── ProcessLogPumpTestMain.java
    ├── ConfirmPopoverSnapshot.java
    ├── DateTimeFormatsTest.java
    ├── CalendarPanelTest.java
    ├── TimePanelTest.java
    ├── DateTimePickerPopupSnapshot.java
    ├── AudioTimeTest.java
    ├── AudioWaveformTest.java
    ├── ClipAudioEngineTest.java
    ├── FakeAudioEngine.java
    ├── JImageViewerTest.java
    ├── ImageTransformTest.java
    ├── JMultiSelectComboBoxTest.java
    ├── MultiSelectModelTest.java
└── util/
    └── BackgroundTaskTest.java
```

`swinglet-all` 的测试位于 `swinglet-all/src/test/java/buddha/swinglet/`：

```text
├── SwingletFacadeTest.java
├── SwingletIconTest.java
├── SwingletErrorHandlerTest.java
└── SwingletBackgroundTaskTest.java
```

## 新增代码检查清单

- 新增自定义组件 → 直接放 `component/<Name>.java`，不要再建子包。
- 新增组件私有 renderer/model/popup → 也直接放 `component`，用类名区分。
- 新增 Builder → 直接放 `builder/<Name>Builder.java`。
- 新增组件变体/样式 → 放 `builder`。
- 新增工厂方法 → 只加到 `Swinglet`。
- 新增外部图标库 → 新建 `swinglet-icon-*` 模块，导出实现 `IconLibrary` 的枚举句柄，
  提供实现 `IconLibraryProvider` 的服务类并注册，通常通过 `SvgIcons` 渲染资源；
  不要修改 `Swinglet` 或让提供者依赖 `swinglet-all`。
- 新增图标使用入口 → 只加到 `swinglet-all` 的 `Swinglet`，底层仍委托 `swinglet-icon`。
- 检查依赖方向：`component` 不能反向依赖 `builder`，`builder` 不能依赖 `Swinglet`。
- 类数量继续增长时，优先考虑拆模块，而不是重新引入子包。
