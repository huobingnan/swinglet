# 音频播放组件规划（草案）

> 状态：**P0 + COMPACT/波形已落地（2026-12-12）**。播放列表、自动折叠、流式引擎见 P1。
>
> 目标：为 swinglet 设计一个现代、可访问、可渐进增强的音频播放组件，
> 保持“Builder 入口 + 原生 Swing 落点 + 零侵入”的框架原则。

---

## 1. 目标与范围

### 1.1 设计目标

| 目标 | 说明 |
| :--- | :--- |
| 原生 Swing | `JAudioPlayer` 是 `JEventPanel` 子类；`Swinglet.audioPlayer()` 返回 Builder，`build()` 返回原生组件 |
| 现代播放器体验 | 播放/暂停、进度拖动、时间、音量、静音、循环、加载/错误状态；布局参考现代播放器 bar |
| 渐进增强 | MVP 先做稳定可用的本地播放；播放列表、倍速、流媒体按阶段增加 |
| 零侵入 | 不改变 Swing 使用方式；通过 Builder/公开方法/监听器接入，不强制 EventBus |
| 可访问 | 键盘可操作、焦点可见、读屏有名称和值文本、不只用颜色表达状态 |
| 可测试 | 播放引擎与 UI 解耦；UI 测试用假引擎，不依赖真实声卡 |

### 1.2 MVP 范围

- 打开本地音频文件（WAV / AU / AIFF，Java Sound 原生支持）。
- 播放、暂停、停止、进度显示与拖动 seek。
- 音量、静音、单曲循环。
- 曲目标题、艺术家、封面（可选）；无封面时显示占位图。MVP 不解析标签，
  标题默认取文件名，艺术家/封面由调用方提供。
- 加载中 / 就绪 / 播放中 / 暂停 / 结束 / 错误状态。
- 拖放本地音频文件。
- `BAR`（完整横向播放条）与 `COMPACT`（紧凑条）两种布局。
- 可选的波形 seek：异步提取峰值，作为进度条显示。
- 键盘快捷键与基础无障碍支持。
- Builder + 运行时监听器；不强制接入 EventBus。

### 1.3 非目标（MVP 不做）

- 播放列表 / 队列 UI、随机播放、多曲目管理。
- 网络流、HLS、DASH、直播流。
- 倍速播放、变调、淡入淡出、交叉淡化。
- 频谱可视化、歌词。
- ID3/FLAC 等复杂元数据解析。
- 系统媒体键、系统通知、后台播放。
- 多声道/输出设备选择、音频会话中断处理。

这些能力在第 7 节路线图中按优先级逐步加入。

---

## 2. 现代音频播放器的设计参考

### 2.1 常见形态

现代桌面/移动播放器基本都围绕三种形态组织：

1. **持久播放条（player bar）**：固定在应用底部；左侧封面 + 曲目信息，中间传输控件，
   下方或中间是进度条，右侧音量/队列。Spotify、Apple Music、YouTube Music 桌面端
   都是这个结构。
2. **正在播放卡片（now playing card）**：大封面 + 标题 + 进度 + 控件 + 音量，
   适合侧栏或独立窗口。
3. **紧凑行（compact / mini）**：播放按钮 + 标题 + 时间 + 细进度条，
   适合列表行、工具栏、空间受限区域。

MVP 提供 **player bar + compact**；now playing card 放到 P1。

### 2.2 可借鉴的设计原则

| 原则 | 在本组件中的落地 |
| :--- | :--- |
| 进度是主交互 | seek 条是视觉重心之一；点击/拖动跳转；拖动时只预览、不反复 seek |
| 传输控件有层级 | 播放/暂停最大、最突出；停止/上一首/下一首次之；其余进溢出菜单 |
| 时间可读 | 当前时间在左、总时长在右；`m:ss` / `h:mm:ss`；用等宽数字或固定宽度避免跳动 |
| 音量不抢主操作 | 完整布局内联音量条，紧凑布局只保留静音按钮 + 弹层 |
| 状态明确 | 加载、播放、暂停、结束、错误都有明确视觉；不依赖单一颜色 |
| 键盘与读屏 | seek/音量遵循 slider 键盘规范；按钮有可访问名称；焦点顺序从左到右 |
| 动效克制 | 进度更新是功能性的；不做无意义的装饰动画；尊重“减少动态效果” |
| 主题跟随 | 颜色来自 `UIManager`/FlatLaf，不硬编码亮色主题；允许 accent 覆盖 |

### 2.3 参考来源

- Android Media3 / Material 3 的 player 默认布局：进度条居中，左侧当前位置，右侧总时长。
  <https://developer.android.com/reference/kotlin/androidx/media3/ui/compose/material3/PlayerDefaults>
