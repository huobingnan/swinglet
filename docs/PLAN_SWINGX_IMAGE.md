# SwingX 集成与图片查看器规划（草案）

> 状态：已确认并落地 · 2026-12-12
>
> 本文只做方案与细节确认，确认后再进入编码。代码示例用于表达设计意图，最终签名可能调整。

---

## 1. 本次目标

1. 把 SwingX 的增强组件接入 `SwingNext` 单一工厂，不新增分散的工厂类。
2. 实现一个可嵌入的图片查看器组件，工业级基础能力（打开、缩放、适应窗口、拖动、旋转、状态栏、拖放）。
3. 保持 M0 的约定：`build()` 返回 Swing 组件、Builder 一次性、`customize(...)` 逃生舱。
4. 不破坏现有 `SwingNext.button / label / textField / panel / frame` API。

---

## 2. 现状与关键发现

### 2.1 依赖现状

| 项 | 值 |
| :--- | :--- |
| SwingX 坐标 | `org.swinglabs.swingx:swingx-all:1.6.5-1` |
| 体积 | 约 1.4 MB |
| 字节码 | Java 6（class 50），JDK 17 可加载运行 |
| 传递依赖 | 无（POM 中各模块为 optional） |
| 许可证 | **LGPL 2.1** |
| 维护状态 | 已停止维护（1.6.5-1 之后无新版本） |

当前 `build.gradle` 里 SwingX 已改为 `api`，说明设计上准备把 JX 类型暴露给使用者。

> **构建现状**：SwingX 与 EventBus 依赖已接好。EventBus 的 JVM 版本使用
> `org.greenrobot:eventbus-java:3.3.1`；`org.greenrobot:eventbus` 是 Android AAR，不能直接用于本工程。

### 2.2 SwingX 组件能力盘点

**高价值、建议第一批暴露：**

| 组件 | 增强点 |
| :--- | :--- |
| `JXTable` | 列控制、排序/过滤、高亮、pack、rollover |
| `JXTree` | 搜索、高亮、展开/收起全部、rollover |
| `JXList` | 排序、过滤、高亮、rollover |
| `JXComboBox` | 高亮、字符串匹配、增强渲染 |
| `JXDatePicker` | 日期选择、格式化、月份视图 |
| `JXMonthView` | 月历、多选、标记日期 |
| `JXBusyLabel` | 忙碌动画 |
| `JXHyperlink` | 链接按钮 |
| `JXSearchField` | 搜索框、即时搜索、最近搜索 |
| `JXStatusBar` | 状态栏容器 |
| `JXTaskPane` / `JXTaskPaneContainer` | 可折叠任务面板 |
| `JXCollapsiblePane` | 可折叠容器 |
| `JXTitledPanel` | 带标题面板 |
| `JXHeader` | 页面头部 |

**进阶、第二批：**

`JXTreeTable`、`JXMultiSplitPane`、`JXMultiThumbSlider`、`JXErrorPane`、`JXLoginPane`、
`JXTipOfTheDay`、`JXFindPanel` / `JXFindBar`、`JXGraph`、`JXGradientChooser`、
`JXColorSelectionButton`、`JXRadioGroup`。

**不建议包装（太薄或与现有 API 重复）：**

`JXTextField`、`JXTextArea`、`JXFormattedTextField`、`JXPasswordField`、`JXPanel`、
`JXFrame`、`JXDialog`、`JXRootPane`。

### 2.3 与 FlatLaf 的视觉兼容性（已做无头冒烟）

- `JXImageView`、`JXTable`、`JXTree`、`JXList`、`JXBusyLabel`、`JXSearchField`、
  `JXHyperlink`、`JXStatusBar` 可以正常创建和绘制。
- `JXDatePicker` 默认样式不在 FlatLaf 体系内；`SwingXStyles` 已对齐字体、背景和文本框边框。
- `JXTaskPane` 的灰色渐变已改为平色；`JXTitledPanel` 标题栏仍保留 SwingX 的深色绘制，可按需进一步定制。
- 结论：**需要一层 `SwingXStyles` 做字体、颜色、边框的轻度对齐**；不承诺所有组件像素级一致。
- 无头测试注意：`JXTable` / `JXTree` / `JXList` 的 rollover 在 resize 时会调用
  `getMousePosition()`，无头环境抛 `HeadlessException`。测试里需要 `setRolloverEnabled(false)`
  或避免 resize；生产环境正常。

