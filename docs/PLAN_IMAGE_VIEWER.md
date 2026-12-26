# 图片查看器规划

> 状态：已落地 · 2026-12-12（2026-12-27 从 SwingX 联合专项中拆分）
>
> 本文只做方案与细节确认，确认后再进入编码。代码示例用于表达设计意图，最终签名可能调整。

> **历史说明**：本专项原名 `PLAN_SWINGX_IMAGE.md`，早期与 SwingX 集成放在一起。
> 2026-12-27 因 Apache 2.0 分发目标移除 SwingX（LGPL 2.1，copyleft），
> 查看器部分本就是**自研**、不依赖 SwingX，故独立成文。

---

## 1. 本次目标

1. 实现一个可嵌入的图片查看器组件，工业级基础能力（打开、缩放、适应窗口、拖动、旋转、状态栏、拖放）。
2. 保持 M0 的约定：`build()` 返回 Swing 组件、Builder 一次性、`customize(...)` 逃生舱。
3. 不破坏现有 `Swinglet.button / label / textField / panel / frame` API。

---

## 2. 方案选择：自研

- **A. 自研 `JImageViewer` + 自绘 `ImageCanvas`（已采用）**
  - 完全控制缩放、平移、旋转、光标定位缩放、插值、状态栏。
  - 不依赖 SwingX 的 `JXImageView`，避免其废弃 API 和样式问题。
  - 代码量约 600–900 行，可测试。
- **B. 包装 `JXImageView`（已否决）**
  - 代码少，自带拖动和拖放。
  - 但缺少适应窗口、滚轮缩放、光标缩放、工具栏/状态栏、异步加载，旋转动作已废弃。

### 2.1 与 `JXImageView` 的能力对比（决策依据）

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

结论：**自研 `JImageViewer`**，查看器不引入任何 copyleft 依赖。

---

## 3. 功能范围

**MVP（第一版）：**

- 打开图片：工具栏按钮、`Ctrl+O`、拖放文件、`open(File)` / `open(Image)` API。
- 适应窗口；窗口 resize 时保持适应模式。
- 缩放：工具栏 ±、滚轮、5%–800%、100%、适应窗口。
- 平移：鼠标拖动；边界约束；图片小于视口时自动居中。
- 旋转：左转/右转 90°（只改视图，不改原图）；重置。
- 棋盘格透明背景；空状态提示；加载中状态；错误提示。
- 工具栏 + 状态栏（文件名、尺寸、缩放比例）。
- 键盘快捷键：`+` / `-` / `0` / `F` / `R` / 方向键。
- 目录内上一张/下一张。

**进阶（后续）：**

- 缩略图/胶片条。
- 全屏、幻灯片。
- EXIF 方向/元数据。
- 动图 GIF、SVG。
- 保存/导出、裁剪/编辑。
- 多图对比。

---

## 4. 架构

```
buddha.swinglet.component
├── JImageViewer.java          // 公开组件，extends JEventPanel
├── ImageCanvas.java           // 包内可见，自绘 canvas
├── ImageTransform.java        // 纯计算：fit/zoom/pan/rotate（可单测）
├── ImageLoader.java           // 异步加载（SwingWorker）
├── ImageFileFilter.java       // 文件选择器过滤器
└── ThumbnailStrip.java        // 缩略图条

buddha.swinglet.builder
└── JImageViewerBuilder.java   // Builder
```

`JImageViewer` 组合：`JToolBar`（上）+ `ImageCanvas`（中）+ 状态栏（下）。
不把自绘逻辑塞进 `JImageViewer`，保证 transform 可独立测试。

---

## 5. API 草案

```java
JImageViewer viewer = Swinglet.imageViewer()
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

---

## 6. 渲染与交互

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

---

## 7. 格式与限制

首版使用 JDK 自带 `ImageIO`：

- 支持：JPEG、PNG、GIF（首帧）、BMP、WBMP；JDK 17 还支持 TIFF。
- 不支持：SVG、WebP、动图播放、EXIF 方向。
- 这些作为后续可选项，需要额外依赖（如 TwelveMonkeys、metadata-extractor、Batik）；
  引入前需确认所选依赖为宽松许可。

---

## 8. 演示与测试

- `JImageViewerDemo`：窗口 + `JImageViewer` + 打开按钮；首屏用 Java2D 生成一张示例图，避免外部图片版权。
- 单元测试：
  - `ImageTransform` 的 fit/zoom-at-point/pan clamp/rotation 纯计算。
  - `JImageViewer` 打开生成图片、缩放、旋转、绘制到 `BufferedImage`。
- 截图：`./gradlew :swinglet-demo:imageViewerSnapshot` 生成 `docs/images/jimageviewer.png`。

---

## 9. 风险

| 风险 | 影响 | 对策 |
| :--- | :--- | :--- |
| 查看器 transform 数学复杂 | 缩放/旋转错位 | 抽出 `ImageTransform` 纯函数 + 单测 |
| 大图/动图/OOM | 打开大图卡顿或崩溃 | 异步加载；首版限制；后续 subsampling |
| 进阶格式依赖许可不明 | 影响 Apache 2.0 分发 | 引入前逐个核对许可（TwelveMonkeys 为 BSD-3，metadata-extractor 为 Apache 2.0） |

---

## 10. 实现进度

### 已完成

- `JImageViewer` + `JImageViewerBuilder` + `ImageCanvas` + `ImageTransform` + `ImageLoader` +
  `ThumbnailStrip` + `ImageFileFilter`。
- `JImageViewer` 支持：打开/异步加载、适应窗口、滚轮/按钮缩放、拖动平移、视图旋转、
  状态栏、目录导航、缩略图、全屏、幻灯片、拖放、键盘快捷键。
- demo：`JImageViewerDemo`、`JImageViewerSnapshot`。
- 截图：`docs/images/jimageviewer.png`。

### 验证

- `./gradlew clean build` 通过。
- `./gradlew :swinglet-demo:imageViewerSnapshot` 可生成无头截图。

### 后续

- JImageViewer 进阶：EXIF、动图 GIF、SVG、胶片条增强、编辑/保存。