- Apple Human Interface Guidelines · Playing audio：优先使用系统音量/音频路由，
  不重定义系统音频控制，处理中断。  
  <https://developer.apple.com/design/human-interface-guidelines/playing-audio>
- W3C WAI-ARIA APG · Media Seek Slider：方向键/Page Up/Page Down/Home/End，
  以及用 `aria-valuetext` 提供“几分几秒”的可读值。  
  <https://www.w3.org/WAI/ARIA/apg/patterns/slider/examples/slider-seek/>
- Red Hat Design System · Audio player accessibility：所有交互元素都可聚焦，
  焦点顺序稳定，键盘可完成播放与音量操作。  
  <https://github.com/RedHat-UX/red-hat-design-system/blob/main/elements/rh-audio-player/docs/50-accessibility.md>
- WCAG 2.2：非文本对比度 ≥ 3:1，最小目标尺寸 24×24 CSS px（本项目桌面场景按更宽松的
  32/44px 设计）。  
  <https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html>  
  <https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html>
- Java Sound 原生支持 WAV/AU/AIFF，不内置 MP3。  
  <https://docs.oracle.com/en/java/javase/17/troubleshoot/java-sound.html>

---

## 3. 视觉与交互设计

### 3.1 BAR 布局（默认）

适用宽度 ≥ 520px；首选尺寸 720×96，最小 520×88。

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│ ┌──────┐  Midnight City                              ⏮   ▶   ⏭      🔊 ────  │
│ │ art  │  M83 · Hurry Up, We're Dreaming                                  │
│ └──────┘                                                                     │
│  0:42   ─────────────●──────────────────────────────────────────────  3:18   │
└──────────────────────────────────────────────────────────────────────────────┘
```

- 第一行：封面（44×44，6px 圆角）+ 标题/艺术家（两行，省略号）+ 传输控件 + 音量。
- 第二行：当前时间 + seek 条（占据剩余宽度）+ 总时长。
- 传输控件居中；播放/暂停 44px，其余 32px 视觉、40px 命中区。
- 无曲目时：封面占位图，标题显示“未选择音频”，副标题提示“拖放音频文件到此处”，
  传输控件禁用，音量保留可用（可先调音量）。
- 加载中：播放按钮显示加载态，副标题显示“加载中…”，seek 禁用。
- 错误：副标题显示错误摘要，提供“重试”按钮；tooltip 显示详细原因。

### 3.2 COMPACT 布局（已落地）

适用宽度 300–520px；首选 380×64，最小 300×60。

```text
┌────────────────────────────────────────────────────┐
│ ┌───┐  Midnight City                 0:42    ▶  🔊 │
│ │art│  M83                                           │
│ └───┘  ─────────────●────────────────────────────── │
└────────────────────────────────────────────────────┘
```

- 封面 32×32；标题/艺术家单行或双行省略。
- 传输只保留播放/暂停；停止/上一首/下一首在 COMPACT 中直接隐藏，溢出菜单放到后续阶段。
- 音量只保留静音按钮；点击弹出小型音量滑块放到后续阶段。
- seek 条贴底，细轨 3px，命中高度 20px。
- 适合底部小条、列表行、侧栏。

### 3.3 尺寸与间距 token

| Token | 值 | 说明 |
| :--- | :--- | :--- |
| BAR 高度 | 96px | 两行 + 上下 12px inset |
| COMPACT 高度 | 64px | 两行 + 上下 8px inset |
| 水平 inset | 16px（BAR）/ 12px（COMPACT） | 跟随 `UIScale.scale` |
| 封面 | 44 / 32px | 圆角 6 / 4px |
| 主按钮 | 44×44 | 播放/暂停 |
| 次按钮 | 32×32 视觉，40×40 命中 | 上一首/下一首/停止/静音 |
| seek 轨 | 4px 视觉，24px 命中 | 悬停/聚焦时 thumb 12–14px |
| 音量条宽 | 72–80px | 完整布局内联 |
| 图标 | 16 / 20 / 24px | 1.5–2px stroke，单色 |
| 间距 | 4 / 8 / 12 / 16 | 统一 4px 网格 |

所有尺寸通过 `com.formdev.flatlaf.util.UIScale.scale(...)` 计算，保证 HiDPI 一致。

### 3.4 状态与视觉

| 状态 | 播放按钮 | 进度 | 文案/提示 | 其他 |
| :--- | :--- | :--- | :--- | :--- |
| `EMPTY` | 播放（禁用） | 0 / --:-- | “未选择音频” | 封面占位，seek 禁用 |
| `LOADING` | 加载态（禁用） | 不可拖 | “加载中…” | 可取消/重试 |
| `READY` | 播放 | 0 / 总时长 | 标题/艺术家 | seek 可用 |
| `PLAYING` | 暂停 | 实时前进 | 标题/艺术家 | 20Hz 更新 |
| `PAUSED` | 播放 | 保留位置 | 同上 | seek 可用 |
| `ENDED` | 重播 | 到末尾 | 同上 | 点击从头播放 |
| `ERROR` | 重试 | 禁用 | 错误摘要 | tooltip 详细错误 |

状态切换必须有明确的 `onStateChange` 回调，UI 和外部逻辑共用同一状态源。

### 3.5 进度与时间

- 时间格式：`< 1h` 用 `m:ss`（`0:42`、`3:18`），`>= 1h` 用 `h:mm:ss`（`1:02:03`）。
- 未知时长显示 `--:--`；加载中总时长显示 `--:--`。
- seek 拖动时：
  - 时间标签显示拖动预览位置；
  - 不向引擎连续发送 seek（避免卡顿/爆音）；
  - 释放时一次性 `seek`，如果拖到末尾则进入 `ENDED` 或回到起点。
- 进度条绘制三层：
  1. 底轨：`Component.borderColor`；
  2. 已缓冲：accent 的半透明版本（MVP 本地文件可全缓冲，视觉上可省略）；
  3. 已播放：accent 实色。
- 悬停/聚焦时 thumb 出现；非交互状态下 thumb 可隐藏，保持干净的轨。
- 时间标签用固定宽度或 tabular 字体，避免数字变化导致布局抖动。
- P1：悬停/拖动时在 thumb 上方显示时间气泡。
- 可选波形：异步提取峰值后，用柱状波形替代普通滑轨；已播放部分 accent，未播放部分
  弱化色；进度指示器是 4px 宽的 accent 圆角竖条（与波形带等高，落在已播放/未播放
  分界线上）；未开启/提取失败时自动回落为普通滑轨。
- 自绘滑块必须先铺父级背景色再绘制：`BasicSliderUI.paint` 只画轨道与 thumb，不擦背景，
  非不透明滑块在局部重绘时会残留旧像素（拖动出现拖影、残留圆环）。见
  `SolidBackgroundSliderUI`，并要求自绘元素不得越出滑块自身区域。

### 3.6 键盘与焦点

| 范围 | 按键 | 行为 |
| :--- | :--- | :--- |
| 播放器 | `Space` | 播放/暂停（焦点在播放器内且不在文本输入时） |
| 播放器 | `M` | 静音切换 |
| 播放器 | `Ctrl+←` / `Ctrl+→` | 上一首/下一首（有播放列表时） |
| seek | `←` / `→` | ±1 秒 |
| seek | `Page Up` / `Page Down` | ±15 秒 |
| seek | `Home` / `End` | 跳到开头/结尾 |
| volume | `↑` / `↓` | ±5% 音量 |
| volume | `Home` / `End` | 0% / 100% |
| 所有按钮 | `Enter` / `Space` | 触发原生按钮动作 |

- 焦点顺序：封面/标题（若可点击）→ 播放/暂停 → 停止 → 上一首 → 下一首 → seek →
  音量 → 静音。不可交互的标签不进入 Tab 链。
- 全局快捷键只在播放器内部生效（`WHEN_ANCESTOR_OF_FOCUSED_COMPONENT`），
  避免和页面其他输入控件冲突。
- 焦点环使用 FlatLaf 默认 focus ring，不额外自绘。

### 3.7 可访问性

- `JAudioPlayer` 设置 accessible name：“音频播放器”。
- 播放/暂停按钮名称随状态变化：“播放”“暂停”；`AccessibleDescription` 带快捷键提示。
- seek 条：
  - `AccessibleName = "播放进度"`;
  - `AccessibleDescription` 使用“已播放 1 分 30 秒，共 3 分 45 秒”这种人类可读值，
    对应 ARIA 的 `aria-valuetext` 思路；
  - 保留 `JSlider` 的数值语义，方便读屏读取百分比/数值。
- 音量条名称“音量”，静音按钮名称“静音/取消静音”。
- 所有交互控件最小 32×32（桌面），主按钮 44×44；满足 WCAG 2.2 最小目标尺寸。
- 错误/播放状态不能只靠颜色：图标形状（播放/暂停/重试）、文案、tooltip 共同表达。
- 对比度：正文 4.5:1，控件/焦点环 3:1；亮暗主题都要截图检查。
- 读屏验收：用系统读屏或 Accessibility Inspector 走一遍播放、暂停、seek、静音。

### 3.8 主题与视觉

- 背景：`Panel.background`；需要分隔时用 `Component.borderColor` 1px 顶边，不画重边框。
- 主 accent：默认取 `Component.focusColor`（FlatLaf accent），可用 `.accent(Color)` 覆盖；
  不硬编码蓝色。
- 文本：标题 `Label.foreground`，次要信息 `Label.disabledForeground`。
- 误差色：`Component.error.focusedBorderColor`，与文本框校验保持一致（1px，不叠加 outline）。
- 图标：单色 SVG，使用 `FlatSVGIcon` + color filter 跟随前景色；
  禁用态降低透明度，不换成另一套图标。
- 亮/暗主题：不在组件里写死白色/黑色；快照测试覆盖 FlatLightLaf / FlatDarkLaf。

### 3.9 响应式

MVP 提供显式的 `BAR` / `COMPACT` 布局，不做自动折叠；按宽度自动折叠放到 P1：

| 宽度 | 行为 |
| :--- | :--- |
| ≥ 560 | 完整：封面 + 艺术家 + 上一首/下一首 + 内联音量 |
| 440–560 | 隐藏艺术家，保留封面和完整传输 |
| 360–440 | 隐藏封面，保留标题 + 播放/暂停 + seek + 静音 |
| < 360 | MINI：播放/暂停 + 标题 + 时间，seek 贴底细线 |

自动折叠必须有稳定的布局断言，避免窗口缩放时控件闪烁。

---

## 4. 架构设计

### 4.1 类结构

```text
buddha.swinglet.component
├── JAudioPlayer              // 对外组件：视图 + 控制器 + 状态
├── AudioTrack                // 曲目数据（URI、标题、艺术家、封面）
├── AudioPlayerLayout         // BAR / COMPACT
├── AudioPlayerState          // EMPTY/LOADING/READY/PLAYING/PAUSED/ENDED/ERROR
├── AudioPlayerException      // 打开/播放错误的统一异常
├── ProgressListener          // (position, duration) 进度回调
├── AudioEngine               // 播放引擎抽象（包内可见）
├── ClipAudioEngine           // 基于 javax.sound.sampled.Clip 的 MVP 实现（包内）
├── AudioSeekSlider           // 进度条：普通滑轨或波形 seek（包内）
├── AudioWaveform             // 音频峰值提取（包内）
├── AudioIcons                // Java2D 矢量图标与封面占位图（包内）
├── AudioTime                 // 时间格式化与位置限制（包内）
├── AudioFileFilter           // 音频文件扩展名判断（包内）
└── EllipsisLabel             // 省略号文本标签（包内）