![SwingX 容器对齐后](images/swingx-gallery-container.png)

### 2.4 SwingX 自带 `JXImageView`

SwingX **其实带了一个 `JXImageView`**，但它比较基础：

![SwingX JXImageView](images/swingx-jximageview.png)

| 能力 | JXImageView | 我们的 `JImageViewer`（已实现） |
| :--- | :--- | :--- |
| 显示图片 / 棋盘格背景 | ✅ | ✅ |
| 拖动平移 | ✅（editable） | ✅ |
| 缩放 | ✅ `setScale`，2 倍步进 | ✅ 滚轮/按钮，5%–800% |
| 适应窗口 | ❌ | ✅ |
| 光标位置缩放 | ❌ | ✅ |
| 旋转 | ✅ 但动作已废弃，且会改写图像 | ✅ 视图旋转，不改原图 |
| 工具栏 / 状态栏 | ❌ | ✅ |
| 异步加载 / 错误状态 | ❌ | ✅ |
| 目录内上一张/下一张 | ❌ | ✅（可选） |
| 平滑插值 | 默认绘制 | ✅ 可控 |
| 现代 LAF | ❌ | ✅ |

结论：**自研 `JImageViewer`，`JXImageView` 只作为参考，或作为可选的 `xImageView()` 低阶组件。**

---

## 3. SwingX 集成方案

### 3.1 工厂与命名（推荐：显式 opt-in）

所有 SwingX 组件仍然从 `SwingNext` 进入，统一加 `x` 前缀，和标准 Swing 组件区分：

```java
JXTable table = SwingNext.xTable(model)
        .columnControl(true)
        .packAll()
        .build();

JXDatePicker picker = SwingNext.xDatePicker(new Date())
        .formats("yyyy-MM-dd")
        .build();

JXTaskPane pane = SwingNext.xTaskPane("高级设置")
        .collapsed(true)
        .content(content)
        .build();

JXSearchField search = SwingNext.xSearchField()
        .instantSearch(true)
        .onSearch(text -> ...)
        .build();
```

候选方法：

```text
xTable / xTree / xList / xComboBox
xDatePicker / xMonthView
xBusyLabel / xHyperlink / xSearchField / xStatusBar
xTaskPane / xTaskPaneContainer / xCollapsiblePane / xTitledPanel / xHeader
xTreeTable / xMultiSplitPane        （第二批）
xImageView                          （可选，若需要保留 SwingX 原始查看器）
```

不推荐把 `SwingNext.table()` 直接改成 `JXTable`：

- 标准 `JTable` 仍然有用，强迫所有用户接受 SwingX 会增加不可控项。
- “渐进式”要求用户能选择增强程度。
- 未来自己的 `TableBuilder` 可以作为更高层封装，内部再决定用 `JTable` 还是 `JXTable`。

### 3.2 构建器约定

- 所有 `JX*Builder` 继承 `ComponentBuilder<JX..., XxxBuilder>`（JX 组件都是 `JComponent` 子类）。
- `build()` 返回 JX 原生组件；Builder 一次性；`customize(...)` 可用。
- 只封装高频能力，其余通过 `customize` 或原生 API 操作。
- 不复制 SwingX 的全部 API；避免出现第二个“大而全”的包装层。

示例：

```java
public final class JXTableBuilder extends ComponentBuilder<JXTable, JXTableBuilder> {
    private TableModel model;
    private boolean columnControl = true;
    private boolean packAll;

    public JXTableBuilder columnControl(boolean visible) { ... }
    public JXTableBuilder packAll() { ... }

    @Override protected JXTable create() {
        return new JXTable(model);
    }

    @Override protected void apply(JXTable table) {
        super.apply(table);
        table.setColumnControlVisible(columnControl);
        if (packAll) table.packAll();
    }
}
```

### 3.3 样式方案

新增 `buddha.swingnext.builder.SwingXStyles`，在 `SwingNext.install()` 中调用：

