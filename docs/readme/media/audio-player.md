# 音频播放器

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

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.layout(AudioPlayerLayout)` / `.bar()` / `.compact()` | 布局（BAR / COMPACT） |
| `.track(AudioTrack)` | 直接指定音频 |
| `.waveform(boolean)` | 是否显示波形 seek |
| `.volume(float)` | 音量（0–1） |
| `.muted(boolean)` | 静音 |
| `.loop(boolean)` | 循环播放 |
| `.autoplay(boolean)` | 加载完成后自动播放 |
| `.onStateChange(...)` / `.onProgress(...)` / `.onError(...)` / `.onTrackChange(...)` | 各类监听器 |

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

## 截图

![音频播放器](../../images/audioplayer.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:audioPlayer

# 无头生成截图
./gradlew :swinglet-demo:audioPlayerSnapshot
```

---

[← 返回组件索引](../README.md)