buddha.swinglet.builder
└── AudioPlayerBuilder
```

`component` 仍然不依赖 `builder`；`builder` 依赖 `component`，符合现有包结构约定。

### 4.2 状态机

```text
EMPTY ──open()──> LOADING ──成功──> READY ──play()──> PLAYING
  │                  │                              │    │
  │                  └──失败──> ERROR              │    ├─pause()──> PAUSED
  │                              │                │    │              │
  │                              └──retry/open()──┘    │              └─play()──> PLAYING
  │                                                   │
  │                                                   ├─stop()──> READY（位置归零）
  │                                                   ├─播放到末尾──> ENDED
  │                                                   └─loop──> PLAYING（位置回到 0）
  │
  └──open()/drag&drop 会取消当前加载，重新进入 LOADING
```

| 当前状态 | 事件 | 新状态 | 副作用 |
| :--- | :--- | :--- | :--- |
| `EMPTY` | `open` | `LOADING` | 异步打开；禁用传输 |
| `LOADING` | 成功 | `READY` | 更新时长；启用 seek/播放 |
| `LOADING` | 失败 | `ERROR` | 显示错误；允许重试 |
| `READY` | `play` | `PLAYING` | 启动引擎；启动 UI timer |
| `PLAYING` | `pause` | `PAUSED` | 暂停引擎；停止 timer |
| `PAUSED` | `play` | `PLAYING` | 从当前位置继续 |
| `PLAYING`/`PAUSED` | `stop` | `READY` | 停止引擎；位置归零 |
| `PLAYING` | 到达末尾 | `ENDED` | 停止 timer；显示重播 |
| `ENDED` | `play` | `PLAYING` | 位置归零后播放 |
| 任意 | `open` 新曲目 | `LOADING` | 关闭旧引擎；取消旧加载 |
| 任意 | `dispose` | — | 停止、关闭引擎、移除监听器 |

### 4.3 播放引擎选型

| 方案 | 优点 | 缺点 | 结论 |
| :--- | :--- | :--- | :--- |
| `javax.sound.sampled.Clip` | API 简单；自带 play/pause/stop/seek/loop | 整个音频解码进内存；长音频/播客内存高；部分格式受限 | **MVP 采用** |
| `SourceDataLine` 流式 | 内存低；适合长音频/网络流；可控缓冲 | 需自己实现读取线程、暂停、seek、结束、音量 | **P1/P2 增加** |
| 第三方播放库 | 功能全 | 依赖重、许可/线程模型不可控 | 不作为默认 |

**推荐**：MVP 用 `ClipAudioEngine`，但先定义 `AudioEngine` 接口，后续可以无痛替换为
`StreamingAudioEngine`。接口不暴露给普通用户，保持 API 简单。

```java
interface AudioEngine extends AutoCloseable {