- 字体统一取 `UIManager.getFont("Label.font")`。
- 颜色统一取 FlatLaf 的 `Panel.background`、`Label.foreground`、`Component.borderColor`。
- 对 `JXTaskPane` 覆盖标题渐变/前景/字体。
- 对 `JXDatePicker` 设置编辑器字体、边框、背景。
- 对 `JXStatusBar` / `JXBusyLabel` 设置前景色。
- 其余组件先用 FlatLaf 默认值，逐个截图验证。

不承诺所有 SwingX 组件完全 FlatLaf 化；重组件（`JXTreeTable`、`JXMultiSplitPane`）后续再调。

### 3.4 依赖与模块

当前 SwingX 在 core 里且是 `api`。两种选择：

| 方案 | 优点 | 代价 |
| :--- | :--- | :--- |
| A. 保留在 core，`api` 依赖（推荐） | 单一工厂最自然；类型可直接使用 | 所有使用者继承 LGPL 2.1 依赖；体积 +1.4MB |
| B. 拆 `swingnext-swingx` 可选模块 | core 保持轻/纯许可 | 工厂被拆成两个入口，违背“一个工厂”；需要额外模块 |

如果未来要发布纯 Apache 2.0 的 core，建议走 B；当前为了“一个工厂”和开发速度，建议 A，并在 README/许可证说明中写明 SwingX LGPL 2.1。

---

## 4. 图片查看器方案

### 4.1 方案选择（推荐：自研）

- **A. 自研 `JImageViewer` + 自绘 `ImageCanvas`（推荐）**
  - 完全控制缩放、平移、旋转、光标定位缩放、插值、状态栏。
  - 不依赖 SwingX 的 `JXImageView`，避免其废弃 API 和样式问题。
  - 代码量约 600–900 行，可测试。
- **B. 包装 `JXImageView`**
  - 代码少，自带拖动和拖放。
  - 但缺少适应窗口、滚轮缩放、光标缩放、工具栏/状态栏、异步加载，旋转动作已废弃。
- **C. 两者都提供**
  - `imageViewer()` 自研，`xImageView()` 暴露 SwingX 原始组件。

### 4.2 功能范围

**MVP（建议第一版）：**

- 打开图片：工具栏按钮、`Ctrl+O`、拖放文件、`open(File)` / `open(Image)` API。
- 适应窗口；窗口 resize 时保持适应模式。
- 缩放：工具栏 ±、滚轮、5%–800%、100%、适应窗口。
- 平移：鼠标拖动；边界约束；图片小于视口时自动居中。
- 旋转：左转/右转 90°（只改视图，不改原图）；重置。
- 棋盘格透明背景；空状态提示；加载中状态；错误提示。
- 工具栏 + 状态栏（文件名、尺寸、缩放比例）。
- 键盘快捷键：`+` / `-` / `0` / `F` / `R` / 方向键。
- 目录内上一张/下一张（建议 MVP 就带上，成本低）。

**进阶（后续）：**

- 缩略图/胶片条。
- 全屏、幻灯片。
- EXIF 方向/元数据。
- 动图 GIF、SVG。
- 保存/导出、裁剪/编辑。
- 多图对比。

### 4.3 架构

```
buddha.swingnext.component
├── JImageViewer.java          // 公开组件，extends JEventPanel
├── ImageCanvas.java           // 包内可见，自绘 canvas
├── ImageTransform.java        // 纯计算：fit/zoom/pan/rotate（可单测）
├── ImageLoader.java           // 异步加载（SwingWorker）
├── ImageFileFilter.java       // 文件选择器过滤器
└── ThumbnailStrip.java        // 缩略图条

buddha.swingnext.builder
└── JImageViewerBuilder.java   // Builder
```

`JImageViewer` 组合：`JToolBar`（上）+ `ImageCanvas`（中）+ 状态栏（下）。
不把自绘逻辑塞进 `JImageViewer`，保证 transform 可独立测试。

### 4.4 API 草案

```java
JImageViewer viewer = SwingNext.imageViewer()
        .toolbar(true)
        .statusBar(true)
        .dragAndDrop(true)
        .background(new Color(0x1f2937))
        .build();

viewer.open(new File("photo.jpg"));
viewer.zoomIn();
viewer.fitToWindow();
viewer.rotateRight();
```

