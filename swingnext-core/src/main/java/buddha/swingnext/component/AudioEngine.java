package buddha.swingnext.component;

import java.io.File;
import java.time.Duration;

/**
 * 播放引擎抽象。
 *
 * <p>{@link #open(File)} 是阻塞调用，调用方必须放到后台线程。</p>
 */
interface AudioEngine extends AutoCloseable {

    void open(File file) throws AudioPlayerException;

    void play();

    void pause();

    void stop();

    void seek(Duration position);

    void setVolume(float volume);

    void setMuted(boolean muted);

    void setLoop(boolean loop);

    Duration position();

    /**
     * 总时长；无法确定时返回 {@code null}。
     */
    Duration duration();

    boolean isPlaying();

    boolean isVolumeSupported();

    @Override
    void close();
}