    /** 阻塞打开，调用方负责放到后台线程。 */
    void open(File file) throws AudioPlayerException;

    void play();
    void pause();
    void stop();
    void seek(Duration position);

    void setVolume(float volume); // 0..1
    void setMuted(boolean muted);
    void setLoop(boolean loop);

    Duration position();
    Duration duration();          // 未知时返回 null
    boolean isPlaying();
    boolean isVolumeSupported();

    @Override
    void close();
}
```

结束检测由 `JAudioPlayer` 的进度 timer 通过 `isPlaying()` + 位置判断，引擎不反向回调 UI。

### 4.4 `ClipAudioEngine` 关键实现点

- **异步打开**：`AudioSystem.getAudioInputStream(file)` + `clip.open(stream)` 放在
  `SwingWorker` 或单线程执行器，绝不阻塞 EDT。
- **格式归一化**：如果目标 `Clip` 不支持源格式，尝试转换为 PCM_SIGNED；
  MP3 需要 classpath 上存在 SPI。
- **时长**：`clip.getMicrosecondLength()`；位置：`clip.getMicrosecondPosition()`。
- **暂停**：`clip.stop()`；恢复 `clip.start()`；位置自然保留。
- **停止**：`clip.stop()` + `setMicrosecondPosition(0)`，状态回 `READY`。
- **seek**：`setMicrosecondPosition(clamp(...))`；播放中 seek 后保持播放。
- **循环**：`clip.loop(Clip.LOOP_CONTINUOUSLY)`；关闭循环后恢复单次播放。
- **音量**：优先 `FloatControl.Type.MASTER_GAIN`，其次 `VOLUME`；不可用时禁用音量控件
  并给出 tooltip，不假装可调。
- **结束检测**：`LineListener` 的 `STOP` 事件 + 位置是否到达末尾 + 是否为主动
  pause/stop 的标志；避免把用户暂停误判为播放结束。
- **关闭**：切换曲目/`dispose` 时 `clip.close()`；防止旧 clip 继续占用音频线。
- **错误**：`UnsupportedAudioFileException`、`LineUnavailableException`、`IOException`
  统一包装成 `AudioPlayerException`，UI 显示可读消息，详情放 tooltip/日志。

### 4.5 线程模型

| 线程 | 职责 |
| :--- | :--- |
| EDT | 所有 Swing 组件创建/更新；按钮/滑块事件；进度 timer 回调 |
| Loader | 打开文件、解码、`clip.open`；通过 `SwingWorker.done()` 回 EDT |
| Engine | `clip.start/stop/seek` 快速调用；不在引擎内部回调 UI |
| Timer | 播放中每 50ms 读取位置，更新 seek/time；暂停/结束停止 |

规则：

- 所有公开方法可从 EDT 调用；内部异步操作必须带 generation token，忽略过期结果。
- 引擎回调（ended/error）统一 `SwingUtilities.invokeLater` 回 EDT 再改模型。
- 进度更新频率 20Hz；避免每个 audio frame 更新 UI。
- 切换曲目时先取消旧加载、关闭旧 clip，再开始新加载。
- 波形提取放在独立后台任务，按 generation token 丢弃过期结果；切歌/关闭时取消。

### 4.6 事件与 EventBus

- `JAudioPlayer` 继承 `JEventPanel`，与 `JImageViewer` 保持一致，挂载时自动注册 EventBus。
- **不自动 post 状态/进度事件**：播放器是高频状态源，进度事件不适合广播。
- **生命周期**：从界面移除（`removeNotify`）不自动停止播放；真正废弃时调用 `dispose()`
  停止引擎、关闭 Clip、移除监听器。这样把播放器移动到别的容器不会中断音频。
- 提供类型化监听器：`onStateChange`、`onProgress`、`onTrackChange`、`onError`。
- 需要跨组件通信时，使用方可以继承/包装播放器并 `post(new AudioTrackChanged(...))`；
  或在应用层监听后转发，避免组件内部强绑定业务事件。
- P1 可提供可选的 `postEvents(boolean)` 和 `AudioPlaybackStateChanged` 事件类。

### 4.7 格式与依赖策略

| 格式 | MVP | 说明 |
| :--- | :--- | :--- |
| WAV | ✅ | Java Sound 原生 |
| AU | ✅ | Java Sound 原生 |
| AIFF | ✅ | Java Sound 原生 |
| MP3 | 可选 | 需要 `mp3spi` + JLayer SPI，LGPL；建议作为可选依赖 |
| OGG/FLAC | P1 | 需要额外 SPI，按需求增加 |
| AAC/M4A | 暂不支持 | Java Sound 无原生解码器，避免承诺 |

**推荐策略**：核心只承诺 Java Sound 原生格式；MP3 作为可选 SPI 依赖文档说明，
不默认打进 `swinglet-core`。如果希望开箱即用 MP3，再评估把 `mp3spi`
作为 `runtimeOnly`（LGPL 许可需在 README 标注）。这是需要你确认的决策之一。

### 4.8 图标与资源

- MVP 用 `AudioIcons` 以 Java2D 绘制矢量图标，绘制时读取组件前景色，亮暗主题和禁用态
  自动跟随，不需要为每套主题准备 PNG。
- 图标尺寸 16/20/24，通过 `UIScale` 缩放；播放/暂停/重试是不同形状，不只换颜色。
- 后续如果需要更复杂的品牌图标，再引入 `FlatSVGIcon` 资源。

---

## 5. API 草案

### 5.1 工厂与 Builder

```java
JAudioPlayer player = Swinglet.audioPlayer()
        .track(AudioTrack.of(file))
        .waveform(true)        // 波形 seek
        .volume(0.8f)          // 0..1
        .loop(false)
        .autoplay(false)
        .accent(new Color(0x25, 0x63, 0xEB)) // 可选
        .onStateChange(state -> status.setText(state.name()))
        .onProgress((position, duration) -> { /* 20Hz，谨慎使用 */ })
        .onError(error -> logger.warning(error.getMessage()))
        .build();
