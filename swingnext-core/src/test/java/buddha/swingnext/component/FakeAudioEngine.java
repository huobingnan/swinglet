package buddha.swingnext.component;

import java.io.File;
import java.time.Duration;

final class FakeAudioEngine implements AudioEngine {

    Duration duration = Duration.ofMinutes(3);
    Duration position = Duration.ZERO;
    boolean playing;
    boolean closed;
    boolean volumeSupported = true;
    AudioPlayerException openError;
    float volume = 0.8f;
    boolean muted;
    boolean loop;

    @Override
    public void open(File file) {
        if (openError != null) {
            throw openError;
        }
    }

    @Override
    public void play() {
        playing = true;
    }

    @Override
    public void pause() {
        playing = false;
    }

    @Override
    public void stop() {
        playing = false;
        position = Duration.ZERO;
    }

    @Override
    public void seek(Duration position) {
        this.position = position;
    }

    @Override
    public void setVolume(float volume) {
        this.volume = volume;
    }

    @Override
    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    @Override
    public void setLoop(boolean loop) {
        this.loop = loop;
    }

    @Override
    public Duration position() {
        return position;
    }

    @Override
    public Duration duration() {
        return duration;
    }

    @Override
    public boolean isPlaying() {
        return playing;
    }

    @Override
    public boolean isVolumeSupported() {
        return volumeSupported;
    }

    @Override
    public void close() {
        closed = true;
        playing = false;
    }
}