![JImageViewer](images/jimageviewer.png)

公开方法：

```java
void open(File file);
void open(Image image);
void close();

void zoomIn();
void zoomOut();
void setZoom(double zoom);
double getZoom();
void fitToWindow();
void actualSize();

void rotateLeft();
void rotateRight();
void resetRotation();
void resetView();

void previous();
void next();

void setToolbarVisible(boolean visible);
void setStatusBarVisible(boolean visible);
void setDragAndDropEnabled(boolean enabled);

Image getImage();
File getFile();
```

可选：`addPropertyChangeListener` 监听 `image` / `zoom` / `rotation` / `file`。

### 4.5 渲染与交互

- 使用 `AffineTransform` 统一处理旋转 + 缩放 + 平移：
  `translate(viewCenter + pan) → rotate → scale → translate(-imageCenter)`。
- `fitToWindow()`：按旋转后的图像尺寸计算缩放，留 24px 边距；可选择是否允许小图放大。
- 滚轮缩放：以光标下的图像点为锚点，缩放后保持该点位置不变。
- 平移约束：图像大于视口时不允许拖出空白；小于视口时居中。
- 旋转：视图旋转 90° 的整数倍；旋转时保持中心点，重新计算 fit。
- 插值：放大用双线性，缩小用双三次；开启抗锯齿。
- 棋盘格：按视口坐标绘制，避免随缩放变形。
- 异步加载：`SwingWorker` 读取图片；加载中显示遮罩；失败显示错误信息；取消上一次加载。
- 拖放：`TransferHandler` 接收 `javaFileListFlavor`，拖入时高亮。
- 快捷键：用 `InputMap/ActionMap`，`WHEN_ANCESTOR_OF_FOCUSED_COMPONENT`，不抢全局键。
- 大图：首版直接 `ImageIO.read`；后续可加 subsampling/内存上限保护。

### 4.6 格式与限制

首版使用 JDK 自带 `ImageIO`：

- 支持：JPEG、PNG、GIF（首帧）、BMP、WBMP；JDK 17 还支持 TIFF。
- 不支持：SVG、WebP、动图播放、EXIF 方向。
- 这些作为后续可选项，需要额外依赖（如 TwelveMonkeys、metadata-extractor、Batik）。

### 4.7 演示与测试

- `JImageViewerDemo`：窗口 + `JImageViewer` + 打开按钮；首屏用 Java2D 生成一张示例图，避免外部图片版权。
- `SwingXGallery`：展示第一批 SwingX 组件，供视觉验收。
- 单元测试：
  - `ImageTransform` 的 fit/zoom-at-point/pan clamp/rotation 纯计算。
  - `JImageViewer` 打开生成图片、缩放、旋转、绘制到 `BufferedImage`。
  - SwingX builders 类型/属性；无头环境下关闭 rollover 或避免 resize。
- 截图：更新 `docs/images/`，README 展示查看器。

---

## 5. 里程碑建议

| 阶段 | 内容 | 验收 |
| :--- | :--- | :--- |
| **S0 集成骨架** | 修复/确认 EventBus 行；`SwingXStyles`；`SwingNext.x*` 工厂；先做 `xTable` + `xDatePicker` 两个样板 | 构建通过；两个组件可显示；样式可接受 |
| **S1 SwingX 核心集** | 3.1 第一批组件 + builders + 测试 + `SwingXGallery` | 画廊可运行；11+ 新测试通过 |
| **S2 SwingX 进阶** | TreeTable、MultiSplitPane、ErrorPane、LoginPane 等按需 | 按反馈 |
| **I1 图片查看器 MVP** | 4.2 MVP + `JImageViewerDemo` + 测试 | 可打开/缩放/拖动/旋转/拖放；截图 |
| **I2 查看器进阶** | 缩略图、全屏、幻灯片、EXIF、动图等 | 按反馈 |

建议顺序：**S0 → I1 → S1 → S2/I2**。图片查看器是独立组件，先交付可以尽早验证手感；
SwingX 核心集随后补齐。若更想先要增强组件，也可以 S0 → S1 → I1。

---

## 6. 风险