```

也提供：

```java
Swinglet.audioPlayer();          // 空播放器
Swinglet.audioPlayer(file);      // 直接打开文件
Swinglet.audioPlayer(track);     // 带元数据
```

Builder 方法草案：

| 方法 | 说明 |
| :--- | :--- |
| `track(AudioTrack)` / `track(File)` | 初始曲目 |
| `volume(float)` | 0..1，越界抛 `IllegalArgumentException` |
| `muted(boolean)` | 初始静音 |
| `loop(boolean)` | 单曲循环 |
| `autoplay(boolean)` | 加载完成后自动播放 |
| `layout(AudioPlayerLayout)` | `BAR` / `COMPACT` |
| `compact()` / `bar()` | 布局快捷方法 |
| `waveform(boolean)` | 是否显示波形 seek |
| `accent(Color)` | 覆盖 accent，默认跟随 FlatLaf |
| `onStateChange(Consumer<AudioPlayerState>)` | 状态变化 |
| `onTrackChange(Consumer<AudioTrack>)` | 曲目变化 |
| `onProgress(ProgressListener)` | 播放进度，20Hz |
| `onError(Consumer<AudioPlayerException>)` | 打开/播放错误 |
| `customize(Consumer<JAudioPlayer>)` | 继承自 `ComponentBuilder` 的逃生舱 |

### 5.2 运行时 API

```java
public final class JAudioPlayer extends JEventPanel {

