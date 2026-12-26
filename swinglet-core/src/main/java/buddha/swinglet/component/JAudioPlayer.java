package buddha.swinglet.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Icon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 自研音频播放器。
 *
 * <p>现代横向播放条：封面/标题/艺术家、播放/暂停、停止、循环、进度 seek、时间、音量和
 * 静音；支持拖放本地音频文件。通常通过 {@code Swinglet.audioPlayer()} 创建。</p>
 *
 * <p>MVP 使用 {@link javax.sound.sampled.Clip} 播放本地音频，支持 Java Sound 原生格式
 * （WAV/AU/AIFF）；MP3 需要额外安装 SPI。打开文件在后台线程执行，不会阻塞 EDT。</p>
 *
 * <p>组件从界面移除时不会自动停止播放；真正废弃时调用 {@link #dispose()}。该方法由
 * {@link JEventPanel} 提供，会关闭播放引擎并释放资源。</p>
 */
public final class JAudioPlayer extends JEventPanel {

    private static final int PROGRESS_INTERVAL = 50;
    private static final Duration END_THRESHOLD = Duration.ofMillis(100);
    private static final Color DEFAULT_ACCENT = new Color(0x2563EB);

    private final AudioPlayerLayout layout;
    private final int artworkSize;
    private final int primaryButtonSize;
    private final AudioEngineFactory engineFactory;
    private AudioEngine engine;
    private SwingWorker<Duration, Void> loader;
    private int loadGeneration;
    private final Timer progressTimer;

    private AudioPlayerState state = AudioPlayerState.EMPTY;
    private AudioTrack track;
    private Duration duration;
    private Duration position = Duration.ZERO;
    private float volume = 0.8f;
    private boolean muted;
    private boolean loop;
    private boolean volumeSupported = true;
    private String errorMessage;
    private Color accent = DEFAULT_ACCENT;

    private final JLabel artworkLabel;
    private final EllipsisLabel titleLabel;
    private final EllipsisLabel artistLabel;
    private final JButton playPauseButton;
    private final JButton stopButton;
    private final JToggleButton loopButton;
    private final JButton muteButton;
    private final JSlider volumeSlider;
    private final AudioSeekSlider seekSlider;
    private final JLabel positionLabel;
    private final JLabel durationLabel;
    private final JLabel compactTimeLabel;

    private boolean updatingVolume;
    private int playingTicks;
    private boolean waveformVisible;
    private double[] waveformData;
    private SwingWorker<double[], Void> waveformLoader;
    private int waveformGeneration;
    private final Color mutedForeground;
    private final Color errorForeground;

    private final List<Consumer<AudioPlayerState>> stateListeners = new CopyOnWriteArrayList<>();
    private final List<ProgressListener> progressListeners = new CopyOnWriteArrayList<>();
    private final List<Consumer<AudioPlayerException>> errorListeners = new CopyOnWriteArrayList<>();
    private final List<Consumer<AudioTrack>> trackListeners = new CopyOnWriteArrayList<>();

    /**
     * 创建一个空播放器。
     */
    public JAudioPlayer() {
        this(AudioPlayerLayout.BAR, ClipAudioEngine::new);
    }

    /**
     * 创建指定布局的播放器。
     *
     * @param layout 布局
     */
    public JAudioPlayer(AudioPlayerLayout layout) {
        this(layout, ClipAudioEngine::new);
    }

    /**
     * 包内构造函数：允许测试注入假引擎。
     *
     * @param engineFactory 引擎工厂
     */
    JAudioPlayer(AudioEngineFactory engineFactory) {
        this(AudioPlayerLayout.BAR, engineFactory);
    }

    JAudioPlayer(AudioPlayerLayout layout, AudioEngineFactory engineFactory) {
        super(new BorderLayout(0, UIScale.scale(
                layout == AudioPlayerLayout.COMPACT ? 2 : 8)));
        this.layout = Objects.requireNonNull(layout, "layout");
        this.engineFactory = Objects.requireNonNull(engineFactory, "engineFactory");
        this.mutedForeground = UIManager.getColor("Label.disabledForeground");
        this.errorForeground = UIManager.getColor("Component.error.focusedBorderColor");
        this.artworkSize = UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 28 : 44);
        this.primaryButtonSize = UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 32 : 44);

        setFocusable(true);
        setBorder(new EmptyBorder(
                UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 6 : 10),
                UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 10 : 16),
                UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 6 : 10),
                UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 10 : 16)));
        getAccessibleContext().setAccessibleName("音频播放器");

        artworkLabel = new JLabel(AudioIcons.artworkPlaceholder(artworkSize, UIScale.scale(6)));
        artworkLabel.setPreferredSize(new Dimension(artworkSize, artworkSize));
        artworkLabel.setMinimumSize(new Dimension(artworkSize, artworkSize));

        titleLabel = new EllipsisLabel("");
        titleLabel.setFont(boldFont(UIManager.getFont("Label.font"),
                layout == AudioPlayerLayout.COMPACT ? 0f : 1f));
        artistLabel = new EllipsisLabel("");
        artistLabel.setFont(smallFont(UIManager.getFont("Label.font")));
        artistLabel.setForeground(mutedForeground);

        playPauseButton = createPlayPauseButton();
        stopButton = createSecondaryButton("停止", AudioIcons.stop(UIScale.scale(16)));
        stopButton.addActionListener(event -> stop());
        loopButton = createLoopButton();
        muteButton = createSecondaryButton("静音", AudioIcons.volume(UIScale.scale(16)));
        muteButton.addActionListener(event -> setMuted(!muted));
        volumeSlider = createVolumeSlider();
        seekSlider = new AudioSeekSlider(this::seek);

        positionLabel = timeLabel();
        durationLabel = timeLabel();
        durationLabel.setHorizontalAlignment(JLabel.RIGHT);
        durationLabel.setText("--:--");
        compactTimeLabel = timeLabel();
        compactTimeLabel.setHorizontalAlignment(JLabel.RIGHT);

        if (layout == AudioPlayerLayout.COMPACT) {
            add(createCompactContent(), BorderLayout.CENTER);
        } else {
            add(createTopRow(), BorderLayout.NORTH);
            add(createSeekRow(), BorderLayout.CENTER);
        }

        progressTimer = new Timer(PROGRESS_INTERVAL, event -> onProgressTick());
        progressTimer.setCoalesce(true);

        installKeyboardActions();
        installDropSupport();
        applyAccent(accent);
        setVolume(volume);
        setMuted(false);
        setLoop(false);
        updateTrackInfo();
        updateStateUi();
        updateProgressUi();

        if (layout == AudioPlayerLayout.COMPACT) {
            setPreferredSize(new Dimension(UIScale.scale(380), UIScale.scale(64)));
            setMinimumSize(new Dimension(UIScale.scale(300), UIScale.scale(60)));
        } else {
            setPreferredSize(new Dimension(UIScale.scale(720), UIScale.scale(96)));
            setMinimumSize(new Dimension(UIScale.scale(520), UIScale.scale(88)));
        }
    }

    // ------------------------------------------------------------------
    // 公开 API
    // ------------------------------------------------------------------

    /**
     * 打开本地音频文件。
     *
     * @param file 音频文件
     */
    public void open(File file) {
        if (file == null) {
            return;
        }
        open(AudioTrack.of(file), false);
    }

    /**
     * 打开曲目。打开是异步的，不阻塞 EDT。
     *
     * @param track 曲目
     */
    public void open(AudioTrack track) {
        open(track, false);
    }

    /**
     * 打开曲目，并指定加载完成后是否自动播放。
     *
     * @param track    曲目
     * @param autoplay 是否自动播放
     */
    public void open(AudioTrack track, boolean autoplay) {
        cancelLoad();
        closeEngine();
        progressTimer.stop();

        cancelWaveform();
        waveformData = null;
        seekSlider.setWaveform(null);
        this.track = track;
        this.duration = null;
        this.position = Duration.ZERO;
        this.errorMessage = null;
        updateTrackInfo();
        notifyTrackChanged(track);

        if (track == null) {
            setState(AudioPlayerState.EMPTY);
            updateProgressUi();
            return;
        }

        File file = track.fileOrNull();
        if (file == null || !file.isFile()) {
            fail("文件不存在：" + track.source());
            return;
        }
        if (!AudioFileFilter.isAudio(file)) {
            fail("不支持的音频格式：" + file.getName());
            return;
        }

        setState(AudioPlayerState.LOADING);
        updateProgressUi();

        int generation = ++loadGeneration;
        AudioEngine newEngine = engineFactory.create();
        SwingWorker<Duration, Void> worker = new SwingWorker<>() {
            @Override
            protected Duration doInBackground() {
                newEngine.open(file);
                return newEngine.duration();
            }

            @Override
            protected void done() {
                if (generation != loadGeneration) {
                    newEngine.close();
                    return;
                }
                try {
                    duration = get();
                    engine = newEngine;
                    volumeSupported = engine.isVolumeSupported();
                    engine.setVolume(volume);
                    engine.setMuted(muted);
                    engine.setLoop(loop);
                    setState(AudioPlayerState.READY);
                    updateProgressUi();
                    updateStateUi();
                    if (waveformVisible) {
                        startWaveformLoad();
                    }
                    if (autoplay) {
                        play();
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    newEngine.close();
                    fail("加载被中断");
                } catch (Exception ex) {
                    newEngine.close();
                    handleLoadFailure(ex);
                }
            }
        };
        loader = worker;
        worker.execute();
    }

    /**
     * 播放；从 {@code ENDED} 状态会从头开始。
     */
    public void play() {
        if (state == AudioPlayerState.ERROR) {
            if (track != null) {
                open(track, false);
            }
            return;
        }
        if (engine == null) {
            return;
        }
        if (state == AudioPlayerState.ENDED) {
            engine.seek(Duration.ZERO);
            position = Duration.ZERO;
        }
        if (state == AudioPlayerState.READY || state == AudioPlayerState.PAUSED
                || state == AudioPlayerState.ENDED) {
            engine.play();
            playingTicks = 0;
            setState(AudioPlayerState.PLAYING);
            progressTimer.start();
            updateProgressUi();
            updateStateUi();
        }
    }

    /**
     * 暂停。
     */
    public void pause() {
        if (state != AudioPlayerState.PLAYING) {
            return;
        }
        engine.pause();
        playingTicks = 0;
        position = engine.position();
        setState(AudioPlayerState.PAUSED);
        progressTimer.stop();
        updateProgressUi();
        updateStateUi();
    }

    /**
     * 播放/暂停切换。
     */
    public void togglePlayPause() {
        if (state == AudioPlayerState.PLAYING) {
            pause();
        } else {
            play();
        }
    }

    /**
     * 停止并回到开头。
     */
    public void stop() {
        if (engine == null) {
            return;
        }
        engine.stop();
        playingTicks = 0;
        position = Duration.ZERO;
        progressTimer.stop();
        setState(AudioPlayerState.READY);
        updateProgressUi();
        updateStateUi();
    }

    /**
     * 跳转到指定位置。
     *
     * @param position 位置
     */
    public void seek(Duration position) {
        if (engine == null) {
            return;
        }
        Duration clamped = AudioTime.clamp(position, duration);
        engine.seek(clamped);
        this.position = clamped;
        if (state == AudioPlayerState.ENDED && (duration == null
                || clamped.compareTo(duration) < 0)) {
            setState(AudioPlayerState.READY);
        }
        updateProgressUi();
        updateStateUi();
        notifyProgress();
    }

    /**
     * 相对当前位置跳转。
     *
     * @param delta 偏移，可为负
     */
    public void skip(Duration delta) {
        if (delta != null) {
            seek(position.plus(delta));
        }
    }

    /**
     * 设置音量。
     *
     * @param volume 0..1
     */
    public void setVolume(float volume) {
        if (!Float.isFinite(volume) || volume < 0f || volume > 1f) {
            throw new IllegalArgumentException("volume must be between 0 and 1");
        }
        this.volume = volume;
        if (engine != null) {
            engine.setVolume(volume);
        }
        updatingVolume = true;
        try {
            volumeSlider.setValue(Math.round(volume * 100f));
        } finally {
            updatingVolume = false;
        }
    }

    public float getVolume() {
        return volume;
    }

    /**
     * 设置静音。
     *
     * @param muted 是否静音
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
        if (engine != null) {
            engine.setMuted(muted);
        }
        muteButton.setIcon(AudioIcons.mute(UIScale.scale(16)));
        if (!muted) {
            muteButton.setIcon(AudioIcons.volume(UIScale.scale(16)));
        }
        muteButton.setToolTipText(muted ? "取消静音 (M)" : "静音 (M)");
        muteButton.getAccessibleContext().setAccessibleName(muted ? "取消静音" : "静音");
    }

    public boolean isMuted() {
        return muted;
    }

    /**
     * 设置单曲循环。
     *
     * @param loop 是否循环
     */
    public void setLoop(boolean loop) {
        this.loop = loop;
        if (engine != null) {
            engine.setLoop(loop);
        }
        loopButton.setSelected(loop);
        updateLoopButtonColor();
    }

    public boolean isLoop() {
        return loop;
    }

    public AudioPlayerState getState() {
        return state;
    }

    /**
     * 当前布局。
     *
     * @return 布局
     */
    public AudioPlayerLayout getPlayerLayout() {
        return layout;
    }

    /**
     * 是否显示波形进度（默认关闭）。
     *
     * @param visible 是否显示
     */
    public void setWaveformVisible(boolean visible) {
        if (waveformVisible == visible) {
            return;
        }
        waveformVisible = visible;
        if (!visible) {
            cancelWaveform();
            waveformData = null;
            seekSlider.setWaveform(null);
            return;
        }
        if (isPlayableState() && track != null && waveformData == null) {
            startWaveformLoad();
        }
    }

    public boolean isWaveformVisible() {
        return waveformVisible;
    }

    /**
     * 波形是否已经提取完成。
     *
     * @return 是否可用
     */
    public boolean isWaveformReady() {
        return waveformData != null;
    }

    public AudioTrack getTrack() {
        return track;
    }

    public Duration getPosition() {
        return position;
    }

    /**
     * 总时长；未知时为 {@code null}。
     *
     * @return 总时长
     */
    public Duration getDuration() {
        return duration;
    }

    public void addStateListener(Consumer<AudioPlayerState> listener) {
        stateListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeStateListener(Consumer<AudioPlayerState> listener) {
        stateListeners.remove(listener);
    }

    public void addProgressListener(ProgressListener listener) {
        progressListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeProgressListener(ProgressListener listener) {
        progressListeners.remove(listener);
    }

    public void addErrorListener(Consumer<AudioPlayerException> listener) {
        errorListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeErrorListener(Consumer<AudioPlayerException> listener) {
        errorListeners.remove(listener);
    }

    public void addTrackListener(Consumer<AudioTrack> listener) {
        trackListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeTrackListener(Consumer<AudioTrack> listener) {
        trackListeners.remove(listener);
    }

    /**
     * 设置主色。
     *
     * @param accent 主色；{@code null} 表示恢复默认
     */
    public void setAccent(Color accent) {
        this.accent = accent != null ? accent : DEFAULT_ACCENT;
        applyAccent(this.accent);
    }

    public Color getAccent() {
        return accent;
    }

    // ------------------------------------------------------------------
    // 生命周期
    // ------------------------------------------------------------------

    @Override
    protected void onDispose() {
        cancelLoad();
        cancelWaveform();
        closeEngine();
        progressTimer.stop();
        stateListeners.clear();
        progressListeners.clear();
        errorListeners.clear();
        trackListeners.clear();
    }

    // ------------------------------------------------------------------
    // UI 构建
    // ------------------------------------------------------------------

    private JPanel createTopRow() {
        JPanel top = new JPanel(new MigLayout(
                "insets 0, fillx, gap 12", "[grow,fill][center][grow,fill]", "[]"));
        top.setOpaque(false);
        top.add(createMetadataPanel(), "growx");
        top.add(createTransportPanel(), "alignx center");
        top.add(createVolumePanel(), "growx, alignx right");
        return top;
    }

    private JPanel createMetadataPanel() {
        JPanel metadata = new JPanel(new BorderLayout(UIScale.scale(10), 0));
        metadata.setOpaque(false);
        metadata.add(artworkLabel, BorderLayout.WEST);
        metadata.add(createTextPanel(), BorderLayout.CENTER);
        return metadata;
    }

    private JPanel createTextPanel() {
        JPanel text = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, hidemode 3", "[grow,fill]", "[]2[]"));
        text.setOpaque(false);
        text.add(titleLabel, "growx");
        text.add(artistLabel, "growx");
        return text;
    }

    private JPanel createCompactContent() {
        JPanel content = new JPanel(new BorderLayout(0, UIScale.scale(2)));
        content.setOpaque(false);

        JPanel top = new JPanel(new MigLayout(
                "insets 0, fillx, gap 6", "[][grow,fill][][][]", "[]"));
        top.setOpaque(false);
        top.add(artworkLabel, "w " + artworkSize + "!, h " + artworkSize + "!");
        top.add(createTextPanel(), "growx");
        top.add(compactTimeLabel, "w " + UIScale.scale(82) + "!");
        top.add(playPauseButton, "w " + primaryButtonSize + "!, h " + primaryButtonSize + "!");
        top.add(muteButton, "w " + UIScale.scale(28) + "!, h " + UIScale.scale(28) + "!");

        JPanel seekRow = new JPanel(new MigLayout("insets 0, fillx", "[grow,fill]", "[]"));
        seekRow.setOpaque(false);
        seekRow.add(seekSlider, "growx, h " + UIScale.scale(18) + "!");

        content.add(top, BorderLayout.NORTH);
        content.add(seekRow, BorderLayout.CENTER);
        return content;
    }

    private JPanel createTransportPanel() {
        JPanel transport = new JPanel(new MigLayout(
                "insets 0, gap 6, alignx center", "[center][center][center]", "[]"));
        transport.setOpaque(false);
        transport.add(stopButton, "w " + UIScale.scale(32) + "!, h " + UIScale.scale(32) + "!");
        transport.add(loopButton, "w " + UIScale.scale(32) + "!, h " + UIScale.scale(32) + "!");
        transport.add(playPauseButton,
                "w " + primaryButtonSize + "!, h " + primaryButtonSize + "!");
        return transport;
    }

    private JPanel createVolumePanel() {
        JPanel volumePanel = new JPanel(new MigLayout("insets 0, gap 4", "[]4[]", "[]"));
        volumePanel.setOpaque(false);
        volumePanel.add(muteButton, "w " + UIScale.scale(32) + "!, h " + UIScale.scale(32) + "!");
        volumePanel.add(volumeSlider, "w " + UIScale.scale(76) + "!, h " + UIScale.scale(24) + "!");
        return volumePanel;
    }

    private JPanel createSeekRow() {
        JPanel seekRow = new JPanel(new MigLayout(
                "insets 0, fillx, gap 6", "[]6[grow,fill]6[]", "[]"));
        seekRow.setOpaque(false);
        seekRow.add(positionLabel, "w " + UIScale.scale(56) + "!");
        seekRow.add(seekSlider, "growx, h " + UIScale.scale(24) + "!");
        seekRow.add(durationLabel, "w " + UIScale.scale(56) + "!");
        return seekRow;
    }

    private JButton createPlayPauseButton() {
        int iconSize = UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 18 : 20);
        JButton button = new JButton(AudioIcons.play(iconSize));
        button.setFocusable(true);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(primaryButtonSize, primaryButtonSize));
        button.setToolTipText("播放 (Space)");
        button.getAccessibleContext().setAccessibleName("播放");
        button.addActionListener(event -> {
            if (state == AudioPlayerState.ERROR) {
                play();
            } else {
                togglePlayPause();
            }
        });
        return button;
    }

    private JButton createSecondaryButton(String tooltip, Icon icon) {
        JButton button = new JButton(icon);
        button.setFocusable(true);
        button.setPreferredSize(new Dimension(UIScale.scale(32), UIScale.scale(32)));
        button.putClientProperty(
                FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        button.setToolTipText(tooltip);
        button.getAccessibleContext().setAccessibleName(tooltip);
        return button;
    }

    private JToggleButton createLoopButton() {
        JToggleButton button = new JToggleButton(AudioIcons.repeat(UIScale.scale(16)));
        button.setFocusable(true);
        button.setPreferredSize(new Dimension(UIScale.scale(32), UIScale.scale(32)));
        button.putClientProperty(
                FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        button.setToolTipText("循环播放");
        button.getAccessibleContext().setAccessibleName("循环播放");
        button.addActionListener(event -> setLoop(button.isSelected()));
        return button;
    }

    private JSlider createVolumeSlider() {
        JSlider slider = new JSlider(0, 100, Math.round(volume * 100f));
        slider.setOpaque(false);
        slider.setFocusable(true);
        slider.setUI(new SolidBackgroundSliderUI());
        slider.putClientProperty(FlatClientProperties.STYLE, "trackWidth: 3; trackArc: 999");
        slider.setPreferredSize(new Dimension(UIScale.scale(76), UIScale.scale(24)));
        slider.getAccessibleContext().setAccessibleName("音量");
        slider.setToolTipText("音量");
        slider.addChangeListener(event -> {
            if (!updatingVolume) {
                setVolume(slider.getValue() / 100f);
            }
        });
        return slider;
    }

    private JLabel timeLabel() {
        JLabel label = new JLabel("0:00");
        label.setFont(smallFont(UIManager.getFont("Label.font")));
        label.setForeground(mutedForeground);
        return label;
    }

    private void applyAccent(Color color) {
        Color hover = color.darker();
        Color pressed = hover.darker();
        playPauseButton.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; borderWidth: 0; background: " + hex(color)
                        + "; foreground: #ffffff; hoverBackground: " + hex(hover)
                        + "; pressedBackground: " + hex(pressed));
        seekSlider.setAccent(color);
        seekSlider.putClientProperty(FlatClientProperties.STYLE,
                "trackWidth: 4; trackArc: 999; trackValueColor: " + hex(color)
                        + "; thumbColor: " + hex(color)
                        + "; hoverThumbColor: " + hex(hover)
                        + "; pressedThumbColor: " + hex(pressed));
        updateLoopButtonColor();
    }

    private void updateLoopButtonColor() {
        loopButton.setForeground(loop ? accent : UIManager.getColor("Label.foreground"));
    }

    // ------------------------------------------------------------------
    // 状态与 UI 更新
    // ------------------------------------------------------------------

    private void setState(AudioPlayerState newState) {
        if (state == newState) {
            return;
        }
        state = newState;
        updateTrackInfo();
        updateStateUi();
        for (Consumer<AudioPlayerState> listener : stateListeners) {
            listener.accept(newState);
        }
    }

    private void updateStateUi() {
        boolean hasEngine = engine != null;
        boolean playable = state == AudioPlayerState.READY || state == AudioPlayerState.PLAYING
                || state == AudioPlayerState.PAUSED || state == AudioPlayerState.ENDED;
        boolean error = state == AudioPlayerState.ERROR;

        playPauseButton.setEnabled(playable || error);
        int iconSize = UIScale.scale(layout == AudioPlayerLayout.COMPACT ? 18 : 20);
        playPauseButton.setIcon(state == AudioPlayerState.PLAYING
                ? AudioIcons.pause(iconSize)
                : error ? AudioIcons.retry(iconSize) : AudioIcons.play(iconSize));
        playPauseButton.setToolTipText(state == AudioPlayerState.PLAYING ? "暂停 (Space)"
                : error ? "重试" : "播放 (Space)");
        playPauseButton.getAccessibleContext().setAccessibleName(
                state == AudioPlayerState.PLAYING ? "暂停" : error ? "重试" : "播放");

        stopButton.setEnabled(hasEngine && (state == AudioPlayerState.PLAYING
                || state == AudioPlayerState.PAUSED || state == AudioPlayerState.ENDED));
        loopButton.setEnabled(hasEngine && (playable || state == AudioPlayerState.LOADING));
        seekSlider.setEnabled(hasEngine && playable && duration != null
                && duration.toMillis() > 0);
        volumeSlider.setEnabled(volumeSupported);
        muteButton.setEnabled(volumeSupported);
    }

    private void updateTrackInfo() {
        if (track == null) {
            titleLabel.setText("未选择音频");
            artistLabel.setText("拖放音频文件到此处");
            artistLabel.setForeground(mutedForeground);
            artworkLabel.setIcon(AudioIcons.artworkPlaceholder(artworkSize, UIScale.scale(6)));
            titleLabel.setToolTipText(null);
            artistLabel.setToolTipText(null);
            return;
        }

        titleLabel.setText(track.displayTitle());
        titleLabel.setToolTipText(track.displayTitle());
        artworkLabel.setIcon(AudioIcons.artwork(track.artwork(), artworkSize, UIScale.scale(6)));

        if (state == AudioPlayerState.ERROR) {
            artistLabel.setText(errorMessage == null ? "播放失败" : errorMessage);
            artistLabel.setForeground(errorForeground);
        } else if (state == AudioPlayerState.LOADING) {
            artistLabel.setText("加载中…");
            artistLabel.setForeground(mutedForeground);
        } else {
            String subtitle = track.displaySubtitle();
            artistLabel.setText(subtitle);
            artistLabel.setForeground(mutedForeground);
        }
        artistLabel.setToolTipText(artistLabel.getText());
    }

    private void updateProgressUi() {
        positionLabel.setText(AudioTime.format(position));
        durationLabel.setText(AudioTime.format(duration));
        compactTimeLabel.setText(AudioTime.format(position) + " / " + AudioTime.format(duration));
        if (!seekSlider.getValueIsAdjusting()) {
            seekSlider.setDuration(duration);
            seekSlider.setPosition(position);
        }
    }

    private void onProgressTick() {
        if (state != AudioPlayerState.PLAYING || engine == null) {
            return;
        }
        try {
            playingTicks++;
            Duration engineDuration = engine.duration();
            if (engineDuration != null) {
                duration = engineDuration;
            }
            position = AudioTime.clamp(engine.position(), duration);
            updateProgressUi();
            notifyProgress();

            if (!loop && !engine.isPlaying()) {
                if (duration == null) {
                    if (position.compareTo(Duration.ZERO) > 0 || playingTicks > 3) {
                        handleEnded();
                    }
                } else if (position.compareTo(duration.minus(END_THRESHOLD)) >= 0) {
                    handleEnded();
                } else if (position.compareTo(Duration.ZERO) > 0 || playingTicks > 3) {
                    handleError(new AudioPlayerException("播放意外停止"));
                }
            }
        } catch (RuntimeException ex) {
            handleError(new AudioPlayerException("播放失败", ex));
        }
    }

    private void handleEnded() {
        progressTimer.stop();
        playingTicks = 0;
        position = duration != null ? duration : position;
        setState(AudioPlayerState.ENDED);
        updateProgressUi();
        notifyProgress();
    }

    private void notifyProgress() {
        for (ProgressListener listener : progressListeners) {
            listener.progressChanged(position, duration);
        }
    }

    private void notifyTrackChanged(AudioTrack track) {
        for (Consumer<AudioTrack> listener : trackListeners) {
            listener.accept(track);
        }
    }

    private void fail(String message) {
        handleError(new AudioPlayerException(message));
    }

    private void handleLoadFailure(Exception exception) {
        Throwable cause = exception.getCause() != null ? exception.getCause() : exception;
        if (cause instanceof AudioPlayerException audioException) {
            handleError(audioException);
        } else {
            handleError(new AudioPlayerException("无法打开音频：" + safeMessage(cause), cause));
        }
    }

    private void handleError(AudioPlayerException exception) {
        progressTimer.stop();
        playingTicks = 0;
        cancelWaveform();
        waveformData = null;
        seekSlider.setWaveform(null);
        closeEngine();
        this.errorMessage = exception.getMessage();
        duration = null;
        position = Duration.ZERO;
        setState(AudioPlayerState.ERROR);
        updateTrackInfo();
        updateProgressUi();
        for (Consumer<AudioPlayerException> listener : errorListeners) {
            listener.accept(exception);
        }
    }

    private void cancelLoad() {
        loadGeneration++;
        if (loader != null) {
            loader.cancel(true);
            loader = null;
        }
    }

    private void closeEngine() {
        if (engine != null) {
            engine.close();
            engine = null;
        }
    }

    private boolean isPlayableState() {
        return state == AudioPlayerState.READY || state == AudioPlayerState.PLAYING
                || state == AudioPlayerState.PAUSED || state == AudioPlayerState.ENDED;
    }

    private void startWaveformLoad() {
        cancelWaveform();
        if (!waveformVisible || track == null) {
            return;
        }
        File file = track.fileOrNull();
        if (file == null || !file.isFile()) {
            return;
        }

        int generation = ++waveformGeneration;
        SwingWorker<double[], Void> worker = new SwingWorker<>() {
            @Override
            protected double[] doInBackground() {
                return AudioWaveform.extract(file, 320);
            }

            @Override
            protected void done() {
                if (generation != waveformGeneration || !waveformVisible) {
                    return;
                }
                try {
                    waveformData = get();
                    seekSlider.setWaveform(waveformData);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (Exception ex) {
                    waveformData = null;
                    seekSlider.setWaveform(null);
                }
            }
        };
        waveformLoader = worker;
        worker.execute();
    }

    private void cancelWaveform() {
        waveformGeneration++;
        if (waveformLoader != null) {
            waveformLoader.cancel(true);
            waveformLoader = null;
        }
    }

    private static String safeMessage(Throwable throwable) {
        String message = throwable.getMessage();
        return message == null || message.isBlank()
                ? throwable.getClass().getSimpleName()
                : message;
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }

    private static Font boldFont(Font base, float delta) {
        Font font = base != null ? base : UIManager.getFont("Label.font");
        return font == null ? null : font.deriveFont(Font.BOLD, font.getSize2D() + delta);
    }

    private static Font smallFont(Font base) {
        Font font = base != null ? base : UIManager.getFont("Label.font");
        return font == null ? null : font.deriveFont(Math.max(1f, font.getSize2D() - 1f));
    }

    // ------------------------------------------------------------------
    // 键盘与拖放
    // ------------------------------------------------------------------

    private void installKeyboardActions() {
        InputMap inputMap = getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap actionMap = getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "togglePlayPause");
        actionMap.put("togglePlayPause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                togglePlayPause();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "toggleMute");
        actionMap.put("toggleMute", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                setMuted(!muted);
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_M, InputEvent.CTRL_DOWN_MASK),
                "toggleMute");
    }

    private void installDropSupport() {
        setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }
                try {
                    Transferable transferable = support.getTransferable();
                    List<File> files = (List<File>) transferable.getTransferData(
                            DataFlavor.javaFileListFlavor);
                    for (File file : files) {
                        if (AudioFileFilter.isAudio(file)) {
                            open(file);
                            return true;
                        }
                    }
                } catch (Exception ignored) {
                    // 拖放失败时保持当前状态
                }
                return false;
            }
        });
    }

    /**
     * 测试/插入用引擎工厂。
     */
    @FunctionalInterface
    interface AudioEngineFactory {
        AudioEngine create();
    }
}