| 风险 | 影响 | 对策 |
| :--- | :--- | :--- |
| SwingX LGPL 2.1 | 与 Apache 2.0 发行策略冲突 | core `api` + 文档声明；或拆可选模块 |
| SwingX 停止维护 | 后续 JDK/LAF 兼容问题无人修 | 隔离在 `builder` 包；只封装高频组件；可替换 |
| SwingX 与 FlatLaf 视觉不一致 | 界面割裂 | `SwingXStyles` 轻度对齐；逐组件截图；接受部分原生风格 |
| 无头 rollover 异常 | 测试失败 | 测试关闭 rollover；避免 resize |
| 查看器 transform 数学复杂 | 缩放/旋转错位 | 抽出 `ImageTransform` 纯函数 + 单测 |
| 大图/动图/OOM | 打开大图卡顿或崩溃 | 异步加载；首版限制；后续 subsampling |
| 工厂方法膨胀 | `SwingNext` 过大 | 分区注释；SwingX 统一 `x` 前缀；必要时再评估命名空间 |

---

## 7. 已确认决策（2026-12-12）

| 决策 | 结果 |
| :--- | :--- |
| SwingX 首批范围 | **核心增强集**：Table/Tree/List/Combo、DatePicker/MonthView、BusyLabel/Hyperlink/SearchField/StatusBar、TaskPane/CollapsiblePane/TitledPanel/Header |
| 命名 | **`x` 前缀，显式 opt-in**；标准 `table/tree/list/comboBox` 仍保留原生 Swing |
| 依赖与许可 | **core `api` 依赖**，接受并标注 SwingX LGPL 2.1 |
| 查看器方案 | **自研 `JImageViewer` + 自绘 `ImageCanvas`** |
| 查看器 MVP | 基础查看 + 目录上一张/下一张 + 缩略图胶片条 + 全屏/幻灯片 |
| EventBus | 补全依赖，使用 **`org.greenrobot:eventbus-java:3.3.1`** |
| 本次不做 | EXIF、动图 GIF、SVG、编辑/保存；进阶 SwingX 组件 |

## 8. 实现进度

### 已完成

- 构建恢复：SwingX `api` 依赖 + EventBus Java 依赖。
- `SwingXStyles`：TaskPane 平色、DatePicker 字体/边框、TaskPane 字体颜色。
- 15 个 SwingX Builder + `SwingNext.x*` 工厂方法：
  `xTable` / `xTree` / `xList` / `xComboBox` / `xDatePicker` / `xMonthView` /
  `xBusyLabel` / `xHyperlink` / `xSearchField` / `xStatusBar` / `xTaskPane` /
  `xTaskPaneContainer` / `xCollapsiblePane` / `xTitledPanel` / `xHeader`。
- `JImageViewer` + `JImageViewerBuilder` + `ImageCanvas` + `ImageTransform` + `ImageLoader` +
  `ThumbnailStrip` + `ImageFileFilter`。
- `JImageViewer` 支持：打开/异步加载、适应窗口、滚轮/按钮缩放、拖动平移、视图旋转、
  状态栏、目录导航、缩略图、全屏、幻灯片、拖放、键盘快捷键。
- demo：`JImageViewerDemo`、`SwingXGalleryDemo`、`JImageViewerSnapshot`、`SwingXGallerySnapshot`。
- 截图：`docs/images/jimageviewer.png`、`docs/images/swingx-gallery-date.png`、
  `docs/images/swingx-gallery-container.png`。

### 验证

- `./gradlew clean build` 通过。
- 本专项相关 30 个用例通过（SwingX 17 + 查看器 13）；叠加原有 11 个、事件总线 8 个、多选 ComboBox 24 个，当前总计 73 个。
- `./gradlew :swingnext-demo:imageViewerSnapshot` 与
  `./gradlew :swingnext-demo:swingxGallerySnapshot` 可生成无头截图。

### 后续

- M1/M2 原有组件与弹框/主题。
- SwingX 进阶组件（TreeTable、MultiSplitPane、ErrorPane 等）。
- JImageViewer 进阶：EXIF、动图 GIF、SVG、胶片条增强、编辑/保存。
- EventBus 目前提供 `buddha.swingnext.event.Events` 基础封装，暂未用于查看器内部（查看器使用 Swing 原生监听/属性变更）。