    public void open(File file);
    public void open(AudioTrack track);
    public void open(AudioTrack track, boolean autoplay);

    public AudioPlayerLayout getPlayerLayout();
    public void setWaveformVisible(boolean visible);
    public boolean isWaveformVisible();
    public boolean isWaveformReady();

    public void play();
    public void pause();
    public void togglePlayPause();
    public void stop();

    public void seek(Duration position);
    public void skip(Duration delta);

    public void setVolume(float volume);   // 0..1
    public float getVolume();
    public void setMuted(boolean muted);
    public boolean isMuted();

    public void setLoop(boolean loop);
    public boolean isLoop();

    public AudioPlayerState getState();
    public AudioTrack getTrack();
    public Duration getPosition();
    public Duration getDuration();

    public void addStateListener(Consumer<AudioPlayerState> listener);
    public void removeStateListener(Consumer<AudioPlayerState> listener);
    public void addProgressListener(ProgressListener listener);
    public void removeProgressListener(ProgressListener listener);
    public void addErrorListener(Consumer<AudioPlayerException> listener);
    public void removeErrorListener(Consumer<AudioPlayerException> listener);
    public void addTrackListener(Consumer<AudioTrack> listener);
    public void removeTrackListener(Consumer<AudioTrack> listener);

    public void setAccent(Color color);
    public Color getAccent();

    // dispose() 由 JEventPanel 提供，会关闭引擎并释放资源
}
```

`ProgressListener` 用函数式接口而不是 `BiConsumer`，方便以后扩展：

```java
@FunctionalInterface
public interface ProgressListener {
    /** 在 EDT 回调，20Hz；实现应保持轻量，不要做重计算。 */
    void progressChanged(Duration position, Duration duration);
}
```

### 5.3 数据模型

```java
public record AudioTrack(
        URI source,
        String title,
        String artist,
        String album,
        Image artwork) {

    public static AudioTrack of(File file);
}
```

- `source` 支持 `file:` URI；网络 URI 在 P1 再开放。
- 标题/艺术家为 `null` 时从文件名回退；封面为 `null` 时显示占位图。
- 时长由引擎在打开后填充，不要求调用方提供。
- MVP 不读取 ID3/FLAC 标签；需要真实元数据时由调用方构造 `AudioTrack` 传入。

### 5.4 使用示例

```java
JAudioPlayer player = Swinglet.audioPlayer()
        .track(AudioTrack.of(new File("music/midnight-city.wav")))
        .autoplay(true)
        .build();

