package buddha.swingnext.builder;

import buddha.swingnext.component.AudioPlayerException;
import buddha.swingnext.component.AudioPlayerLayout;
import buddha.swingnext.component.AudioPlayerState;
import buddha.swingnext.component.AudioTrack;
import buddha.swingnext.component.JAudioPlayer;
import buddha.swingnext.component.ProgressListener;

import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link JAudioPlayer} 的链式 Builder。
 *
 * <p>通常通过 {@code SwingNext.audioPlayer(...)} 创建：</p>
 * <pre>{@code
 * JAudioPlayer player = SwingNext.audioPlayer(file)
 *         .volume(0.8f)
 *         .loop(true)
 *         .autoplay(true)
 *         .build();
 * }</pre>
 */
public final class AudioPlayerBuilder extends ComponentBuilder<JAudioPlayer, AudioPlayerBuilder> {

    private AudioTrack track;
    private float volume = 0.8f;
    private boolean muted;
    private boolean loop;
    private boolean autoplay;
    private boolean waveform;
    private AudioPlayerLayout layout = AudioPlayerLayout.BAR;
    private Color accent;
    private final List<Consumer<AudioPlayerState>> stateHandlers = new ArrayList<>();
    private final List<Consumer<AudioTrack>> trackHandlers = new ArrayList<>();
    private final List<ProgressListener> progressHandlers = new ArrayList<>();
    private final List<Consumer<AudioPlayerException>> errorHandlers = new ArrayList<>();

    /**
     * 通常通过 {@code SwingNext.audioPlayer()} 创建。
     */
    public AudioPlayerBuilder() {
    }

    /**
     * 设置初始曲目。
     *
     * @param track 曲目
     * @return {@code this}
     */
    public AudioPlayerBuilder track(AudioTrack track) {
        this.track = Objects.requireNonNull(track, "track");
        return this;
    }

    /**
     * 设置初始曲目。
     *
     * @param file 音频文件
     * @return {@code this}
     */
    public AudioPlayerBuilder track(File file) {
        Objects.requireNonNull(file, "file");
        return track(AudioTrack.of(file));
    }

    /**
     * 设置初始音量。
     *
     * @param volume 0..1
     * @return {@code this}
     */
    public AudioPlayerBuilder volume(float volume) {
        if (!Float.isFinite(volume) || volume < 0f || volume > 1f) {
            throw new IllegalArgumentException("volume must be between 0 and 1");
        }
        this.volume = volume;
        return this;
    }

    /**
     * 设置布局。
     *
     * @param layout 布局
     * @return {@code this}
     */
    public AudioPlayerBuilder layout(AudioPlayerLayout layout) {
        this.layout = Objects.requireNonNull(layout, "layout");
        return this;
    }

    /**
     * 使用完整横向播放条布局。
     *
     * @return {@code this}
     */
    public AudioPlayerBuilder bar() {
        return layout(AudioPlayerLayout.BAR);
    }

    /**
     * 使用紧凑布局。
     *
     * @return {@code this}
     */
    public AudioPlayerBuilder compact() {
        return layout(AudioPlayerLayout.COMPACT);
    }

    /**
     * 是否显示波形进度。
     *
     * @param waveform 是否显示
     * @return {@code this}
     */
    public AudioPlayerBuilder waveform(boolean waveform) {
        this.waveform = waveform;
        return this;
    }

    /**
     * 设置初始静音状态。
     *
     * @param muted 是否静音
     * @return {@code this}
     */
    public AudioPlayerBuilder muted(boolean muted) {
        this.muted = muted;
        return this;
    }

    /**
     * 设置单曲循环。
     *
     * @param loop 是否循环
     * @return {@code this}
     */
    public AudioPlayerBuilder loop(boolean loop) {
        this.loop = loop;
        return this;
    }

    /**
     * 加载完成后是否自动播放。
     *
     * @param autoplay 是否自动播放
     * @return {@code this}
     */
    public AudioPlayerBuilder autoplay(boolean autoplay) {
        this.autoplay = autoplay;
        return this;
    }

    /**
     * 覆盖播放按钮的主色。
     *
     * @param accent 主色；{@code null} 表示使用默认值
     * @return {@code this}
     */
    public AudioPlayerBuilder accent(Color accent) {
        this.accent = accent;
        return this;
    }

    /**
     * 监听状态变化。
     *
     * @param handler 状态处理逻辑
     * @return {@code this}
     */
    public AudioPlayerBuilder onStateChange(Consumer<AudioPlayerState> handler) {
        stateHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    /**
     * 监听曲目变化。
     *
     * @param handler 曲目处理逻辑
     * @return {@code this}
     */
    public AudioPlayerBuilder onTrackChange(Consumer<AudioTrack> handler) {
        trackHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    /**
     * 监听播放进度（约 20Hz，EDT）。
     *
     * @param handler 进度处理逻辑
     * @return {@code this}
     */
    public AudioPlayerBuilder onProgress(ProgressListener handler) {
        progressHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    /**
     * 监听打开/播放错误。
     *
     * @param handler 错误处理逻辑
     * @return {@code this}
     */
    public AudioPlayerBuilder onError(Consumer<AudioPlayerException> handler) {
        errorHandlers.add(Objects.requireNonNull(handler, "handler"));
        return this;
    }

    @Override
    protected JAudioPlayer create() {
        return new JAudioPlayer(layout);
    }

    @Override
    protected void apply(JAudioPlayer player) {
        super.apply(player);
        player.setVolume(volume);
        player.setMuted(muted);
        player.setLoop(loop);
        player.setWaveformVisible(waveform);
        if (accent != null) {
            player.setAccent(accent);
        }
        stateHandlers.forEach(player::addStateListener);
        trackHandlers.forEach(player::addTrackListener);
        progressHandlers.forEach(player::addProgressListener);
        errorHandlers.forEach(player::addErrorListener);
        if (track != null) {
            player.open(track, autoplay);
        }
    }
}