JPanel bottomBar = Swinglet.panel("fillx, insets 0", "[grow,fill]", "[]")
        .add(player, "growx")
        .build();
```

---

## 6. 测试与验收

### 6.1 单元测试

- Builder 属性：volume、loop、autoplay、accent、初始 track。
- 状态机：EMPTY → LOADING → READY → PLAYING → PAUSED → ENDED/ERROR 的转换。
- seek 边界：负值、超过时长、未知时长。
- 时间格式化：`0:00`、`9:05`、`59:59`、`1:00:00`、`--:--`。
- 音量：0/0.5/1、静音恢复、越界校验。
- 紧凑布局：`compact()` 的布局枚举、首选高度。
- 波形：生成的 WAV 提取峰值、归一化、长短静音段。
- 键盘动作：Space/M、seek 的箭头/Page/Home/End、volume 的上下键。
- 可访问性：按钮名称、seek 的 accessible description、焦点顺序。
- 引擎：用生成的 WAV（正弦波）测试 open/duration/seek/close；
  CI 无声卡时用 `Assumptions.assumeTrue` 跳过真实输出测试。
- UI 测试使用 `FakeAudioEngine` 注入，不依赖声卡，保证 headless 可跑。

### 6.2 无头截图/视觉

- `AudioPlayerSnapshot`：
  - BAR：EMPTY、READY、PLAYING、PAUSED、ERROR 五种状态；
  - COMPACT：READY、PLAYING；
  - FlatLightLaf / FlatDarkLaf 各一组；
  - 空封面、长标题（验证省略号）、超长时长（`1:02:03`）。
- 视觉验收：对比度、焦点环、seek thumb、按钮层级、与 FlatLaf 其他控件的一致性。

### 6.3 手工验收

- 真实窗口播放 WAV/AU/AIFF；如有 MP3 SPI，再测 MP3。
- 拖动 seek 时画面顺滑、无爆音；暂停/恢复位置正确；循环正确。
- 切换文件时旧音频立即停止；快速连续打开不出现两个声音。
- 键盘全流程可操作；读屏能读出按钮名称和进度。
- 亮/暗主题切换后颜色正常。
- 最小窗口宽度下布局不重叠、不截断关键控件。

### 6.4 验收标准（MVP）

- [ ] `Swinglet.audioPlayer()` 返回可用的 `JAudioPlayer`。
- [ ] 本地 WAV/AU/AIFF 可打开、播放、暂停、停止、seek、循环。
- [ ] 音量/静音可用；无音量控制时明确禁用。
- [ ] BAR / COMPACT 布局在亮暗主题下正常。
- [ ] 加载/错误/空状态有明确反馈，不阻塞 EDT。
- [ ] 键盘与读屏基础可用。
- [ ] 单元测试 + 无头截图通过；demo 可运行。
- [ ] 无新增必选 LGPL 依赖（MP3 作为可选）。

---

## 7. 里程碑

| 阶段 | 内容 | 验收 |
| :--- | :--- | :--- |
| **P0 基础设施 ✅** | `AudioTrack`、`AudioPlayerState`、`AudioEngine`、`ClipAudioEngine`、时间格式化 | WAV 可 open/play/pause/seek；测试通过 |
| **P0 组件与 UI ✅** | `JAudioPlayer` BAR 布局、传输控件、seek、时间、音量、封面/标题、空/错误状态 | demo 可播放；无头截图 |
| **P0 Builder/集成 ✅** | `AudioPlayerBuilder`、`Swinglet.audioPlayer()`、拖放、监听器、键盘/可访问性 | 工厂与 Builder 测试；验收清单 |
| **P1 体验增强** | 自动折叠、加载 spinner、时间气泡、溢出菜单、播放列表/下一首 | 视觉与交互验收 |
| **P1 已完成** | COMPACT 布局、波形 seek | 已落地 |
| **P1 格式** | 可选 MP3 SPI、OGG/FLAC 评估、元数据/封面读取 | 格式矩阵文档 + demo |
| **P2 进阶** | `SourceDataLine` 流式引擎、网络流、倍速、淡入淡出、频谱、输出设备选择 | 长音频/流媒体测试 |

P0 已包含 BAR 与紧凑条、波形 seek。后续按反馈继续做播放列表、自动折叠和流式引擎。

---

## 8. 风险与开放问题

### 8.1 风险

| 风险 | 影响 | 缓解 |
| :--- | :--- | :--- |
| `Clip` 全量解码到内存 | 长音频/播客内存高 | MVP 限制说明；P1 引入流式引擎 |
| 运行环境没有可用音频线 | 播放失败 | 捕获 `LineUnavailableException`，显示错误，不崩溃 |
| 无头 CI 无法验证真实声音 | 测试不可靠 | 引擎接口 + FakeEngine；真实播放只在手工/带声卡环境验证 |
| MP3 许可/依赖 | 分发合规 | 不默认打包；文档说明可选 SPI + LGPL |
| 不同 LAF/主题 | 颜色/尺寸不一致 | 全部取 UIManager + UIScale；亮暗截图 |
| 长标题/窄宽度 | 布局溢出 | 省略号 + 最小宽度断言 + 响应式规则 |
| 快速切换/连续点击 | 双声、竞态 | generation token；先 close 旧引擎；禁用加载中的冲突操作 |
| Seek 频繁触发 | 爆音/卡顿 | 拖动只预览，释放时 seek；节流 |

### 8.2 已确认决策（2026-12-12）

1. **格式范围**：核心格式 WAV/AU/AIFF；MP3 作为可选 SPI，不默认打进核心。
2. **MVP 布局**：BAR + COMPACT 均已落地；自动折叠放 P1。
3. **播放列表**：MVP 单曲；列表/上一首/下一首放 P1。
4. **引擎**：`Clip` + `AudioEngine` 接口；长音频需求明确后再上流式。
5. **EventBus**：继承 `JEventPanel`，不自动广播进度；跨组件事件由应用层转发。
6. **打开入口**：只提供 `open(File)` + 拖放；demo 自己加打开按钮。

---

## 9. 结论

P0 已按 **单曲 + Clip 引擎 + BAR/COMPACT + 波形 seek + 完整状态机 + 键盘/可访问性** 落地。
播放列表、自动折叠和流式引擎留给后续阶段。

## 10. 实现记录（P0）

### 已落地

- `JAudioPlayer`：BAR/COMPACT 布局、播放/暂停/停止/循环、seek、时间、音量/静音、拖放、
  波形 seek、空/加载/就绪/播放/暂停/结束/错误状态。
- `AudioPlayerBuilder` + `Swinglet.audioPlayer()`（空、File、AudioTrack 三种入口）。
- `AudioEngine` / `ClipAudioEngine`：异步打开、时长/位置、seek、循环、音量控制。
- 键盘：Space 播放/暂停、M 静音；seek 支持方向键/Page/Home/End。
- 可访问性：按钮名称、seek 的 accessible description、44/32px 目标尺寸。
- 主题：颜色取 `UIManager`，主色可覆盖；图标为 Java2D 矢量绘制，跟随前景色。
- demo + 无头截图。

### 文件

- `component/AudioTrack.java`、`AudioPlayerState.java`、`AudioPlayerException.java`、
  `ProgressListener.java`
- `component/AudioEngine.java`、`ClipAudioEngine.java`
- `component/AudioSeekSlider.java`、`AudioWaveform.java`、`AudioPlayerLayout.java`、
  `AudioIcons.java`、`AudioTime.java`、`AudioFileFilter.java`、`EllipsisLabel.java`
- `component/JAudioPlayer.java`
- `component/AudioSeekSlider.java`、`component/SolidBackgroundSliderUI.java`（包内）
- `builder/AudioPlayerBuilder.java`
- `swinglet-demo/.../AudioPlayerDemo.java`、`AudioPlayerSnapshot.java`、`AudioDemoAudio.java`

### 验证

- 新增 16 个音频相关用例（Builder、时间、状态机、假引擎、Clip 引擎、波形、紧凑布局）。
- 新增 `AudioSeekSliderTest`：逐像素比对拖动后的画面与干净重绘（必须完全一致），
  并校验指示器宽度 ≤ 6px 且不越出波形带。
- 当前总计 **117 个测试全部通过**；`clean build` 通过。
- demo：`./gradlew :swinglet-demo:audioPlayer`
- 截图：`./gradlew :swinglet-demo:audioPlayerSnapshot` → `build/audioplayer.png`

### P0 已知限制

- 只有 BAR/COMPACT 两种显式布局；卡片布局、自动折叠未实现。
- `Clip` 会把音频解码进内存，超长播客/有声书请等待 P1 的流式引擎。
- 没有播放列表/上一首/下一首、频谱、倍速、网络流、ID3 标签解析。
- MP3 需要调用方自行加入 SPI 依赖。
- 真实声音输出依赖运行环境的音频线；CI 只能验证打开/seek/状态机。
